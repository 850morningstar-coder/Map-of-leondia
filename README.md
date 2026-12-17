# Leonida Map

An interactive GTA 6 Leonida companion map for Android built with Jetpack Compose and Material 3, styled in a Vice Sunset dark neon theme.

## Download the APK from GitHub Actions

Every push to `main` (or manual run) automatically compiles, tests, and packages an installable Android APK.

1. Open your repository on GitHub and click the **Actions** tab.
2. Select the latest **Build Leonida Map APK** workflow run (or click **Run workflow** to trigger a fresh build on demand).
3. Scroll down to **Artifacts** and click **LeonidaMap-debug-apk** to download the zip containing `LeonidaMap-debug.apk`.
4. Extract `LeonidaMap-debug.apk` and open it on your Android device to install (enable **Install unknown apps** if prompted).

### Direct Mobile APK Download (No Unzipping)

To generate a direct one-tap `.apk` link on GitHub's **Releases** page:

```bash
git tag v1.0.0
git push origin v1.0.0
```

GitHub Actions will automatically create a release with `LeonidaMap-debug.apk` attached as a direct download.

## Local Build

If you prefer building locally with Android Studio or the command line:

```bash
# Restore the debug signing keystore once
base64 -d debug.keystore.base64 > debug.keystore

# Run unit tests and assemble the debug APK
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

The output APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
