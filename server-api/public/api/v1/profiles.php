<?php
declare(strict_types=1);

require_once __DIR__ . '/../../../app/api_auth.php';
$user = api_require_user();
$db = tm_db();

function profile_reply(int $status, array $payload): never
{
    api_json_response($status, $payload);
}

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    $q = $db->prepare(
        "SELECT bp.id,bp.profile_type,bp.manufacturer_id,bp.company_name,bp.status,
                bp.is_default,bp.rejection_reason,m.company_name AS brand_name
         FROM business_profiles bp
         LEFT JOIN manufacturers m ON m.id=bp.manufacturer_id
         WHERE bp.user_id=:uid
         ORDER BY bp.is_default DESC,bp.id ASC"
    );
    $q->execute(['uid' => $user['id']]);
    $profiles = $q->fetchAll(PDO::FETCH_ASSOC);

    $activeQ = $db->prepare('SELECT profile_id FROM api_token_profiles WHERE token_id=:tid LIMIT 1');
    $activeQ->execute(['tid' => $user['token_id']]);
    $activeId = $activeQ->fetchColumn();

    $brands = $db->query(
        "SELECT id,company_name
         FROM manufacturers
         WHERE status='approved'
         ORDER BY company_name"
    )->fetchAll(PDO::FETCH_ASSOC);

    profile_reply(200, [
        'success' => true,
        'profiles' => $profiles,
        'active_profile_id' => $activeId !== false ? (int)$activeId : null,
        'available_brands' => $brands
    ]);
}

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    profile_reply(405, ['success' => false, 'message' => 'Method not allowed']);
}

$body = json_decode(file_get_contents('php://input'), true);
if (!is_array($body)) {
    profile_reply(400, ['success' => false, 'message' => 'Invalid JSON']);
}

$action = (string)($body['action'] ?? '');

if ($action === 'switch') {
    $id = filter_var($body['profile_id'] ?? null, FILTER_VALIDATE_INT);
    if (!$id) {
        profile_reply(422, ['success' => false, 'message' => 'profile_id is required']);
    }

    $q = $db->prepare(
        "SELECT id,profile_type,manufacturer_id,status
         FROM business_profiles
         WHERE id=:id AND user_id=:uid
         LIMIT 1"
    );
    $q->execute(['id' => $id, 'uid' => $user['id']]);
    $profile = $q->fetch(PDO::FETCH_ASSOC);

    if (!$profile || $profile['status'] !== 'approved') {
        profile_reply(403, ['success' => false, 'message' => 'Profile is not approved or does not belong to this account']);
    }

    $db->beginTransaction();
    try {
        $save = $db->prepare(
            'INSERT INTO api_token_profiles(token_id,profile_id)
             VALUES(:tid,:pid)
             ON DUPLICATE KEY UPDATE profile_id=VALUES(profile_id)'
        );
        $save->execute(['tid' => $user['token_id'], 'pid' => $id]);
        $db->commit();
    } catch (Throwable $e) {
        if ($db->inTransaction()) {
            $db->rollBack();
        }
        throw $e;
    }

    profile_reply(200, ['success' => true, 'active_profile' => $profile]);
}

if ($action === 'apply') {
    $type = (string)($body['profile_type'] ?? '');
    if (!in_array($type, ['manufacturer', 'dealer', 'retail_seller'], true)) {
        profile_reply(422, ['success' => false, 'message' => 'Invalid profile_type']);
    }

    $brandMode = (string)($body['brand_mode'] ?? 'existing');
    $brandId = isset($body['manufacturer_id']) ? (int)$body['manufacturer_id'] : 0;
    $brandName = trim((string)($body['new_brand_name'] ?? ''));
    $brandRegistration = trim((string)($body['new_brand_registration_number'] ?? ''));

    if ($type === 'dealer' && !in_array($brandMode, ['existing', 'new'], true)) {
        profile_reply(422, ['success' => false, 'message' => 'Invalid brand_mode']);
    }
    if ($type !== 'dealer' && $brandId) {
        profile_reply(422, ['success' => false, 'message' => 'Only Dealer profile can be linked to a brand']);
    }
    if ($type === 'dealer' && $brandMode === 'existing' && $brandId < 1) {
        profile_reply(422, ['success' => false, 'message' => 'Dealer application requires manufacturer_id']);
    }
    if ($type === 'dealer' && $brandMode === 'new' && ($brandName === '' || $brandRegistration === '')) {
        profile_reply(422, ['success' => false, 'message' => 'New brand requires name and registration number']);
    }

    $company = trim((string)($body['company_name'] ?? ''));
    $registration = trim((string)($body['registration_number'] ?? ''));

    if ($company === '') {
        profile_reply(422, ['success' => false, 'message' => 'company_name is required']);
    }
    if ($type === 'manufacturer' && $registration === '') {
        profile_reply(422, ['success' => false, 'message' => 'Manufacturer application requires registration_number']);
    }
    if (mb_strlen($company) > 200 || mb_strlen($registration) > 100 ||
        mb_strlen($brandName) > 200 || mb_strlen($brandRegistration) > 100) {
        profile_reply(422, ['success' => false, 'message' => 'One or more fields exceed allowed length']);
    }

    if ($type === 'dealer' && $brandMode === 'existing') {
        $brandCheck = $db->prepare("SELECT id FROM manufacturers WHERE id=:id AND status='approved'");
        $brandCheck->execute(['id' => $brandId]);
        if (!$brandCheck->fetchColumn()) {
            profile_reply(422, ['success' => false, 'message' => 'Selected brand is not approved']);
        }
    }

    $db->beginTransaction();
    try {
        $lock = $db->prepare('SELECT id,manufacturer_id FROM users WHERE id=:uid FOR UPDATE');
        $lock->execute(['uid' => $user['id']]);
        $lockedAccount = $lock->fetch(PDO::FETCH_ASSOC);
        if (!$lockedAccount) {
            throw new RuntimeException('User not found');
        }

        if ($type === 'dealer' && !empty($lockedAccount['manufacturer_id'])) {
            throw new DomainException('This account is already linked to a Manufacturer brand');
        }

        if (in_array($type, ['manufacturer', 'dealer'], true)) {
            $opposite = $type === 'manufacturer' ? 'dealer' : 'manufacturer';
            $check = $db->prepare(
                "SELECT id FROM business_profiles
                 WHERE user_id=:uid AND profile_type=:opposite
                   AND status IN ('pending','approved','suspended')
                 LIMIT 1"
            );
            $check->execute(['uid' => $user['id'], 'opposite' => $opposite]);
            if ($check->fetchColumn()) {
                throw new DomainException('Manufacturer and Dealer profiles cannot be combined');
            }

            if ($type === 'manufacturer') {
                $check = $db->prepare(
                    "SELECT id FROM business_profiles
                     WHERE user_id=:uid AND profile_type='manufacturer'
                       AND status IN ('pending','approved','suspended')
                     LIMIT 1"
                );
                $check->execute(['uid' => $user['id']]);
                if ($check->fetchColumn()) {
                    throw new DomainException('Only one Manufacturer profile is allowed');
                }
            }
        }

        $check = $db->prepare(
            "SELECT id FROM business_profiles
             WHERE user_id=:uid AND profile_type=:type AND brand_key=:brand
               AND status IN ('pending','approved','suspended')
             LIMIT 1"
        );
        $check->execute(['uid' => $user['id'], 'type' => $type, 'brand' => $brandId]);
        if ($check->fetchColumn()) {
            throw new DomainException('Matching profile already exists or is pending');
        }

        $profileRegistration = $type === 'manufacturer' ? $registration : '';
        $insertProfile = $db->prepare(
            "INSERT INTO business_profiles
             (user_id,profile_type,manufacturer_id,company_name,registration_number,tax_number,
              country,address,contact_person,email,phone,status,is_default)
             VALUES(:uid,:type,:brand,:company,:reg,:tax,:country,:address,:contact,:email,:phone,'pending',0)"
        );
        $insertProfile->execute([
            'uid' => $user['id'],
            'type' => $type,
            'brand' => $brandId ?: null,
            'company' => $company,
            'reg' => $profileRegistration !== '' ? $profileRegistration : null,
            'tax' => trim((string)($body['tax_number'] ?? '')) ?: null,
            'country' => trim((string)($body['country'] ?? 'Turkmenistan')) ?: 'Turkmenistan',
            'address' => trim((string)($body['address'] ?? '')) ?: null,
            'contact' => trim((string)($body['contact_person'] ?? '')) ?: null,
            'email' => trim((string)($body['email'] ?? $user['email'])) ?: null,
            'phone' => trim((string)($body['phone'] ?? $user['phone'])) ?: null
        ]);

        $profileId = (int)$db->lastInsertId();
        $submittedData = $body;
        unset($submittedData['password'], $submittedData['token']);

        if ($type === 'dealer' && $brandMode === 'new') {
            $submittedData['brand_application'] = true;
            $submittedData['brand_company_name'] = $brandName;
            $submittedData['brand_registration_number'] = $brandRegistration;
        }

        $insertApplication = $db->prepare(
            "INSERT INTO business_applications
             (profile_id,applicant_user_id,application_type,manufacturer_id,status,submitted_data)
             VALUES(:pid,:uid,:type,:brand,'pending',:data)"
        );
        $insertApplication->execute([
            'pid' => $profileId,
            'uid' => $user['id'],
            'type' => $type,
            'brand' => $brandId ?: null,
            'data' => json_encode($submittedData, JSON_UNESCAPED_UNICODE | JSON_THROW_ON_ERROR)
        ]);

        $db->commit();
        profile_reply(201, [
            'success' => true,
            'message' => 'Application submitted for review',
            'profile_id' => $profileId,
            'status' => 'pending'
        ]);
    } catch (Throwable $e) {
        if ($db->inTransaction()) {
            $db->rollBack();
        }
        if ($e instanceof DomainException) {
            profile_reply(409, ['success' => false, 'message' => $e->getMessage()]);
        }
        if ((string)$e->getCode() === '23000') {
            profile_reply(409, ['success' => false, 'message' => 'A matching profile or application already exists']);
        }
        throw $e;
    }
}

profile_reply(422, ['success' => false, 'message' => 'Unknown action']);
