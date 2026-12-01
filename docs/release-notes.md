# XtraPlus 1.4.9.9

### Android TV Performance & Stability
- **Lower RAM Usage During Live Playback & Multi-Stream**:
  - Trimmed in-memory wallpaper caches, released wallpaper picker preview thumbnails as soon as the customization panel closes, and added system `onTrimMemory` / `onLowMemory` handling to free unused wallpaper and emote image caches under memory pressure.
- **Smoother Android TV Navigation & Faster Home Startup**:
  - Prioritized above-the-fold TV Home rows (Hero, Followed Live, Continue Watching) ahead of lower off-screen rows so the top of the home screen appears faster on startup and refresh.
  - Debounced dynamic ambiance image decoding during rapid D-pad scrolling, cached the stream language badge preference at the home screen level, bounded remaining TV icon/avatar/cover image decode sizes, and reused a shared HTTP client for recent stream thumbnail checks.
- **Stronger Anti-Screensaver Guard During Live Streams**:
  - Added a 30-second grace window before releasing `FLAG_KEEP_SCREEN_ON` in the TV player so brief network stalls or reconnects never trigger Android TV dimming or the screensaver mid-stream.

### Install
- **Direct APK**: Download the 1.4.9.9 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
