# OWZAIN JARVIS

A native Android assistant shell for a personally controlled Android device.

## Current capabilities
- Voice input while the app is open (Android speech recognizer).
- Text-to-speech replies.
- Launch installed apps by name.
- Open the phone dialer with a number prefilled (the user confirms the call).
- Optional Accessibility Service for user-requested screen actions: Back, Home, Notifications, Quick Settings, scroll, and tap visible text.
- Optional Notification Listener that keeps a small local list of recent notification previews on-device.

## Important limits
- No root, no hidden monitoring, no permission bypass, no silent call placement.
- Android requires the user to enable Accessibility and Notification Access in Settings.
- Continuous always-listening wake word is not included: modern Android restricts background microphone use.
- A phone call cannot be autonomously placed to the owner's cellular number from this app without a supported telephony/VoIP provider and its configuration. This app opens the dialer; the user places the call.
- The app has no LLM API key bundled. Its current command router is local and rule-based. Connecting an online model requires a provider endpoint and credential.

## Build
GitHub Actions builds a debug APK on each push to main. Download it from the workflow run's Artifacts section.
