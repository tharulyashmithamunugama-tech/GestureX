# Security Policy

## Supported versions

GestureX is an experimental Android project. Only the latest source on the default branch is considered for security fixes. Development builds are not production-certified.

## Reporting a vulnerability

Please do not publish exploit details, private data, credentials, or access tokens in public issues. Contact the repository maintainer privately through GitHub's security advisory/reporting feature when available. If private reporting is not enabled, open a minimal issue asking for a private contact route without including exploit details.

## Security boundaries

- GestureX camera processing is intended to remain on-device.
- Accessibility control is optional and must be enabled explicitly by the device owner.
- GestureX does not claim to protect the Android operating system or other apps from all threats.
- GitHub Actions checks are automated safeguards, not continuous incident response or a guarantee that code is vulnerability-free.
- Never disable Google Play Protect, Android permission controls, or device security features to install a development build.
- Release signing keys and passwords must never be committed to this repository. Use protected GitHub Actions secrets only after a trusted release process is established.

## Build and release trust

Use only APKs linked from this repository's official GitHub Actions artifacts or Releases. Verify the published SHA-256 checksum before installation. Development APKs may trigger Play Protect warnings and are not intended for general distribution.
