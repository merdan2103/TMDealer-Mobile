# TMDealer Mobile

Native Android client for the TMDealer product identification platform.

## Android features

- Branded TMDealer QR launcher icon and splash/system theme
- Welcome screen with Sign In and Create Account actions
- Login and registration using the existing TMDealer API
- Six-digit email verification and resend-verification flow
- Bearer-token session handling
- Role-aware User, Manufacturer, Dealer and Retail Seller dashboards
- Business profile management using `/api/v1/profiles`: Manufacturer (one own brand), multiple separate Dealer profiles, Retail Seller, application statuses and per-token active-profile switching
- Dealer applications can select an existing approved brand or submit a new brand for administrator approval
- QR scanning with CameraX and Google ML Kit
- Product verification and product details
- Manufacturer sale registration
- Scan history and account statistics
- Account page matching the TMDealer website:
  - Profile details and profile update (full name and phone)
  - Change password (current password + new password confirmation; 12-character minimum)
  - Change email with six-digit verification
  - Business profile list and active profile switching
  - Manufacturer, Dealer and Retail Seller applications with the same role restrictions as the website
  - Dealer selection of an existing brand or application for a new brand
  - Pending, approved and rejected profile states
- System Back navigation returns to the previous screen
- Safe drawing insets keep the UI clear of Android status and navigation bars
- Updated, more informative landing page

## Android stack

- Kotlin
- Jetpack Compose and Material 3
- Retrofit, Gson and OkHttp
- CameraX and Google ML Kit Barcode Scanning
- GitHub Actions

## Production API

Base URL: https://tmdealer.nstruebel.com/

The mobile client uses the `/api/v1/` API, including `/api/v1/profiles` for business profiles and the account endpoint described in [server-api/README.md](server-api/README.md).

## Server deployment required

The Android repository does not automatically deploy PHP files to the VPS. Before testing account settings or business-profile applications, deploy the PHP files in `server-api/` and verify that Nginx routes both `/api/v1/account` and `/api/v1/profiles` to their PHP endpoints. Back up the existing server files and run PHP syntax checks before replacing them.

## Build

Push to `main` or run the **Android CI** workflow manually. The debug APK is published as a workflow artifact.
