# TMDealer Mobile

Native Android client for the TMDealer product identification platform.

## Android features

- Branded TMDealer QR launcher icon and splash/system theme
- Welcome screen with Sign In and Create Account actions
- Login and registration using the existing TMDealer API
- Six-digit email verification and resend-verification flow
- Bearer-token session handling
- Buyer dashboard with bottom navigation for Home, QR Scanner, History and Profile
- Retail Seller profile application and approved-profile sale registration
- No Manufacturer or Dealer application, dashboard, or product-management features in the mobile app
- QR scanning with CameraX and Google ML Kit
- Product verification and product details
- Retail Seller sale registration using an approved Retail Seller business profile
- Scan history and account statistics
- Account page matching the TMDealer website:
  - Profile details and profile update (full name and phone)
  - Change password (current password + new password confirmation; 12-character minimum)
  - Change email with six-digit verification
  - Retail Seller business-profile application through the existing `/api/v1/profiles` endpoint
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

The Android repository does not automatically deploy PHP files to the VPS. Before testing account settings, deploy the PHP files in `server-api/` and add the documented Nginx route for `/api/v1/account`. The mobile app uses the existing `/api/v1/profiles` endpoint for Retail Seller applications and profile activation. Back up the existing server files and run PHP syntax checks before replacing them.

## Build

Push to `main` or run the **Android CI** workflow manually. The debug APK is published as a workflow artifact.


## Mobile role scope

The Android app is intended for Buyers and Retail Sellers only. Buyers can scan QR codes, view product verification results, and review their scan history. Users may apply for an approved Retail Seller business profile from Account Settings; once approved, the app activates that profile and exposes sale registration after scanning an eligible product QR code. Manufacturer and Dealer applications and all Manufacturer/Dealer workspaces remain website-only.

**Buyer purchase confirmation:** the current server API exposes QR scanning and Retail Seller sale registration, but no dedicated Buyer purchase-confirmation endpoint was found in the server repository. The app must not simulate or locally record a purchase; this action requires a server-side endpoint and transaction rules before it can be enabled.
