# amends-1.0.3

Branch cut from the Audioo 1.0.3 base (tag `1.0.3-base`, commit `3b1bab3`). One release APK at the
end, after a full pass on an emulator. No feature changes, no new features, themes and Material 3
untouched.

## Stage 1 - build pipeline

- `android-actions/setup-android@v3` no longer works on the current runner image: it tries to
  install the `tools` package, which the SDK image no longer ships (`Failed to find package
  'tools'`). Replaced with the sdkmanager call from `$ANDROID_HOME/cmdline-tools/latest`, the same
  one the newer workflow already used.
- `build-apk` also runs on pushes to `amends-1.0.3`, so every stage gets a signed build.

## Stage 2 - unreferenced drawables

- Removed `bg_appwidget`, `bg_background_circle`, `ic_clock`, `ic_play_circle`. Nothing references
  them: the widget layouts use `bg_appwidget_default`, which stays.

## Stage 3 - ABIs

- The shipped APK carries `armeabi-v7a` and `arm64-v8a`. `-PfullAbis=true` keeps `x86`/`x86_64` so
  the same code can be installed on the x86_64 emulator for the screenshot pass.

## Stage 4 - build configuration cleanup

- `settings.gradle.kts` no longer includes the five projects that do not exist (`:app:sync`,
  `:data:sync`, `:domain:sync`, `:shared:app:sync`, `:libs:fsync:impl`).
- Ten libraries nothing binds removed from the version catalog: `workManager`, `workManagerRx`,
  `dropboxSdk`, `dropboxAndroidSdk`, `playServicesAuth`, `androidXCredentials`,
  `credentialsPlayServicesAuth`, `googleId`, `libgDrive`, `libgoogleApi`.

## Stage 5 - languages

- English only. The thirteen other locales are gone, and so are Spanish and French. `values/` is the
  single string set; `locales_config.xml` declares `en`.

## Stage 6 - language chooser

- The chooser no longer hands off to the system per-app language screen on API 33+ (its setter was a
  no-op there) and no longer builds its list by comparing one string out of `assets.locales`. It is
  the app's own dialog with an explicit list, and the choice is persisted and applied in
  `attachBaseContext`.
- The list holds the one shipped language plus "Follow system language".

## Stage 7 - test harness

- `screenshots` workflow: builds the release APK with every ABI, pushes six tagged tracks (one with
  cover art and a lyrics frame), installs, and runs `scripts/capture_screens.py`, which taps by
  visible text and dumps the on-screen texts next to each screenshot.
