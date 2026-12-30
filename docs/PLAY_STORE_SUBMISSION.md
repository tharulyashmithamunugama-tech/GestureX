# Google Play submission checklist

GestureX is currently an experimental general-purpose hand-gesture control app. It must not claim to be an accessibility tool for people with disabilities unless the app's primary purpose and product design genuinely meet Google's accessibility-tool criteria.

## Current policy-sensitive features

- Camera permission and a camera foreground service for hand tracking.
- Optional AccessibilityService used for user-triggered gesture dispatch: taps, drag-like segments, scrolling, Home and Back.
- The service declares `canRetrieveWindowContent=false` and its event callback does not inspect screen contents.
- The app must show the in-app Accessibility disclosure before opening Android Accessibility settings, and users must be able to decline.
- Gesture actions start paused and are triggered by user hand gestures; do not add autonomous actions or decision-making.

## Required Play Console declarations

- Complete the AccessibilityService permission declaration accurately. Describe the exact gesture dispatch functionality and why it is core to the app.
- Provide a review video showing app launch, the full in-app disclosure, the affirmative consent action, enabling the service in Android settings, the core gesture feature, and the declined-consent path.
- Complete the Foreground Service declaration for the camera service. Explain that the user explicitly starts camera hand tracking and sees an ongoing foreground-service notification.
- Complete the Data safety form based on the final release binary and all included SDKs. Do not assume this draft privacy policy replaces the Data safety form.
- Add the publicly accessible privacy policy URL to the store listing and inside the app.
- Prepare accurate store listing text, screenshots, support contact details, content rating, app access instructions, and target audience declarations.

## Technical release requirements

- New app submissions must target the current Play-required API level. As of 31 August 2026, the published requirement is Android 16 / API 36 or higher.
- Build and test a release Android App Bundle (AAB), not only a debug APK.
- Configure Play App Signing and a protected upload key. Never commit keystores, passwords, or signing secrets to source control.
- Test the release on supported physical devices, including camera start/stop, permission denial, background/foreground transitions, rotation, and Accessibility opt-out.
- Resolve all policy, security, and crash issues before submitting for review.

## Important limitations

Passing CI, CodeQL, or a local test does not mean Google Play has approved the app. Only Google can make the final review decision. The app's developer account owner must meet Google Play's age, identity, and account requirements.
