# Montra — Calm Habit Tracker

> *"Small promises, kept gently."*

**Montra** (`com.montra.app`) is an offline-first, ad-free Android habit tracker, focus timer, and daily intention companion built with **Kotlin**, **Jetpack Compose (Material 3)**, **Room**, **Hilt**, **WorkManager**, **AlarmManager**, and **Google Play Billing**.

## Core Features

- **Daily Home Screen:** Week date strip, Daily Mantra card, animated Daily Progress Ring, time-of-day groups (`Morning`, `Afternoon`, `Evening`, `Anytime`), instant optimistic check-off, duration timer launch, count stepper, long-press actions, drag/accessibility reorder, and completion celebration.
- **Habit Creation & Presets:** Support for **Build** and **Quit** habits, 16+ presets across 8 categories, built-in icons & colors, flexible schedules (`Every day`, `Specific weekdays`, `X times per week`, `Monthly`, `Yearly`), start/end dates, notes, and multiple reminders.
- **Daily Mantra (Signature Feature):** 60+ original mantras, custom mantra creation, mood filtering, home rotation, morning mantra notification, and habit-to-mantra linking.
- **30-Day Journeys:** 11 JSON-driven 3-stage guided programs (*Start Small → Build Consistency → Lock In*) with day-by-day progress map and completion medals.
- **Focus & Sound:** Countdown + stopwatch foreground timer with an offline procedural `AudioTrack` ambient soundscape synthesizer (Rain, White Noise, Ocean, Forest, Brown Noise) and automatic habit minute logging.
- **Multi-Type To-Do List:** One-time, monthly, and yearly tasks with priorities, due dates, subtasks, and a completed archive.
- **Statistics & Data Ownership:** Schedule-aware, DST-safe `StreakCalculator`, 28-day interactive back-fill heatmap, overall stats, 10 achievement medals, CSV/JSON export, local backup/restore, and one-tap data deletion.
- **Ethical Freemium:** Zero ads; up to 5 active habits free, with Monthly, Yearly (7-day trial), and Lifetime plans via Google Play Billing.

## Project Structure

- `:app` — Entry point, Hilt root, typed Compose Navigation, Onboarding, Paywall, bundled JSON assets
- `:core:domain` — Pure Kotlin models, repository contracts, `StreakCalculator`, stats/quiet-hours use cases, JVM unit tests
- `:core:data` — Room database (14 entities), DAOs, JSON asset seeder, local JSON/CSV backup manager, Phase-2 `CloudBackupRepository` boundary
- `:core:designsystem` — Warm Linen & Obsidian Moss themes, Eucalyptus Sage & accent presets, typography, original *Horizon Pebble* Canvas mark
- `:core:ui` — Haptics, date formatters, accessibility helpers
- `:core:notifications` — `AlarmManager` + `WorkManager` scheduler, Quiet Hours, `Done`/`Skip`/`Snooze` notification actions, reboot/TZ/update receivers
- `:core:billing` — Google Play Billing v7+ manager & entitlement state
- `:feature:*` — `today`, `habits`, `journeys`, `focus`, `tasks`, `stats`, `mantras`, `settings`

## Build & Run

- **Unit tests (`:core:domain`):**
  ```powershell
  .\gradlew.bat :core:domain:test
  ```
- **Debug APK:**
  ```powershell
  .\gradlew.bat :app:assembleDebug
  ```
- **Launch on local emulator (`montra_pixel`):**
  ```powershell
  .\run_montra.bat
  ```
