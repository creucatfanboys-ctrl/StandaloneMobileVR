# Standalone Mobile VR (Android)

Starter Android app that renders a simple 3D room in side-by-side stereo and uses the phone gyroscope for head-look. It does not stream or connect to a PC.

## Build APK
1. Install Android Studio (latest stable) and Android SDK Platform 35.
2. Open this folder as an Android Studio project.
3. Let Gradle sync. If prompted, install Android Gradle Plugin 8.7.3.
4. Connect an Android phone with USB debugging enabled, or use an emulator for a basic check.
5. Build > Build Bundle(s) / APK(s) > Build APK(s).
6. APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Notes
- This is a starter prototype, not a complete commercial VR runtime.
- Uses basic gyroscope integration, which can drift; a calibrated rotation-vector sensor or Cardboard SDK integration would improve tracking.
- Side-by-side stereo is a basic viewer; proper lens distortion correction, Cardboard viewer profiles, comfort settings, teleport controls, and controller interaction are future implementation steps.
- Use a compatible phone VR shell/headset and keep sessions short if you experience discomfort.
