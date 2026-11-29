# TMDealer server API additions

These PHP files are deployed to the existing TMDealer application at `/var/www/tmdealer`. They are not deployed by the Android APK build.

## VPS update required for this feature

The Android app now uses the existing `/api/v1/profiles` endpoint. The PHP file already deployed on the VPS supports profile listing, switching and applications. This updated version adds two fields required by the app:

- `available_brands`: list of approved brands for Dealer applications
- `rejection_reason`: rejection details for each user's profile

**For this Android update, replace only this file:**

`server-api/public/api/v1/profiles.php` → `/var/www/tmdealer/public/api/v1/profiles.php`

Do not overwrite the existing `api_auth.php`, login, account or sell endpoints as part of this step; those are separate existing integrations and are not changed by this PR.

Back up the current endpoint before replacing it:

```bash
cd /var/www/tmdealer
cp -a public/api/v1/profiles.php "/root/profiles.php.before-mobile-update-$(date +%Y%m%d_%H%M%S)"
```

Copy the updated `profiles.php` from this repository's `server-api/public/api/v1/` directory to the VPS destination, then validate:

```bash
php -l /var/www/tmdealer/public/api/v1/profiles.php
chown root:www-data /var/www/tmdealer/public/api/v1/profiles.php
chmod 640 /var/www/tmdealer/public/api/v1/profiles.php
nginx -t
systemctl reload php8.3-fpm
systemctl reload nginx
```

The existing Nginx route for `/api/v1/profiles` must continue to point to this PHP file using the internal-PHP pattern. No SQL migration is required.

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
