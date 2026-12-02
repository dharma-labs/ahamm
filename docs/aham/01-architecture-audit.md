# AHAM - Architecture Audit

All statements below were read from the cloned upstream repository, not assumed.

## 1. Provenance

| Item | Value |
| --- | --- |
| Upstream | `https://github.com/TeamNewPipe/NewPipe` |
| Branch / commit | `master` @ `8e15d04` - "Bump NewPipe version to 0.29.3 (1017)" |
| Version name / code | `0.29.3` / `1017` (`buildSrc/src/main/kotlin/ProjectConfig.kt`) |
| Licence | GPL-3.0-or-later (preserved) |

AHAM is a modified NewPipe. It reuses the real extraction, playback, download,
database and background-service code; it is not a reimplementation.

## 2. Build system

| Item | Value |
| --- | --- |
| Gradle wrapper | 9.8.2 |
| Android Gradle Plugin | 9.5.0 (`gradle/libs.versions.toml`) |
| Kotlin | 2.4.21, Java toolchain 21 |
| compileSdk / minSdk / targetSdk | 37.0 / 23 / 35 |
| Build features | `viewBinding`, `buildConfig`, `resValues`, core library desugaring |

`preDebugBuild` depends on `runCheckstyle`, `runKtlint`, `checkDependenciesOrder`
and `formatKtlint`. The ktlint task runs with `-F`, i.e. it rewrites sources on
build. AHAM verification therefore always invokes:

```
gradlew.bat :app:assembleDebug -x runCheckstyle -x runKtlint -x formatKtlint -x checkDependenciesOrder --console=plain
```

`rootProject.name` must stay `NewPipe`: Compose Multiplatform derives the
generated resource package (`newpipe.shared.generated.resources`) from it, and
renaming it breaks `:shared:compileAndroidMain`. This was hit and reverted during
the work.

## 3. Module map

| Module | Type | Role |
| --- | --- | --- |
| `app` | Android application | The shipped UI, player, downloads (435 source files, ~66.7k LOC) |
| `shared` | Kotlin Multiplatform + Compose Multiplatform | 115 Kotlin files, cross-platform work, consumed as `implementation(projects.shared)` |
| `desktopApp` | JVM | Desktop entry point for `shared` |
| `iosApp` | Xcode | iOS entry point for `shared` |
| `buildSrc` | Gradle build logic | SDK/version constants |

The Android product surface that AHAM redesigns is the **`app` module**, a
classic View-based application (XML layouts + ViewBinding), not Compose.

## 4. UI framework

- AppCompat `Theme.AppCompat.DayNight.NoActionBar`, 113 XML layouts, ViewBinding.
- Lists: Groupie `2.10.1` + RecyclerView; holders in `info_list/holder/`.
- Material `1.11.0` (NavigationView, BottomNavigationView, TabLayout, bottom sheets).
- Images: Coil `3.6.3`, `placeholder_*` drawables.
- State: `BaseStateFragment` / `BaseListFragment` / `MainFragment` + `ViewContract`,
  RxJava3, LiveData/ViewModel, Evernote StateSaver, Livefront Bridge.

## 5. Navigation model (as found)

- `MainActivity` (941 lines) owns a `DrawerLayout` + `ActionBarDrawerToggle`.
- Drawer menu is built at runtime in `addDrawerMenuForCurrentService()` into four
  groups: services, tabs (`ITEM_ID_SUBSCRIPTIONS = -1`, `FEED = -2`,
  `BOOKMARKS = -3`, `DOWNLOADS = -4`, `HISTORY = -5`), kiosks (0..n) and about
  (`SETTINGS = 0`, `DONATION = 1`, `ABOUT = 2`).
- Selection dispatches through `drawerItemSelected()` -> `tabSelected()` ->
  `NavigationHelper.open*Fragment(getSupportFragmentManager())`.
- Start destination: `NavigationHelper.gotoMainFragment(...)` (kiosk screen).
- **There was no bottom navigation in 0.29.3**; the four-tab model is an AHAM
  structural addition (see implementation log).

## 6. Theming pipeline (as found, and what AHAM changed)

- `res/values/styles.xml`: `LightTheme`, `DarkTheme`, `BlackTheme` (+ `OpeningTheme`
  splash), each inheriting `Base.V21.*` from `Theme.AppCompat.DayNight.NoActionBar`.
  The chain `Base.V21 -> Base.V27 -> Base.V29 -> Base.V35` is resolved by API level.
- Custom attrs declared in `res/values/attrs.xml`: `actionColor`,
  `separator_color`, `contrast_background_color`, `card_item_background_color`,
  `border_color`, `progress_horizontal_drawable`, `selector` family, `toolbar_shadow`.
- Per-service theming: `res/values/colors_services.xml` + `styles_services.xml`
  (`LightTheme.YouTube`, `DarkTheme.SoundCloud`, ...). `ThemeHelper.setTheme(activity,
  serviceId)` applies them at runtime, so brand colour used to leak per service.
- AHAM keeps every attribute and style **name** (code depends on them) and changes
  only the **values**, so all services now share one restrained palette.

## 7. Media engine and playback

- ExoPlayer `2.19.1` (core, dash, hls, smoothstreaming, ui, mediasession, datasource, database).
- `player/Player.java` (playback + gestures + PiP), `player/PlayerService.java`
  (foreground `mediaPlayback` service), `player/gesture/` (brightness/volume),
  `player/seekbarpreview/`, `player/notification/`, `player/playqueue/`,
  `player/resolver/`, `player/mediasource/`.
- Layouts: `player.xml` (746 lines), `activity_player_queue_control.xml`,
  plus `layout-land/` and `layout-large-land/` variants.

AHAM restricts itself to colours/typography in `player.xml`; playback code is untouched.

## 8. Extraction

- `com.github.TeamNewPipe:NewPipeExtractor` from JitPack, wrapped by
  `DownloaderImpl.java` (OkHttp 5.5.1 + Brotli, cookie handling).
- `RouterActivity` handles external `VIEW` intents, `PanicResponderActivity` the
  panic gesture.
- Verified working in the AHAM build on an Android 36 emulator (real kiosk content
  loaded from YouTube).

## 9. Database and downloads

- Room `3.0.3`, schemas exported to `app/schemas`, `NewPipeDatabase.kt`, `local/` DAOs.
- Downloads: GigaGet fork under `app/src/main/java/us/shandian/giga/**` (excluded from
  Checkstyle) + `download/` missions + WorkManager workers (`NewVersionWorker`,
  `NotificationWorker`).
- SAF storage via `androidx.documentfile` (`StoredDirectoryHelper`).

Untouched by AHAM: DB schema/version, DAO signatures, GigaGet internals, workers.

## 10. Screens (re-skinned, not re-invented)

| Area | Fragment / Activity | Key layouts |
| --- | --- | --- |
| Home / kiosk | `KioskFragment` via `MainFragment` | `fragment_kiosk.xml`, `fragment_main.xml`, `list_stream_item.xml` |
| Search | `SearchFragment` | `fragment_search.xml`, `toolbar_search_layout.xml`, `item_search_suggestion.xml` |
| Subscriptions | `SubscriptionFragment` | `fragment_subscription.xml`, `subscription_header.xml` |
| Feed | `FeedFragment` | `fragment_feed.xml`, `feed_item_carousel.xml` |
| Library | `BookmarkFragment`, `StatisticsPlaylistFragment`, `DownloadFragment` | `fragment_bookmarks.xml`, `statistic_playlist_control.xml` |
| Detail | `VideoDetailFragment`, `ChannelFragment`, `PlaylistFragment` | `fragment_video_detail.xml`, `fragment_channel.xml`, `fragment_playlist.xml` |
| Player | `Player`, `PlayerService`, `PlayQueueActivity` | `player.xml`, `activity_player_queue_control.xml` |
| Settings | `SettingsActivity` + preference fragments | `settings_layout.xml` |

## 11. Components kept untouched

1. `us/shandian/giga/**` and `download/` mission logic.
2. `player/mediasource`, `player/resolver`, `player/datasource`, `player/mediaitem`, `player/playback`.
3. `DownloaderImpl`, the extractor dependency and service ids.
4. Room entities/DAOs/migrations and `app/schemas`.
5. Manifest services, receivers, permissions, foreground-service types.
6. GPL-3.0 headers, `LICENSE`, `aboutlibraries` attribution, `fastlane` legal notices.

## 12. Branding touchpoints

| Touchpoint | Path |
| --- | --- |
| App label | `resValue app_name` in `app/build.gradle.kts` |
| Launcher icon | `res/mipmap-*/ic_launcher.png`, `ic_launcher_round.png`, `ic_launcher_foreground.png`, `res/mipmap-anydpi-v26/ic_launcher*.xml` |
| Splash | `res/drawable/splash_background.xml`, `res/drawable-night/splash_background.xml`, `drawable-nodpi/splash_mark_*.png` |
| Wordmark | `res/layout/toolbar_layout.xml` (`aham_wordmark`) |
| TV banner | `res/mipmap-xhdpi/newpipe_tv_banner.png` |

## 13. Verification baseline on this machine

- Temurin JDK 21.0.12, Android SDK platforms 34/35/36/36.1/37.0, build-tools to 37.0.0,
  Gradle 9.8.2 wrapper, warm dependency cache.
- Unmodified upstream `:app:assembleDebug` -> `BUILD SUCCESSFUL in 4m 13s`,
  `app-debug.apk` 40,474,557 bytes. This proved the toolchain before any edit.
