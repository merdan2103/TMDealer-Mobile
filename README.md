# TMDealer Mobile

Native Android application for the TMDealer product identification platform.

## Current implementation

- Welcome screen with sign-in and registration entry points
- Login against the production TMDealer API
- Registration with required-field, email, password-length and confirmation validation
- Six-digit email verification and resend-verification flow
- Bearer-token session handling and automatic local token clearing after HTTP 401
- Role-aware User and Manufacturer dashboards
- Camera QR scanning using CameraX and Google ML Kit
- Product verification through the existing scan API
- Manufacturer sale registration through the existing sell API
- Scan history and account statistics
- English UI labels; multilingual content can be expanded in subsequent iterations

## Android stack

- Kotlin
- Jetpack Compose and Material 3
- Retrofit, Gson and OkHttp
- CameraX and Google ML Kit Barcode Scanning
- GitHub Actions

## Production API

Base URL: https://tmdealer.nstruebel.com/

The Android app calls the existing `/api/v1/` endpoints. No separate mobile backend or database is introduced.

## Build

Push to `main` or run the **Android CI** workflow manually. The debug APK is published as a workflow artifact.

## Important backend note

The Android client expects the login endpoint to issue tokens for both `user` and `manufacturer` roles. The production login handler previously returned an authorization error for roles other than `user`; that server-side role check must be updated before manufacturer accounts can sign in. The Android repository does not contain the PHP backend.
