<?php
declare(strict_types=1);

require_once __DIR__ . '/../../../../app/api_auth.php';

$user = api_require_user();
$db = tm_db();

function account_input(): array {
    $raw = file_get_contents('php://input');
    $data = json_decode($raw ?: '{}', true);
    if (!is_array($data)) api_json_response(400, ['success'=>false,'message'=>'Invalid JSON body']);
    return $data;
}
function account_snapshot(PDO $db, array $user): array {
    $st=$db->prepare("SELECT id,full_name,username,email,phone,role,status,manufacturer_id FROM users WHERE id=:id LIMIT 1");
    $st->execute(['id'=>$user['id']]);
    $fresh=$st->fetch(PDO::FETCH_ASSOC) ?: $user;
    $st=$db->prepare("SELECT * FROM manufacturers WHERE applicant_user_id=:id LIMIT 1");
    $st->execute(['id'=>$user['id']]);
    $application=$st->fetch(PDO::FETCH_ASSOC) ?: null;
    if (!$application && $fresh['role']==='manufacturer') {
        $st=$db->prepare("SELECT m.* FROM manufacturers m INNER JOIN users u ON u.manufacturer_id=m.id WHERE u.id=:id LIMIT 1");
        $st->execute(['id'=>$user['id']]);
        $application=$st->fetch(PDO::FETCH_ASSOC) ?: null;
    }
    if ($fresh['id']!==null) $fresh['id']=(int)$fresh['id'];
    return ['user'=>$fresh,'application'=>$application];
}

if ($_SERVER['REQUEST_METHOD']==='GET') {
    api_json_response(200, ['success'=>true] + account_snapshot($db,$user));
}
if ($_SERVER['REQUEST_METHOD']!=='POST') {
    header('Allow: GET, POST');
    api_json_response(405,['success'=>false,'message'=>'Method not allowed']);
}

$input=account_input();
$action=(string)($input['action']??'');
try {
    if ($action==='update_profile') {
        $name=trim((string)($input['full_name']??''));
        $phone=trim((string)($input['phone']??''));
        if ($name==='' || mb_strlen($name)>150 || mb_strlen($phone)>40) {
            api_json_response(422,['success'=>false,'code'=>'invalid_profile','message'=>'Enter a valid name and phone number.']);
        }
        $st=$db->prepare("UPDATE users SET full_name=:name,phone=:phone WHERE id=:id");
        $st->execute(['name'=>$name,'phone'=>$phone!==''?$phone:null,'id'=>$user['id']]);
        api_json_response(200,['success'=>true,'message'=>'Profile updated.'] + account_snapshot($db,$user));
    }

    if ($action==='change_password') {
        $current=(string)($input['current_password']??'');
        $new=(string)($input['new_password']??'');
        $confirm=(string)($input['confirm_password']??'');
        $st=$db->prepare("SELECT password_hash FROM users WHERE id=:id LIMIT 1");
        $st->execute(['id'=>$user['id']]); $hash=(string)$st->fetchColumn();
        if (!password_verify($current,$hash)) api_json_response(422,['success'=>false,'code'=>'wrong_password','message'=>'Current password is incorrect.']);
        if (strlen($new)<12 || $new!==$confirm) api_json_response(422,['success'=>false,'code'=>'password_policy','message'=>'New password must contain at least 12 characters and match confirmation.']);
        $st=$db->prepare("UPDATE users SET password_hash=:hash WHERE id=:id");
        $st->execute(['hash'=>password_hash($new,PASSWORD_DEFAULT),'id'=>$user['id']]);
        api_json_response(200,['success'=>true,'message'=>'Password changed successfully.']);
    }

    if ($action==='request_email_change') {
        $email=strtolower(trim((string)($input['new_email']??'')));
        if (!filter_var($email,FILTER_VALIDATE_EMAIL) || strlen($email)>254) api_json_response(422,['success'=>false,'code'=>'invalid_email','message'=>'Please enter a valid email address.']);
        $st=$db->prepare("SELECT id FROM users WHERE email=:email AND id<>:id LIMIT 1");
        $st->execute(['email'=>$email,'id'=>$user['id']]);
        if ($st->fetchColumn()) api_json_response(409,['success'=>false,'code'=>'email_exists','message'=>'This email address is already in use.']);
        $code=(string)random_int(100000,999999);
        $db->beginTransaction();
        $db->prepare("DELETE FROM email_change_verifications WHERE user_id=:id")->execute(['id'=>$user['id']]);
        $st=$db->prepare("INSERT INTO email_change_verifications (user_id,new_email,code_hash,expires_at) VALUES (:id,:email,:hash,DATE_ADD(NOW(),INTERVAL 10 MINUTE))");
        $st->execute(['id'=>$user['id'],'email'=>$email,'hash'=>password_hash($code,PASSWORD_DEFAULT)]);
        $db->commit();
        tm_send_verification_email($email,(string)$user['full_name'],$code);
        api_json_response(200,['success'=>true,'message'=>'A verification code has been sent to the new email address.']);
    }

    if ($action==='confirm_email_change') {
        $code=trim((string)($input['email_code']??''));
        $st=$db->prepare("SELECT id,new_email,code_hash FROM email_change_verifications WHERE user_id=:id AND expires_at>NOW() ORDER BY id DESC LIMIT 1");
        $st->execute(['id'=>$user['id']]); $pending=$st->fetch(PDO::FETCH_ASSOC);
        if (!$pending || !preg_match('/^\d{6}$/',$code) || !password_verify($code,(string)$pending['code_hash'])) {
            api_json_response(422,['success'=>false,'code'=>'invalid_email_code','message'=>'The verification code is invalid or expired.']);
        }
        $db->beginTransaction();
        $db->prepare("UPDATE users SET email=:email WHERE id=:id")->execute(['email'=>$pending['new_email'],'id'=>$user['id']]);
        $db->prepare("DELETE FROM email_change_verifications WHERE user_id=:id")->execute(['id'=>$user['id']]);
        $db->commit();
        api_json_response(200,['success'=>true,'message'=>'Email address updated successfully.'] + account_snapshot($db,$user));
    }

    if ($action==='submit_manufacturer_application') {
        $fields=[
            'company_name'=>trim((string)($input['company_name']??'')),
            'registration_number'=>trim((string)($input['registration_number']??'')),
            'tax_number'=>trim((string)($input['tax_number']??'')),
            'country'=>trim((string)($input['country']??'Turkmenistan')),
            'address'=>trim((string)($input['address']??'')),
            'contact_person'=>trim((string)($input['contact_person']??'')),
            'email'=>trim((string)($input['email']??'')),
            'phone'=>trim((string)($input['phone']??'')),
        ];
        if ($fields['company_name']==='' || $fields['registration_number']==='' || $fields['country']==='' || $fields['contact_person']==='') {
            api_json_response(422,['success'=>false,'code'=>'required','message'=>'Please fill in all required fields.']);
        }
        $limits=['company_name'=>200,'registration_number'=>100,'tax_number'=>50,'country'=>100,'address'=>255,'contact_person'=>150,'email'=>150,'phone'=>30];
        foreach($limits as $key=>$max) if (preg_match_all('/./us',$fields[$key])>$max) api_json_response(422,['success'=>false,'code'=>'length','message'=>'One or more fields exceed the allowed length.']);
        if ($fields['email']!=='' && !filter_var($fields['email'],FILTER_VALIDATE_EMAIL)) api_json_response(422,['success'=>false,'code'=>'email','message'=>'Please enter a valid email address.']);
        $db->beginTransaction();
        $st=$db->prepare("SELECT id,role,status FROM users WHERE id=:id FOR UPDATE");
        $st->execute(['id'=>$user['id']]); $locked=$st->fetch(PDO::FETCH_ASSOC);
        if (!$locked || $locked['status']!=='active' || $locked['role']!=='user') {
            $db->rollBack(); api_json_response(403,['success'=>false,'code'=>'not_eligible','message'=>'Your account is not eligible to submit an application.']);
        }
        $st=$db->prepare("SELECT * FROM manufacturers WHERE applicant_user_id=:id FOR UPDATE");
        $st->execute(['id'=>$user['id']]); $existing=$st->fetch(PDO::FETCH_ASSOC);
        if ($existing && $existing['status']!=='rejected') {
            $db->rollBack(); api_json_response(409,['success'=>false,'code'=>'already_submitted','message'=>'An application is already under review or approved.']);
        }
        $st=$db->prepare("SELECT id FROM manufacturers WHERE registration_number=:registration".($existing?" AND id<>:current_id":"")." LIMIT 1");
        $params=['registration'=>$fields['registration_number']];
        if($existing) $params['current_id']=(int)$existing['id'];
        $st->execute($params);
        if($st->fetchColumn()) { $db->rollBack(); api_json_response(409,['success'=>false,'code'=>'registration_exists','message'=>'This registration number is already registered.']); }
        if($fields['tax_number']!=='') {
            $st=$db->prepare("SELECT id FROM manufacturers WHERE tax_number=:tax".($existing?" AND id<>:current_id":"")." LIMIT 1");
            $params=['tax'=>$fields['tax_number']];
            if($existing) $params['current_id']=(int)$existing['id'];
            $st->execute($params);
            if($st->fetchColumn()) { $db->rollBack(); api_json_response(409,['success'=>false,'code'=>'tax_exists','message'=>'This tax number is already registered.']); }
        }
        $data=[
            'company_name'=>$fields['company_name'],'registration_number'=>$fields['registration_number'],
            'tax_number'=>$fields['tax_number']!==''?$fields['tax_number']:null,
            'country'=>$fields['country'],'address'=>$fields['address']!==''?$fields['address']:null,
            'contact_person'=>$fields['contact_person'],'email'=>$fields['email']!==''?$fields['email']:null,
            'phone'=>$fields['phone']!==''?$fields['phone']:null
        ];
        if($existing) {
            $st=$db->prepare("UPDATE manufacturers SET company_name=:company_name,registration_number=:registration_number,tax_number=:tax_number,country=:country,address=:address,contact_person=:contact_person,email=:email,phone=:phone,status='pending',rejection_reason=NULL,reviewed_by=NULL,reviewed_at=NULL WHERE id=:id");
            $st->execute($data+['id'=>(int)$existing['id']]);
            $manufacturerId=(int)$existing['id']; $auditAction='manufacturer_application_resubmitted';
        } else {
            $st=$db->prepare("INSERT INTO manufacturers (applicant_user_id,company_name,registration_number,tax_number,country,address,contact_person,email,phone,status) VALUES (:applicant_user_id,:company_name,:registration_number,:tax_number,:country,:address,:contact_person,:email,:phone,'pending')");
            $st->execute($data+['applicant_user_id'=>$user['id']]);
            $manufacturerId=(int)$db->lastInsertId(); $auditAction='manufacturer_application_submitted';
        }
        $st=$db->prepare("INSERT INTO audit_logs (user_id,action,entity_type,entity_id,new_values) VALUES (:user_id,:action,'manufacturer',:entity_id,:new_values)");
        $st->execute(['user_id'=>$user['id'],'action'=>$auditAction,'entity_id'=>$manufacturerId,'new_values'=>json_encode($data,JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES)]);
        $db->commit();
        api_json_response(200,['success'=>true,'message'=>'Your application has been submitted successfully.'] + account_snapshot($db,$user));
    }

    api_json_response(400,['success'=>false,'message'=>'Unknown account action']);
} catch (Throwable $e) {
    if ($db->inTransaction()) $db->rollBack();
    error_log('TMDealer account API error: '.$e->getMessage());
    api_json_response(500,['success'=>false,'message'=>'Internal server error']);
}
