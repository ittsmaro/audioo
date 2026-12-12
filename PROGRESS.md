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

## Stage 8 - local toolchain (verification path while CI is down)

- JDK 17 (Temurin), Android cmdline-tools, platform 36 and build-tools 36 are installed in the
  sandbox at `/downloads/toolchain`, and the Gradle 9.1 wrapper runs against them. Modules compile.
- A cold `:app:lite:assembleNowearModernRelease -PfullAbis=true` takes longer than the two-minute
  command window this agent has, so it is being run in successive slices; no failure so far.
- `resConfigs("en")` replaces the old sixteen-language list in `app/build.gradle.kts`.
- Uncommitted, pending a green run: a Robolectric smoke test for the language chooser
  (`app/src/test/java/com/github/anrimian/musicplayer/smoke/LocaleChooserSmokeTest.kt`) plus the
  test-only dependencies it needs.

## CI status

- Since 06:45 UTC every Actions job on this repo fails in about three seconds with no runner
  assigned (runner_name empty, zero steps, no logs), across both workflows. GitHub's status page
  reports Actions operational and Actions is enabled on the repo, so this is account-level runner
  provisioning/quota, not the workflow files. The last successful build (commit 44d0c2d) produced
  the deliverable APK: 5,159,339 bytes, signed with the 1.0.3 certificate, arm ABIs only.

## themes-drawer (new branch from 4c640fb)

### Stage 1 - eighteen themes out, two modes in

- `AppTheme` is now the resolved theme only: `themeResId` plus `isDark`, with `LIGHT`, `DARK` and
  `resolve(mode, systemNightMode)`. The eighteen theme constants, `appThemes()` and `getTheme(id)`
  are gone.
- `values/themes.xml` keeps `AudiooLight` and `AudiooDark` (the same colour attributes the old themes
  used), plus `WidgetTheme` and the two cover-shape styles. `values-v31/themes.xml` keeps the widget
  theme only; the two dynamic-colour themes are gone.
- `ThemeController` stores a mode (`light`/`dark`/`system`) instead of a theme id and migrates the
  old `theme_id` (0..17) into a mode, so an existing install never sees an id that no longer exists.
- Deleted `ThemesAdapter`, `ThemesViewHolder`, `item_theme.xml` and `fragment_settings_themes.xml`.

### Stage 2 - the theme screen

- `ThemeScreen.kt` (Compose, inside the existing `ThemeSettingsFragment` host): a Light/Dark
  segmented control, a Follow system switch with its description, and the cover shape choice
  (round/rounded) that used to live in the same screen.

### Stage 3 - the drawer is gone

- `fragment_player.xml` is a plain ConstraintLayout again; the `DrawerLayout`, the `NavigationView`
  and the drawer header are removed, together with `drawer_menu.xml`, `partial_drawer_header.xml`,
  `NavigationDrawerWrapper` and `ScreensMap`.
- The toolbar's menu button opens `NavigationMenuPopup`: Library / Playlists / Settings / About,
  icons and labels, the current screen tinted with the accent, sized like the overflow menu.
- `NavigationMenuAvailability` keeps the old drawer gating: the menu only opens at the root screen,
  outside search, outside selection mode and with the player panel collapsed.
- The drawer header used to show the current song and the file-scanning status. That state now lives
  in `PlayerHeaderState` in one place, so it can be rendered wherever it lands next; nothing draws it
  yet.

## Accent surfaces wired

- `AdvancedToolbar.applyAccentColors` — the menu/back arrow takes the accent, and the status bar
  strip the toolbar paints above itself follows it (`ToolbarBackgroundDrawable.setStatusBarColor`).
- `MainActivity` — `themeController.applyWindowColors(this)` after `setContentView`, so the window
  status and navigation bars take the accent when those switches are on.
- `ControlPanelView.applyAccentColors` — play/pause, previous, next and the seek bar progress and
  thumb take the accent; shuffle and repeat use it as their selected state.
- `SettingsItem` — settings row icons take the accent through `LocalAccentState`.
- `NavigationMenuPopup` — the current screen row in the menu takes the accent.
- Every switch persists in `ThemeController`, and a change recreates the activity, so the new
  colour is on screen immediately and survives a restart.
- "Scanning file tags" moved from the deleted drawer header into Settings, directly above
  "Rescan media storage": same `file_scanner_state` string, same missing-files message, same click
  into the missing-files dialog. `SettingsViewModel` reads the same
  `PlayerScreenInteractor.getCurrentActionsObservable()` the player screen used.

Leftovers from removing the drawer that only showed up at compile time: the data-binding import
for the deleted drawer header, the bottom-inset call that pointed at the drawer container, the
Settings view-model factory in `SettingsModule`, and two Compose names (`Dimens.contentSpacingMargin`,
`typography.subtitle`).

The menu button kept the drawer's old accessible label ("Open drawer"). It opens a menu now, so
the label says "Open navigation menu"; the smoke script looks for either wording.

The smoke script now returns to the library before opening the menu (the menu button only lives on
the library screen), and it records the theme screen in both modes.

Two bugs from the device and one rule settled:

- The theme screen was drawn without a surface of its own, so the settings list showed through it.
  It now sits in `AppScaffold`, which paints the mode's background and gives it its own scroll.
- The library play button (`AppFloatingActionButton`) kept the brand colour while the player
  controls followed the accent. It now follows the same `PLAY_CONTROLS` switch as the player.
- The switches are "where the color shows": on means that surface takes the accent. Defaults are
  the mockup's: play controls, progress, selected row and settings icons on; toolbar, status bar
  and navigation bar off. With the toolbar switch on, the toolbar background takes the accent and
  its title, subtitle and menu button switch to black or white for contrast.

## Direction change after the device test

- The accent surface tint is gone. Background and surface are back to the theme's own colours in
  both modes, and `AccentTint` is deleted. No subtle version kept.
- The accent no longer touches the player controls: play/pause, previous, next, the seek bar and the
  shuffle/repeat toggles keep their original colours, in the mini player and the full player.
- The theme screen keeps its own opaque surface and scrolling (the settings list no longer bleeds
  through).
- The old brand colours are out of the toolbar and the play button: the light toolbar follows the
  mode (white surface, dark text, the old white theme's grey status bar) instead of the purple, and
  the library play button takes the accent instead of the brand blue.
- The six surface switches are on hold: they stay on the screen and keep their stored values, but
  nothing new is wired to them until the short list is confirmed.

## After the 1:13 voice note

- Toolbar and status bar are the mode surface, never the accent: light mode is `#FAFAFA` with dark
  status icons, dark mode is the dark surface. No brand purple anywhere.
- Four dark depths, one family: every dark surface shifts by the same amount per step
  (-18 / -9 / 0 / +9), stored in `DarkShade`, applied as a theme style so XML and Compose move
  together.
- The four accent presets also apply as theme styles, so the views that read `?attr/colorAccent`
  (play buttons in lists, folder icons, dialog buttons, sliders, switches, placeholders) follow the
  chosen accent like they followed the old theme colour. A custom colour has no style, so it only
  reaches the code-drawn surfaces; that gap is reported, not hidden.
- Player controls and their progress bar stay on their own colours, as instructed, even though the
  old theme colour did drive them.

## Scope pulled back

The dark depth steps and the accent style overlay were taken back out of the branch, on the
instruction that nothing new gets executed until the user says so. What this build carries is only:
tint removed, mode-coloured toolbar and status bar, player controls on their own colours, the theme
screen's own surface, and no brand purple or brand blue left in the toolbar or the play button.

## Stage 1 of the accent work

- The six surface switches and their persistence are gone; the theme screen keeps the accent
  picker only.
- `AccentMap` is the single owner of the accent: a theme overlay for the four presets (so every
  view that reads `?attr/colorAccent` follows it, exactly the set the old theme colour drove) and a
  post-inflation pass over XML views for the parts drawn in code, wired once from
  `BaseAppCompatActivity` for every fragment view.
- `DesignTokens` + `design_tokens.xml`: spacing, radii, type sizes and the default accent read by
  both Compose and XML.
- Seek bar takes the accent in both players; transport glyphs keep their own colour; shuffle and
  repeat keep the accent as their selected state, as upstream did.

## About page, presets only, dark depths, scanning row

- About is rebuilt from static rows: name and version, two plain lines about what it is and what it
  does not do, a quiet credit line, and Source code / Licence rows. The licence ships in
  `res/raw/gpl_3_0.txt` and opens in a scrollable dialog, so it works offline and cannot drift from
  the shipped text. The upstream HTML block, the FAQ, the Crowdin and Play Store links and the old
  personal copy are gone, including the Russian copy and every string only they used. No contact row
  yet; `about_contact_email` is the single empty string waiting for an address.
- The custom accent picker is gone; the four presets stay. A stored custom value migrates to the
  nearest preset (RGB distance) the first time the controller starts.
- Dark mode has four depths (Darkest / Darker / Dark / Soft dark) in `DarkShade`, applied as a theme
  style so every dark surface moves together. The control sits under Mode and only shows when dark
  is active.
- The "Scanning file tags" row shows only while a scan runs; the missing-files banner keeps its own
  message and behaviour.

Status bar now takes the toolbar colour in every mode and shade (it used to sit one step lighter
in dark). The per-shade `*_status` colours are gone with it.
