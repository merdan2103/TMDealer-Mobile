# TMDealer server API additions

These files are deployed to the existing PHP application at `/var/www/tmdealer`.
They are **not** deployed by the Android APK build.

## Files

- `server-api/app/api_auth.php` replaces `/var/www/tmdealer/app/api_auth.php`. It retains the existing Bearer-token validation and permits active `user` and `manufacturer` accounts. Admin accounts remain excluded.
- `server-api/public/api/v1/auth/login.php` replaces `/var/www/tmdealer/public/api/v1/auth/login.php` and permits active `user` and `manufacturer` roles.
- `server-api/public/api/v1/auth/login.php` replaces `/var/www/tmdealer/public/api/v1/auth/login.php` and permits active `user` and `manufacturer` roles.
- `server-api/public/api/v1/account.php` is installed as `/var/www/tmdealer/public/api/v1/account.php`. It exposes authenticated GET/POST account actions used by the mobile app.
- `server-api/public/api/v1/sell.php` replaces `/var/www/tmdealer/public/api/v1/sell.php` and restricts sale registration to the approved manufacturer's own published products.

## Deploy on the TMDealer VPS

First back up the current authentication helper:

```bash
sudo cp /var/www/tmdealer/app/api_auth.php /var/www/tmdealer/app/api_auth.php.bak
sudo cp /var/www/tmdealer/public/api/v1/auth/login.php /var/www/tmdealer/public/api/v1/auth/login.php.bak
sudo cp /var/www/tmdealer/public/api/v1/sell.php /var/www/tmdealer/public/api/v1/sell.php.bak
sudo cp /var/www/tmdealer/public/api/v1/auth/login.php /var/www/tmdealer/public/api/v1/auth/login.php.bak
sudo install -d -o www-data -g www-data /var/www/tmdealer/public/api/v1
```

Download the four files from this repository's `main` branch (or copy their contents from GitHub) to the exact paths above. Then validate syntax and permissions:

```bash
sudo php -l /var/www/tmdealer/app/api_auth.php
sudo php -l /var/www/tmdealer/public/api/v1/account.php
sudo php -l /var/www/tmdealer/public/api/v1/auth/login.php
sudo php -l /var/www/tmdealer/public/api/v1/sell.php
sudo php -l /var/www/tmdealer/public/api/v1/auth/login.php
sudo chown root:www-data /var/www/tmdealer/app/api_auth.php
sudo chmod 640 /var/www/tmdealer/app/api_auth.php
sudo chown root:www-data /var/www/tmdealer/public/api/v1/account.php
sudo chmod 640 /var/www/tmdealer/public/api/v1/account.php
sudo chown root:www-data /var/www/tmdealer/public/api/v1/auth/login.php
sudo chmod 640 /var/www/tmdealer/public/api/v1/auth/login.php
sudo chown root:www-data /var/www/tmdealer/public/api/v1/sell.php
sudo chmod 640 /var/www/tmdealer/public/api/v1/sell.php
sudo chown root:www-data /var/www/tmdealer/public/api/v1/auth/login.php
sudo chmod 640 /var/www/tmdealer/public/api/v1/auth/login.php
```

### Nginx routing

The currently saved Nginx configuration whitelists individual API PHP files. Add these locations inside the HTTPS `server` block, beside the existing API route entries:

```nginx
location = /api/v1/account {
    rewrite ^ /api/v1/account.php last;
}
location = /api/v1/account.php {
    internal;
    include snippets/fastcgi-php.conf;
    fastcgi_pass unix:/run/php/php8.3-fpm.sock;
}
```

Then run `sudo nginx -t && sudo systemctl reload nginx`.

### Nginx routing

The saved Nginx configuration whitelists individual API PHP files. Add these locations inside the HTTPS `server` block, beside the existing API route entries:

```nginx
location = /api/v1/account {
    rewrite ^ /api/v1/account.php last;
}
location = /api/v1/account.php {
    internal;
    include snippets/fastcgi-php.conf;
    fastcgi_pass unix:/run/php/php8.3-fpm.sock;
}
```

Then run `sudo nginx -t && sudo systemctl reload nginx`.

No database migration is expected: the implementation uses the existing `users`, `api_tokens`, `manufacturers`, `email_change_verifications`, and `audit_logs` tables used by the web account workflow.

## API contract

- `GET /api/v1/account`: returns the current profile and manufacturer application.
- `POST /api/v1/account` JSON actions:
  - `update_profile`: `full_name`, `phone`
  - `change_password`: `current_password`, `new_password`, `confirm_password`
  - `request_email_change`: `new_email`
  - `confirm_email_change`: `email_code`
  - `submit_manufacturer_application`: `company_name`, `registration_number`, `tax_number`, `country`, `address`, `contact_person`, `email`, `phone`

All requests require the existing `Authorization: Bearer <token>` header. Manufacturer applications retain the web workflow's active-user eligibility, required fields, length limits, duplicate registration/tax checks, pending/rejected/approved states and audit logging.

## Important

Back up the existing PHP files before replacement. Do not deploy the API changes until both `php -l` checks pass. After deployment, test with a normal user account first; only then test a manufacturer account.
