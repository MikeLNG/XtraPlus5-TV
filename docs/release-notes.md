# XtraPlus 1.4.9.6

### Improvements & Fixes
- **Clickable Live Latency Pill — *Sync to live* (TV & Mobile, opt-in)**:
  - New optional live latency pill (`• 2.4 s ⏭`) under **Settings → Player → Player buttons → Sync to live** (disabled by default, with description).
  - Always clickable to jump back as close to the live edge as possible, with color-coded status dot (green live, amber lagging, purple in VOD Adblock mode).
  - Automatically replaced by the red **`● LIVE`** button when rewound in DVR or paused (zero duplicate buttons).
  - Works safely in **VOD Adblock** mode (seeks to the VOD live edge without ever exiting VOD mode), and refuses to interrupt active **Swap / Swap+** ad breaks with a clear toast (*"Sync to live unavailable during an ad"*).
  - **TV Remote Shortcut (*Sync to live*)** also uses the same ad-safe sync and confirmation toast (*"Synced to live"*).
- **Fix `RW` / Media-Key Long-Press Rewind on TV Live Streams**:
  - Guarded `MediaSession` rewind / skip-previous / fast-forward / skip-next actions on TV live streams and on media keys bound to custom TV remote shortcuts, so long-pressing `RW` (or `FF` / `Prev` / `Next`) to trigger a custom shortcut no longer rewinds the live stream ~30 s into the past.
  - VOD, DVR, and mobile notification seeking remain unchanged.

### Install
Download the 1.4.9.6 APK below and install it over the previous version — your settings and account are kept.
