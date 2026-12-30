# Omni
An expandable, offline-first Android hub for games, tools and AI utilities.

## Build
Use JDK 17, Android SDK 35 and Gradle 8.9. Open the root with Android Studio or run `gradle :app:assembleDebug`. GitHub Actions also builds a downloadable debug APK after pushes to main. Find **Omni-debug-apk** in the successful workflow run's Artifacts section.

## Current release
- Dashboard and category navigation (Home, Games, Tools, AI).
- Offline Pong against a computer opponent. Drag horizontally, first to seven wins; pause or restart from the game.
- Tools and AI are intentionally empty until their modules are implemented. The app requests no permissions.

## Extend
Implement `core.Module` (metadata, category, screen factory and optional lifecycle callbacks) in a dedicated package and register it in `core.ModuleRegistry`. The hub automatically lists registered modules on Home and their matching category. Use the shared `Theme` helpers for consistent styling.
