<?php
declare(strict_types=1);

require_once __DIR__ . '/../../../app/api_auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    header('Allow: POST');
    api_json_response(405,['success'=>false,'message'=>'Method not allowed']);
}

try {
    $user=api_require_user();
    if (($user['role']??'')!=='manufacturer' || (int)($user['manufacturer_id']??0)<1) {
        api_json_response(403,['success'=>false,'message'=>'Only an approved manufacturer can register sales']);
    }

    $input=json_decode(file_get_contents('php://input'),true);
    if(!is_array($input)||!isset($input['code'])||!is_string($input['code'])) {
        api_json_response(400,['success'=>false,'message'=>'Code is required']);
    }
    $code=trim($input['code']);
    if($code===''||strlen($code)>255) api_json_response(400,['success'=>false,'message'=>'Invalid code']);

    $db=tm_db();
    $db->beginTransaction();

    $st=$db->prepare(
        "SELECT pc.id,pc.product_id,pc.code_type,pc.sold_at,pc.sold_by
         FROM product_codes pc
         WHERE pc.code_value=:code
         LIMIT 1 FOR UPDATE"
    );
    $st->execute(['code'=>$code]);
    $qr=$st->fetch(PDO::FETCH_ASSOC);
    if(!$qr) {
        $db->rollBack();
        api_json_response(404,['success'=>false,'message'=>'QR code not found']);
    }
    if(strtoupper((string)$qr['code_type'])!=='QR') {
        $db->rollBack();
        api_json_response(400,['success'=>false,'message'=>'Only QR codes can be marked as sold']);
    }

    $st=$db->prepare(
        "SELECT p.id
         FROM products p
         INNER JOIN manufacturers m ON m.id=p.manufacturer_id
         WHERE p.id=:product_id
           AND p.manufacturer_id=:manufacturer_id
           AND p.status='published'
           AND m.status='approved'
         LIMIT 1"
    );
    $st->execute(['product_id'=>$qr['product_id'],'manufacturer_id'=>$user['manufacturer_id']]);
    if(!$st->fetch(PDO::FETCH_ASSOC)) {
        $db->rollBack();
        api_json_response(404,['success'=>false,'message'=>'Published product not found for this manufacturer']);
    }

    if($qr['sold_at']!==null) {
        $st=$db->prepare("SELECT full_name FROM users WHERE id=:id LIMIT 1");
        $st->execute(['id'=>$qr['sold_by']]);
        $seller=$st->fetchColumn();
        $db->commit();
        api_json_response(409,[
            'success'=>false,'already_sold'=>true,'message'=>'This QR code has already been sold',
            'sold_at'=>$qr['sold_at'],'sold_by'=>$qr['sold_by']!==null?(int)$qr['sold_by']:null,
            'sold_by_name'=>$seller?:null
        ]);
    }

    $st=$db->prepare(
        "UPDATE product_codes SET sold_at=CURRENT_TIMESTAMP(),sold_by=:user_id
         WHERE id=:id AND sold_at IS NULL"
    );
    $st->execute(['user_id'=>$user['id'],'id'=>$qr['id']]);
    if($st->rowCount()!==1) {
        $db->rollBack();
        api_json_response(409,['success'=>false,'already_sold'=>true,'message'=>'This QR code has already been sold']);
    }
    $db->commit();

    $st=$db->prepare(
        "SELECT pc.sold_at,pc.sold_by,u.full_name AS sold_by_name
         FROM product_codes pc LEFT JOIN users u ON u.id=pc.sold_by
         WHERE pc.id=:id"
    );
    $st->execute(['id'=>$qr['id']]);
    $sale=$st->fetch(PDO::FETCH_ASSOC);
    api_json_response(200,[
        'success'=>true,'already_sold'=>false,'message'=>'Sale registered successfully',
        'sold_at'=>$sale['sold_at'],'sold_by'=>(int)$sale['sold_by'],'sold_by_name'=>$sale['sold_by_name']
    ]);
} catch(Throwable $e) {
    if(isset($db)&&$db instanceof PDO&&$db->inTransaction()) $db->rollBack();
    error_log('TMDealer API sell error: '.$e->getMessage());
    api_json_response(500,['success'=>false,'message'=>'Internal server error']);
}
