# Sahyadri-Samrakshane

Native Android "Forest Sentinel" app for reporting ecological alerts in the Western Ghats.

## What Is Included

- Kotlin + Jetpack Compose mobile-first UI.
- Role-first auth flow for Citizen or Officer.
- Firebase Phone Auth path with demo fallback OTP `1234` when Firebase is not configured.
- Room offline cache for alerts, users, and profile feedback.
- WorkManager sync queue that uploads pending reports when connectivity returns.
- CameraX full-screen evidence capture with front/back camera switch.
- Fused Location Provider high-accuracy GPS lock.
- Firebase Firestore + Storage sync layer.
- Firebase AI Logic powered Vana eco-education chat using Gemini.
- English, Kannada, and Hindi UI labels.
- Profile dashboard with profile photo pan/zoom cropper, auto-sync, language, and feedback.

## Open In Android Studio

1. Open this folder in Android Studio.
2. Let Gradle sync dependencies.
3. Run the `app` configuration on an emulator or Android device.

## Firebase Setup

The app builds in demo mode without Firebase config. To enable real OTP, Firestore, Storage, and Gemini:

1. Create a Firebase project.
2. Register Android package `com.sahyadri.samrakshane`.
3. Download `google-services.json`.
4. Place it at `app/google-services.json`.
5. Enable Firebase Authentication phone provider.
6. Enable Cloud Firestore and Firebase Storage.
7. Enable Firebase AI Logic with the Gemini Developer API provider.

The Gradle script automatically applies the Google Services plugin when `google-services.json` is present.

## Current Data Tables

- `alerts`: `id`, `type`, `status`, `userId`, `timestamp`, GPS/photo fields, `offline`, `syncState`.
- `users`: `phoneNumber`, `role`, `name`, `photoUrl`, `autoSync`, language, active session flag.
- `feedback`: `id`, `userId`, `userName`, `content`, `rating`, `timestamp`.

## Notes

This workspace does not currently expose a local Gradle or Android SDK installation, so build verification should be done from Android Studio after sync.
