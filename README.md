# GestureX

GestureX is an Android prototype for local hand-gesture recognition and foreground phone controls.

## Current control prototype

- Kotlin + Jetpack Compose, CameraX and MediaPipe Tasks Vision.
- Front-camera hand detection while GestureX is open; no background camera service.
- Local landmark classification for open palm, closed fist, thumbs up/down, peace sign and pointing.
- Gesture actions are paused by default and must be explicitly enabled in the app.
- Stable-frame filtering and a cooldown reduce accidental repeated actions.
- Media actions: open palm = play/pause, closed fist = previous track, peace sign = next track.
- Volume: thumbs up/down.
- Scrolling: pointing gestures, after the user explicitly enables the GestureX Accessibility service.
- Home and Back buttons are available in the app after Accessibility is enabled.
- App shortcuts launch selected installed apps from the app's shortcut row.
- Camera frames are processed locally and are not recorded or uploaded.

## Accessibility

Scrolling and Home/Back require the user to open Android Accessibility settings and explicitly enable GestureX phone controls. The service requests gesture dispatch only and does not retrieve window content. The app does not silently enable this permission.

## Requirements

- Android 8.0 (API 26) or newer.
- Front-facing camera.
- Internet access during the cloud build to fetch and verify the bundled MediaPipe model.

## Build and install

Use the GitHub Actions workflow to build the debug APK. Download the GestureX-debug artifact from a successful run, extract app-debug.apk, install it on the phone, and grant camera permission.

## Limitations and testing

- This is a development prototype, not a finished or Play Store-ready release.
- Gesture classification uses geometric landmark heuristics; accuracy varies with hand orientation, lighting and camera framing.
- Media-key dispatch depends on Android and the active media app. Some apps may not respond identically.
- Accessibility scrolling depends on the target app and Android version.
- The new controls must be validated on a physical Galaxy S24; a successful cloud build alone does not prove device behavior.
- Camera mode is foreground-only. Closing or backgrounding GestureX stops camera use.

## Privacy

Camera permission is requested at runtime. Frames are processed on-device and are not saved or sent to a server by GestureX.
