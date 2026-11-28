# SafeConnect — KMP Women Safety App

A Kotlin Multiplatform (KMP) mobile application built with **Compose Multiplatform**, **ViewModel**, **Repository Pattern**, and **Room KMP (SQLite)** targeting Android and iOS.

## Architecture (Clean MVVM + Unidirectional Data Flow)
`Compose Multiplatform UI (app/shared)` ➔ `SafetyViewModel (StateFlow)` ➔ `SafetyRepository` ➔ `SafetyDao & Room SQLite DB (core)`

## Key Features
- **SOS Emergency Trigger:** Instant demo SOS dispatch with live GPS status and cancellation state.
- **Trusted Emergency Contacts (CRUD):** Add and remove emergency contacts persisted locally via Room KMP SQLite.
- **Live Location Sharing Toggle:** Real-time location sharing status card.
- **Safety & SOS Alert History:** Chronological audit log of triggered alerts stored in the local database.

## Project Structure
- `:core` — Shared KMP business logic, Room Entities (`EmergencyContact`, `SafetyAlertLog`), `SafetyDao`, `SafetyDatabase`, platform `expect/actual` DB builders, and `SafetyRepository`.
- `:app:shared` — Shared Compose Multiplatform UI (`App.kt`) and `SafetyViewModel`.
- `:app:androidApp` — Android entry point (`MainActivity`).
- `:app:iosApp` — iOS entry point.