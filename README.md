# GestureX

GestureX is an early Android prototype for on-device hand gesture recognition.

## Current prototype (v0.2.0)

- Kotlin + Jetpack Compose interface.
- CameraX front-camera preview.
- Runtime camera permission request.
- MediaPipe Tasks Vision Hand Landmarker.
- Local gesture classification for **Open palm** and **Closed fist**, with a general **Hand detected** state for other poses.
- Hand-landmarker model is downloaded during the build and verified with SHA-256 before packaging.
- Camera frames are processed on-device; the app does not record or upload them.

## Requirements

- Android 8.0 (API 26) or newer.
- A front-facing camera.
- Internet access is needed during the first cloud build to fetch the verified model. The model is bundled into the resulting APK, so the app does not need to download it at runtime.

## Install the debug APK

1. Download the GestureX-debug artifact from a successful GitHub Actions run.
2. Extract app-debug.apk from the ZIP.
3. Transfer the APK to the Android phone and open it.
4. If Android asks, allow installation from the app used to open the APK.
5. Open GestureX and grant camera permission.

The debug APK is for testing, not a Play Store release.

## Build

The repository includes a GitHub Actions workflow that builds the debug APK in the cloud. Open the Actions tab and download the GestureX-debug artifact from a successful run.

## Current limitations

- This is an early prototype, not a finished gesture-control product.
- Only basic pose labels are implemented; no custom gesture editor or action mappings yet.
- It does not control other apps, volume, media playback, or system navigation.
- Recognition has not yet been validated on a physical Galaxy S24.
- The initial classifier uses simple finger landmark comparisons and may be sensitive to hand orientation, camera framing, and lighting.

## Privacy

Camera permission is requested at runtime. Frames are analysed locally and are not saved or sent to a server by this app.

## Project status

Prototype build succeeds in GitHub Actions. Physical-device testing and the next development milestones remain.
