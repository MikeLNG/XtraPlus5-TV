# XtraPlus 1.4.14

### Android TV Navigation Fix
- **Side Menu Focus on Startup**:
  - Fixed an issue where opening the app with **Hide side menu on launch** disabled could leave the TV side menu open without an active D-pad focus item, making **Up / Down** scrolling unresponsive until pressing **Right** and **Left**.
  - Restores focus cleanly to the active menu entry as soon as the main window gains focus on cold launch (with no effect when **Hide side menu on launch** is enabled, in fullscreen player, multi-stream, or dialogs).
  - Added defensive vertical D-pad recovery in the side menu so **Up / Down** always recover from the active entry instead of swallowing key presses if focus was not yet initialized.

### Performance Improvements (Android TV)
- **Much Faster Video Previews (Home, Categories, Following, Stream Switcher)**:
  - Lowered the preview player startup buffer from ExoPlayer's default `2 500 ms` to **`250 ms`**, enabled chunkless HLS preparation, and reused warm OkHttp connections for near-instant first frames.
  - Reuses the already-probed ad-free 360p media playlist directly (cutting duplicate manifest round-trips without weakening ad blocking), caches verified ad-free preview URLs in RAM for 5 minutes with in-flight deduplication, and silently prefetches adjacent card URLs (text-only, single video decoder).
- **2–3× Faster VOD & DVR Seeking**:
  - Reduced the TV scrub commit wait after releasing Left/Right from `700 ms` to **`350 ms`** (still automatic without pressing OK).
  - Uses keyframe-aligned seeking (`±4 s` tolerance, matching Twitch's 2 s keyframes) on VOD and DVR streams so playback resumes immediately without decoding and discarding intermediate frames, plus chunkless HLS preparation.
  - Stops background HLS downloads on the seek thumbnail preview player as soon as the seek is committed (and caps its buffer to `1.5–4 s`) so 100% of network bandwidth and hardware decoder capacity goes to the main player.
  - Sub-only VOD bypass, hidden VODs, muted-audio recovery, live DVR, chat sync, and Swap+ remain untouched.

### Install
- **Direct APK**: Download the 1.4.14 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
