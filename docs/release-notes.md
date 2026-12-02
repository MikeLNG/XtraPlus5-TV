# XtraPlus 1.4.10

### Crash Fix
- **Fixed HTTP / HTTPS / SOCKS5 Proxy Crash on Stream Start**:
  - Deferred proxy hostname DNS resolution from the main thread to OkHttp's IO thread (`InetSocketAddress.createUnresolved` + lazy SOCKS5 authenticator IP lookup), fixing the immediate crash to the Android TV home screen when opening a live stream with a domain-based proxy enabled.

### Android TV Fluidity & Memory
- **Eliminated 128 MB Java Heap Freezes on Android TV Boxes**:
  - Enabled `android:largeHeap="true"` so memory-intensive Android TV screens (Home thumbnails, live previews, chat emotes, and rapid channel switching) no longer hit the default 128 MB heap cap and trigger ~1s blocking garbage-collection freezes.
- **Smoother Rapid Channel Zapping on Slower eMMC Storage**:
  - Batched and debounced background `SharedPreferences` disk flushes for live session history, recent channels, and watch statistics during rapid channel zapping (with immediate flush on app stop, backup export, and stats reads), removing main-thread `fsync` stalls while keeping zapping responsive.

### Account & Interactive Features UX (TV & Mobile)
- **Clear Guidance When TV Code Login (`twitch.tv/activate`) Is Needed**:
  - Added a subtle info banner at the top of the **Channel Points & Drops** and **Polls & Predictions** panels (both TV and Mobile) when signed in via Web Login alone, explaining that signing in with a TV code as well enables automatic Points/Drops claiming and interactive actions.
  - Replaced generic integrity failure errors with a clear "TV code login required (`twitch.tv/activate`)" toast when manually submitting a prediction, voting in a poll, claiming points/rewards/drops, or creating a clip without a TV code login (with zero intrusive toasts during background playback).

### Documentation
- Updated `README.md` to clarify `Swap+` (1080p60) vs `Swap / VAFT` & `VOD` (1440p / 4K HEVC / AV1), as well as the complementary roles of **Code Login (`twitch.tv/activate`)** and **Web Login**.

### Install
- **Direct APK**: Download the 1.4.10 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
