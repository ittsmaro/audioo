# amends-1.0.3

Branch cut from the Audioo 1.0.3 base (tag `1.0.3-base`, commit `3b1bab3`). One release APK at the end,
after a full pass on an emulator. No feature changes, no new features, themes and Material 3 untouched.

## Stage 1 - build pipeline

- `android-actions/setup-android@v3` no longer works on the current runner image: it tries to install
  the `tools` package, which the SDK image no longer ships (`Failed to find package 'tools'`).
  Replaced with the same sdkmanager call the newer workflow uses, straight from
  `$ANDROID_HOME/cmdline-tools/latest`.
- `build-apk` now also runs on pushes to `amends-1.0.3`, so every stage gets a signed build.

## Queued

2. Drop the four unreferenced drawables.
3. Restrict the shipped APK to arm ABIs, keep every ABI in the test build.
4. Remove the five settings includes for projects that do not exist, and the unbound version-catalog
   libraries.
5. Keep English, Arabic, Spanish and French; drop the other thirteen locales.
6. Fix the language chooser: on API 33+ it opens the system per-app screen and the setter is a no-op;
   on older versions the list is guessed from `assets.locales`.
7. Full Modern Standard Arabic strings plus RTL review of every screen.
