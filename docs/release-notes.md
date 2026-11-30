# XtraPlus 1.4.9.6

### Improvements & Fixes
- **Clickable Live Latency Pill — *Sync to live* (TV & Mobile, opt-in)**:
  - New optional live latency pill (`• 2.4 s ⏭`) under **Settings → Player → Player buttons → Sync to live** on both **TV and Mobile** (disabled by default, with description and dedicated skip-to-edge icon).
  - **Forward-only live-edge sync** — never increases latency or jumps backwards:
    - On live streams (**Swap / Swap+ / direct**), jumps strictly forward to the tightest playable tip of the received HLS playlist / RAM buffer (~1.5 s safety margin instead of ExoPlayer's default -6 s HLS offset).
    - On **VOD Adblock**, jumps strictly forward to ~18 s before the latest recorded VOD segment (down from 32 s) without ever exiting VOD mode.
    - When already as close to live as possible, leaves playback untouched and displays *"Already as close to live as possible"* (zero unnecessary rebuffering).
  - Color-coded status dot (green live, amber lagging, purple in VOD Adblock mode), automatically replaced by the red **`● LIVE`** button when rewound in DVR or paused (zero duplicate buttons).
  - Refuses to interrupt active **Swap / Swap+** ad breaks with a clear toast (*"Sync to live unavailable during an ad"*).
  - **TV Remote Shortcut (*Sync to live*)** uses the exact same forward-only, ad-safe sync and toasts.
- **Mobile Cards — Compact Eye Viewer Badge**: Stream cards (1-column, multi-column, and compact view) and Category/Game cards on mobile now display a subtle `12dp` eye icon next to the compact viewer count (`👁 13.3K`) without increasing badge height, matching Android TV.
- **Fix `RW` / Media-Key Long-Press Rewind on TV Live Streams**:
  - Guarded `MediaSession` rewind / skip-previous / fast-forward / skip-next actions on TV live streams and on media keys bound to custom TV remote shortcuts, so long-pressing `RW` (or `FF` / `Prev` / `Next`) to trigger a custom shortcut no longer rewinds the live stream ~30 s into the past.
  - VOD, DVR, and mobile notification seeking remain unchanged.

### Install
Download the 1.4.9.6 APK below and install it over the previous version — your settings and account are kept.
