# TMDealer server API additions

These PHP files are deployed to the existing TMDealer application at `/var/www/tmdealer`. They are not deployed by the Android APK build.

## Files

| Repository file | VPS destination |
|---|---|
| `server-api/app/api_auth.php` | `/var/www/tmdealer/app/api_auth.php` |
| `server-api/public/api/v1/auth/login.php` | `/var/www/tmdealer/public/api/v1/auth/login.php` |
| `server-api/public/api/v1/account.php` | `/var/www/tmdealer/public/api/v1/account.php` |
| `server-api/public/api/v1/profiles.php` | `/var/www/tmdealer/public/api/v1/profiles.php` |
| `server-api/public/api/v1/sell.php` | `/var/www/tmdealer/public/api/v1/sell.php` |

The profiles endpoint is required by the current Android client. Its GET response includes the user's business profiles, the active profile for the current API token, and the list of approved brands available to Dealer applicants.

## Deploy

Back up the current files before replacing them. Run on the TMDealer VPS:

```bash
cd /var/www/tmdealer
stamp=$(date +%Y%m%d_%H%M%S)
mkdir -p "/root/tmdealer_api_backup_$stamp"
cp -a app/api_auth.php public/api/v1/auth/login.php public/api/v1/sell.php "/root/tmdealer_api_backup_$stamp/"
[ -f public/api/v1/account.php ] && cp -a public/api/v1/account.php "/root/tmdealer_api_backup_$stamp/"
[ -f public/api/v1/profiles.php ] && cp -a public/api/v1/profiles.php "/root/tmdealer_api_backup_$stamp/"
```

Download or copy the updated files from this repository to the exact VPS destinations in the table above. Then run:

```bash
cd /var/www/tmdealer
php -l app/api_auth.php
php -l public/api/v1/auth/login.php
php -l public/api/v1/account.php
php -l public/api/v1/profiles.php
php -l public/api/v1/sell.php

chown root:www-data app/api_auth.php public/api/v1/auth/login.php public/api/v1/account.php public/api/v1/profiles.php public/api/v1/sell.php
chmod 640 app/api_auth.php public/api/v1/auth/login.php public/api/v1/account.php public/api/v1/profiles.php public/api/v1/sell.php
```

## Nginx

The HTTPS server block must expose the profiles endpoint using the same internal-PHP pattern as the other API endpoints. If these locations are not already present, add them beside the existing API routes:

```nginx
location = /api/v1/profiles {
    rewrite ^ /api/v1/profiles.php last;
}
location = /api/v1/profiles.php {
    internal;
    include snippets/fastcgi-php.conf;
    fastcgi_pass unix:/run/php/php8.3-fpm.sock;
}
```

Validate and reload:

```bash
nginx -t && systemctl reload php8.3-fpm && systemctl reload nginx
```

No SQL migration is required for the profiles endpoint. It uses the existing `business_profiles`, `business_applications`, `manufacturers`, and `api_token_profiles` tables.

## Business profiles API contract

All requests require the existing `Authorization: Bearer <token>` header.

### GET `/api/v1/profiles`

Returns:

- `profiles`: all profiles belonging to the authenticated user, including `id`, `profile_type`, `manufacturer_id`, `company_name`, `status`, `is_default`, `rejection_reason`, and `brand_name`
- `active_profile_id`: profile currently selected for this API token, or null
- `available_brands`: approved brands with `id` and `company_name`

### POST `/api/v1/profiles`

Switch the active profile:

```json
{
  "action": "switch",
  "profile_id": 123
}
```

Submit a Manufacturer application:

```json
{
  "action": "apply",
  "profile_type": "manufacturer",
  "company_name": "Example Company",
  "registration_number": "REG-001",
  "tax_number": "",
  "country": "Turkmenistan",
  "contact_person": "Contact Name",
  "email": "company@example.com",
  "phone": ""
}
```

Submit a Dealer application for an existing approved brand:

```json
{
  "action": "apply",
  "profile_type": "dealer",
  "brand_mode": "existing",
  "manufacturer_id": 123,
  "company_name": "Dealer Company",
  "country": "Turkmenistan",
  "contact_person": "Contact Name"
}
```

Submit a Dealer application proposing a new brand:

```json
{
  "action": "apply",
  "profile_type": "dealer",
  "brand_mode": "new",
  "new_brand_name": "New Brand",
  "new_brand_registration_number": "BRAND-REG-001",
  "company_name": "Dealer Company",
  "country": "Turkmenistan",
  "contact_person": "Contact Name"
}
```

Submit a Retail Seller application:

```json
{
  "action": "apply",
  "profile_type": "retail_seller",
  "company_name": "Retail Store",
  "country": "Turkmenistan",
  "contact_person": "Contact Name"
}
```

The server remains authoritative for eligibility and role restrictions. Manufacturer and Dealer profiles cannot be combined; only one Manufacturer profile is allowed; multiple Dealer profiles are allowed for different brands. A proposed new brand is created only after administrator approval.
