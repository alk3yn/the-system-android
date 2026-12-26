# THE SYSTEM — Android source project

A personal, offline-first calisthenics RPG for Android. The interface is an original dark fantasy / hunter-system design inspired by the genre, not a copy of Arise or Solo Leveling artwork or source code.

## Current prototype features

- Android app built with Kotlin and Jetpack Compose.
- No `INTERNET` permission and no backend/account dependency.
- Local profile and body measurements (height, weight, age, waist, chest, arm, thigh).
- Private on-device progress-photo storage through Android's photo picker.
- Three beginner home-calisthenics sessions (A/B/C), each with warm-up, exercise instructions, sets, rep/time targets, rest, easier substitutions, progression guidance and cool-down.
- Exercise completion tracking and local XP rewards.
- Hunter levels and E-to-S rank thresholds.
- Achievement unlocks and workout history.
- Baseline assessment form.
- JSON export of profile, measurements and workout history.

## Important scope notes

This is the first implementation milestone, not a finished commercial-grade fitness product. The current adaptive logic is deliberately conservative and rule-based; the initial prototype records completed exercises and awards XP, but does not yet automatically rewrite an entire workout from detailed set-by-set performance. A later milestone should add per-set reps/RIR logging, movement-specific progression state, measurement trend charts, photo timeline/gallery, backup import/restore, rest timers, notification scheduling, and a proper test suite.

The JSON export does not include image files. Photos are stored in the app's private files directory and are removed if the app is uninstalled or its data is cleared. Copy photos separately before uninstalling. Export the JSON backup regularly.

The pull-up bar must be securely installed and rated for the user's weight. Do not use an unstable chair as a step. Stop exercises that cause sharp pain, dizziness, numbness or unusual symptoms. The plan is general fitness guidance, not medical care.

## Build with Android Studio

1. Install Android Studio (current stable) with Android SDK Platform 35 and a JDK 17 runtime.
2. Open this folder (`the_system`) as an existing Gradle project.
3. Allow Android Studio to sync Gradle and download the Android Gradle Plugin / dependencies.
4. Connect an Android phone with USB debugging enabled, or create an emulator.
5. Select the `app` run configuration and press Run.
6. To create an APK: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
7. The debug APK will be under `app/build/outputs/apk/debug/`.

The project uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, compile/target SDK 35 and minimum SDK 26.

## Package

- Application ID: `com.thesystem.fitness`
- App label: `THE SYSTEM`
- Version: `1.0.0` (prototype)

## Privacy

The manifest intentionally does not request internet access. User-entered data is stored in app-private SharedPreferences; selected photos are copied into app-private files. There are no analytics or advertising SDKs.

## Build an APK with GitHub Actions (no Android Studio required)

1. Create a **new private GitHub repository** for this project (for example, `the-system-android`).
2. Upload the contents of this project folder to the repository root. Keep the `.github/workflows/android-apk.yml` file and its folders; GitHub Actions needs that exact path.
3. In the repository, open **Actions** and enable workflows if GitHub asks.
4. Select **Build THE SYSTEM APK** → **Run workflow** → **Run workflow**.
5. Wait for the run to finish. Open the successful run and download the `THE-SYSTEM-debug-apk` artifact.
6. Extract the downloaded artifact ZIP. It contains `app-debug.apk`. Transfer it to your Android phone and install it. Android may ask you to allow installation from that browser or file manager.

The workflow builds a **debug APK** for personal testing. It is not a Play Store release or a signed production build. GitHub retains the downloadable artifact for 14 days; run the workflow again whenever you need a fresh build. The repository can remain private. GitHub Actions usage limits may apply to private repositories.
