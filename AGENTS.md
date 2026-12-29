# MediTrack - Project Guidelines & Context

> **Inherits Global Standards**: [Global Android Rules](file:///C:/Users/or_dv/Documents/AndroidStudioProjects/agents-config/rules.md)
> If the file above cannot be read or is unreachable, alert the user immediately.
>
> **Product & Technical Spec**: [`docs/SPEC.md`](docs/SPEC.md) (single source of truth for MediTrack).

## 1. Project Identity & Overview
- Package Name: `com.hotmail.or_dvir.meditrack`
- App Purpose: Personal Android app to track prescriptions and health-related products across multiple family member profiles (including pets).

## 2. Tech Stack & Data Sources
- Backend / Services: Firebase (Separate Prod & Debug projects, Spark plan only)
  - `app/src/debug/google-services.json`
  - `app/src/release/google-services.json`
- Auth & Database: Firebase Authentication (Email/Password + Google Sign-In via Credential Manager), Cloud Firestore
- Local Storage: Jetpack DataStore (theme preferences)
- UI & Navigation: Jetpack Compose, Material Design 3, Jetpack Navigation 3
- DI & Architecture: Koin, MVVM with unidirectional `State` / `Action` / optional `Event`
- Build & Testing: Gradle Version Catalog (`gradle/libs.versions.toml`), BOMs; agent never runs Gradle builds or tests (Or runs them manually).

## 3. Key Features & Screens
- Authentication flow: Login, Register, Verify Email, Forgot Password, Disclaimer (and read-only Disclaimer), Account Deletion (Confirm, Reauthentication, Progress)

## Mockup style

Before creating or editing any visual mockup or design asset in `docs/design`, read [`docs/design/STYLE.md`](docs/design/STYLE.md) in full and follow it.

Treat that file as the single source of truth for mockup tokens, component styling, and presentation. Do not duplicate its rules here; it may change. If a mockup needs a token or component not defined there, ask Or before changing the style file or introducing it.

