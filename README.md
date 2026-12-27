# Payquick for Android

Native Android rewrite of the Payquick utility payment platform using **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Room**, and **DataStore**.

## Features Ported

- **Public Welcome Screen**: Hero artwork, everyday utility overview (Airtime, Data, Electricity, Cable TV, Wallet, Receipts), three-step guide, standard checkout vs optional PQ-AI roadmap, and expandable FAQs.
- **Authentication**: Account registration and sign-in with email validation, 12-character password minimum on registration, and salted PBKDF2-HMAC-SHA256 hashing stored locally.
- **Adaptive Workspace Shell**: Bottom `NavigationBar` on phones and `NavigationRail` on tablets/foldables, edge-to-edge display, and back-stack handling.
- **Overview Dashboard**: Wallet balance card with show/hide toggle, saved meters summary, quick service shortcuts, recent activity preview, and informational PQ-AI roadmap card.
- **My Meters & Electricity Quotes**: Full CRUD for prepaid/postpaid meters across all 10 Nigerian DISCOs, preview verification, whole-naira quote calculation (₦500–₦200,000), quote expiration, manual token fallback status, and password-confirmed preview order logging.
- **Standard VTU (Airtime, Data & Cable TV)**: MTN, Airtel, Glo, 9mobile, DStv, GOtv, and StarTimes selectors with brand colors, reference plan catalogs (ported from fallback definitions), Nigerian phone/smartcard validation, quote review, and history.
- **Wallet**: Ledger balance overview, quick funding presets (₦500–₦20,000), fee breakdown, and preview funding intent logging.
- **Activity & Receipts**: Funding/order totals, category filter chips, unified transaction list, and modal receipt sheet with reference numbers and copyable STS token display when present.

## Preview Mode & TODOs for Live Backend

Financial execution remains **fail-closed / preview only**, matching Payquick 2.0's safety gates:

- **Live Backend API**: Configure `VITE_API_URL` or `PAYQUICK_API_URL` (HTTPS) in the AI Studio Secrets panel (`.env`) and wire `PayquickRepository` to the deployed Flask API endpoints.
- **Paystack / Flutterwave Funding**: Live hosted checkout and signed webhook verification are intentionally stubbed (`TODO` in `PayquickRepository`).
- **VTpass Utility Vending & Live Catalog**: Data/TV bouquets currently use the repository's reference fallback plans; live meter verification, smartcard checks, and purchase execution require certified provider credentials on the server.
- **PQ-AI Assistant**: Kept strictly informational on the roadmap, matching the source app.

## Project Setup

- Language: Kotlin, UI: Jetpack Compose + Material 3
- Fonts: Bundled locally (`Plus Jakarta Sans`, `Inter`, `JetBrains Mono`)
- Storage: Room (`payquick_preview.db`) + DataStore Preferences (`payquick_session`)
- Build: Android Gradle Plugin `9.1.1`, Compile/Target SDK `36`, Min SDK `24`
