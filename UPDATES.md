# Publishing APK updates

Version 1.0 has no update checker. Share the signed 1.1 APK directly with those users once. Anyone moving from a debug build with a different signing key must uninstall the old app first, which can erase local data. Use the 1.1 release key for all future updates.

On future launches, 1.1 and later check the latest public GitHub release. A Git push alone does not publish an APK.

| App version | versionCode | GitHub tag | Attached file |
| --- | --- | --- | --- |
| 1.1 | 2 | v1.1 | WhatToWatch-2.apk |
| 1.2 (example) | 3 | v1.2 | WhatToWatch-3.apk |

1. Increase versionCode in app/build.gradle.kts for each release. Set versionName to the display version.
2. Build an APK with the original application ID and signing key. Compare the original and new APKs using Android SDK Build Tools `apksigner verify --print-certs` on each file. Check that the signer SHA-256 fingerprints match. Keep keystores and passwords private.
3. Test installing over the previous version on a test device. If Android rejects the update, check the signing key and version code before proceeding. Uninstalling may remove user data.
4. Rename the signed file exactly as shown above using its actual versionCode. The app reads the number in the filename before downloading the APK.
5. On [GitHub Releases](https://github.com/JohnNck/WhatToWatch/releases), create a release with a lowercase v tag, add short plain-text notes, attach the APK and publish as the latest stable release. The files are public.
6. Launch the previous checker-enabled version in a fresh session. Check the notes, download the APK and open it to confirm the Android installation prompt. After installation, reopen the app and confirm the prompt is gone.

The app skips unavailable releases and network errors. Later dismisses the prompt until a new main activity session. Android handles installation.
