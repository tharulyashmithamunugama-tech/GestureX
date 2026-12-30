# GestureX

GestureX is an Android prototype for local hand tracking and user-authorized phone controls.

## Live index-finger pointer (experimental)

- MediaPipe tracks the index fingertip and thumb position locally on the phone.
- A floating pointer follows the index fingertip across the display while tracking is active.
- Pinching the thumb and index finger triggers a simulated tap.
- Moving while pinched sends short drag-like touch segments; true continuous dragging still needs device-level tuning.
- Camera tracking runs in an explicitly started camera foreground service with an ongoing notification, so the user can switch apps while tracking remains active.
- The user can stop tracking from GestureX. Camera frames are processed on-device and are not recorded or uploaded.

## Existing gesture controls

- Open palm = play/pause; closed fist = previous track; peace sign = next track.
- Thumbs up/down = volume controls.
- Pointing gestures = scrolling.
- Home and Back buttons are available inside GestureX.
- App shortcuts launch selected installed apps.

## Required setup

1. Grant GestureX camera permission.
2. Open Android Settings → Accessibility → Installed apps / Downloaded apps → GestureX phone controls, and enable it. This is required for the floating pointer and simulated taps.
3. Return to GestureX and press **Start finger pointer**. An ongoing camera-use notification appears while tracking is active.
4. Press **Stop pointer** in GestureX to stop the camera service and remove the pointer.

Accessibility is explicitly user-enabled. The service requests gesture dispatch but does not retrieve window contents or read screen text. The camera foreground service is started from the visible app after camera permission is granted.

## Requirements and build

- Android 8.0 (API 26) or newer; camera foreground service requires Android 10+ for the typed service declaration.
- Front-facing camera.
- Internet access during the cloud build to fetch and verify the bundled MediaPipe model.
- Build the debug APK using the GitHub Actions workflow and install the generated artifact.

## Limitations and testing

- This is an experimental development build, not a finished or Play Store-ready release.
- Finger-to-screen mapping is a basic normalized-coordinate mapping; front-camera mirroring, device display cutouts, rotation, and camera framing may require calibration.
- Pinch-to-tap and segmented drag behavior can vary by app and Android version. Continuous long-press dragging is not yet guaranteed.
- The pointer requires GestureX Accessibility to be enabled and the camera foreground service to remain active.
- A successful cloud build does not prove behavior on a physical Galaxy S24; device testing is required before relying on it.

## Privacy

Camera permission is requested explicitly. Frames and hand landmarks are processed locally; GestureX does not save or upload camera frames. The Accessibility service does not inspect window content.
