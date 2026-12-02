# AHAM - Implementation Log

Each phase was applied to the real repository and verified with a build; the
debug APK was then installed on an Android 36 emulator and inspected visually.

## Phase 0 - Baseline

- Cloned `TeamNewPipe/NewPipe` (`master`, 0.29.3).
- `:app:assembleDebug` on untouched sources -> **BUILD SUCCESSFUL in 4m 13s**,
  APK 40.5 MB. Toolchain proven before any edit.

## Phase 1 - Identity and design system

Applied:

- `app/build.gradle.kts`: `applicationId = "com.aham.app"`, app names `AHAM`,
  `AHAM Dev`, `AHAM Continuous`. Namespace and Java packages stay `org.schabi.newpipe`
  (renaming them buys nothing and breaks a 435-file package tree).
- `AndroidManifest.xml`: `android:roundIcon` added.
- `res/values/colors.xml`: full AHAM token set + retuned theme colours (names unchanged).
- `res/values/colors_services.xml`: every service brand colour mapped to the AHAM
  palette (no YouTube red, no SoundCloud orange).
- `res/values/styles.xml`: `colorPrimary` = ivory/charcoal surface, `colorAccent` =
  terracotta, explicit status/navigation bar colours, `windowLightStatusBar`,
  ink/ivory `actionColor`, `colorControlActivated` = accent, AHAM progress drawable,
  global `fontFamily` and text-appearance overrides.
- `res/values/styles_services.xml`: service variants rewritten to the same palette
  (style names and `tools:keep` preserved, because `ThemeHelper` resolves them by name).
- `res/values/typography.xml` + `res/values-night/typography.xml`: the nine AHAM
  text appearances.
- `res/values/styles_aham.xml`: library row/hairline styles.
- Splash: `splash_background.xml` (ivory + arch mark) and a `drawable-night` twin.
- Icons: generated arch mark for `mipmap-*` (legacy PNGs, round, adaptive foreground),
  TV banner, splash marks; `ic_aham_monochrome.xml` for Android 13 themed icons.
- Fonts: Inter 4.1 static (Regular/Medium/SemiBold/Bold) + Tiro Devanagari Hindi.

Failure found and fixed: the appcompat attributes `textAppearanceLarge/Medium/Small`
do not exist as library attrs in this AppCompat version -> AAPT link error; only the
`android:` variants are set in the theme.

Verification: **BUILD SUCCESSFUL**, `aapt2 dump badging` shows
`package: name='com.aham.app.debug'`, `application-label:'AHAM Dev'` for all locales.

## Phase 2 - Navigation shell and Library

- `activity_main.xml` restructured: the coordinator (content + toolbar + mini player)
  sits in a vertical `LinearLayout` above a hairline and a `BottomNavigationView`,
  so lists never scroll under the tab bar and the mini player docks above it.
- New `menu/aham_bottom_nav.xml`, four 24dp line icons, checked-state colour
  selectors (`res/color` + `res/color-night`).
- `toolbar_layout.xml`: permanent `aham_wordmark` (अहम् + AHAM) in the app bar.
- `MainActivity`: `setupBottomNavigation()`, `setBrandedToolbar()`,
  `selectBottomNavTab()`, back-stack listener that returns the shell to Home,
  and drawer-tab ids for Library.
- `LibraryFragment` + `fragment_aham_library.xml`: real rows into History,
  Bookmarked playlists, Downloads and Subscriptions via `NavigationHelper`
  (no placeholder data, no dead taps).
- `NavigationHelper.openLibraryFragment(...)`.

Failures found and fixed:
1. `Aham.LibraryRow` implicitly required a parent style `Aham` -> added `parent=""`.
2. `app:tint` is not a valid style item name -> the AppCompat attr is plain `tint`.
3. `rootProject.name = "AHAM"` broke `:shared:compileAndroidMain`, because Compose
   Multiplatform derives `newpipe.shared.generated.resources` from the root project
   name. Reverted to `NewPipe` (Gradle-internal only, never user-facing).

Verification: **BUILD SUCCESSFUL**; installed on emulator; screenshot confirms the
four-tab bar, the wordmark and the palette.

## Phase 3 - Editorial feed, kiosk strip, shell title, player tone

Observed on device: the kiosk fragment re-set an action-bar title ("Live") that
painted over the wordmark, and the kiosk tab strip hardcoded white tint/indicator on
what is now an ivory app bar, so it was invisible.

Applied:

- `MainActivity.setTitle()` override: while the start destination is selected the
  shell owns the app bar, so late fragment titles are swallowed.
- `fragment_main.xml`: 52dp tab strip, ink/stone icon tint via selector, terracotta
  2dp indicator inset to the tab, 18dp tab padding.
- `list_stream_item.xml`: rewritten as an editorial item - full-width 16:9
  `centerCrop` frame, 2dp duration badge, 15sp title, 13sp channel, 12sp metadata,
  2dp progress hairline, no card/border/shadow. All Groupie-bound ids preserved.
- `player.xml`: surface `#10100F`, control scrim token `#5C10100F`, 16sp title.
- `toolbar_search_layout.xml`: 16sp Inter input.
- `drawable/aham_duration_badge.xml`.

## Known remaining work

- The feed, search results, channel/playlist screens share `list_stream_card_item.xml`
  and `list_stream_grid_item.xml`; they still use the upstream card proportions
  (correct, but less editorial than the list item).
- Settings screens inherit the new palette and type automatically but keep their
  upstream layout structure.
- `About`/licence copy is intentionally left closer to upstream wording: the GPL
  attribution must remain truthful. Product name strings are AHAM where they are
  user-facing brand text.
- TV/leanback layout variants are not re-tuned; the four-tab bar is phone-oriented.
