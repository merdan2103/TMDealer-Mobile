# TMDealer Mobile

Native Android client for the TMDealer product identification platform.

## Android features

- Branded TMDealer QR launcher icon and splash/system theme
- Welcome screen with Sign In and Create Account actions
- Login and registration using the existing TMDealer API
- Six-digit email verification and resend-verification flow
- Bearer-token session handling
- Role-aware User and Manufacturer dashboards
- QR scanning with CameraX and Google ML Kit
- Product verification and product details
- Manufacturer sale registration
- Scan history and account statistics
- Account page matching the TMDealer website:
  - Profile details and profile update (full name and phone)
  - Change password (current password + new password confirmation; 12-character minimum)
  - Change email with six-digit verification
  - Manufacturer application with the same company fields and required/optional rules as the website
  - Pending, approved and rejected application states, including resubmission after rejection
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

The mobile client uses the existing `/api/v1/` API and the additional account endpoint described in [server-api/README.md](server-api/README.md).

## Server deployment required

The Android repository does not automatically deploy PHP files to the VPS. Before testing account settings or Manufacturer sign-in, deploy the four PHP files in `server-api/` and add the documented Nginx route for `/api/v1/account`. Back up the existing server files and run PHP syntax checks before replacing them.

## Build

Push to `main` or run the **Android CI** workflow manually. The debug APK is published as a workflow artifact.
