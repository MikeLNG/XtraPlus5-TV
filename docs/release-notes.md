# XtraPlus 1.4.16

### New Features
- **Emote Suggestion Bar without `:` (Mobile)**:
  - A compact horizontal bar now appears directly above the chat input box as you type any word (2+ characters), suggesting matching channel, personal, and global emotes (Twitch, 7TV, BTTV, FFZ) without needing to type `:` first.
  - Toggleable in *Settings → Chat → Emote suggestion bar*.
- **Horizontal Video Mirror Toggle (TV & Mobile)**:
  - Flip mirrored streamer webcams left-to-right with a single tap.
  - Off by default — enable **Mirror video** in *Settings → Player → Player buttons*. Uses the native `SurfaceView` with zero overhead while off, and switches cleanly to a mirrored `TextureView` only when enabled.
- **Chat Readability Options (TV & Mobile)**:
  - Added four optional readability settings under *Settings → Chat* (all unchanged by default): **Alternating row backgrounds**, **Message dividers** (can be combined with alternating rows), **Message spacing** (*Compact / Normal / Comfortable*), and **Chat text shadow** for transparent overlays.

### Performance & Bug Fixes (Android TV)
- **Baseline Profile & Faster Startup (`profileinstaller`)**:
  - Bundled an Android Baseline Profile targeting startup, Compose TV Home, Player, and Chat hot paths so sideloaded APK updates compile ahead of time much faster on Android TV boxes.
- **Fire TV / Fire OS 7 Twitch Login Page Fix**:
  - Frees cached image memory before opening the TV login WebView, disables Force Dark on older TV WebViews (API ≤ 28), and handles `onRenderProcessGone` gracefully so a WebView renderer OOM/crash on Fire TV Stick 4K Max no longer kills the app or restarts it to Home.

### Install
- **Direct APK**: Download the 1.4.16 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
