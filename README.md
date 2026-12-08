# JARVIS Android starter

This starter app provides tap-to-talk Bengali speech recognition and Android text-to-speech replies.

## Build from a phone with GitHub Actions
1. Create a new GitHub repository.
2. Upload the CONTENTS of this folder to the repository root.
3. Open the repository's Actions tab and enable Actions if asked.
4. Select **Build JARVIS APK** and tap **Run workflow**.
5. When finished, open the workflow run and download **JARVIS-debug-APK**.
6. Extract the downloaded artifact and install `app-debug.apk`.

This starter does not yet contain Gemma integration or an always-listening wake word. Those are separate next steps requiring compatible runtime integration and Android microphone foreground-service permissions.
