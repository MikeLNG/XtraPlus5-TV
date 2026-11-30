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
- **Mobile & TV Card UI Polish**:
  - **Mobile Cards & Background**: Compact `12dp` eye icon on viewer badges (`👁 13.3K`) across 1-column, multi-column, compact, and Category/Game cards; aligned & proportionally scaled language flag badge (`🇫🇷 FR`) across all column counts; compact uptime (`1 h 21` / `39 min`) in 1-column view; white live dot on `● LIVE` badge; extra bottom padding so category text descenders never clip; removed the tinted accent ambient gradient behind mobile screens for a crisp solid theme / AMOLED black background.
  - **TV Home Cards**: Moved the `👁` viewer badge to the bottom-left corner (matching Mobile across all 4 corners on stream and Multi-Stream cards, with the active *Playing/PiP* pill beside `● LIVE` at top-left), and refined the French top-week header phrasing (*"Plus regardé cette semaine : …"*).
- **Fix `RW` / Media-Key Long-Press Rewind on TV Live Streams**:
  - Guarded `MediaSession` rewind / skip-previous / fast-forward / skip-next actions on TV live streams and on media keys bound to custom TV remote shortcuts, so long-pressing `RW` (or `FF` / `Prev` / `Next`) to trigger a custom shortcut no longer rewinds the live stream ~30 s into the past.
  - VOD, DVR, and mobile notification seeking remain unchanged.

### Install
Download the 1.4.9.6 APK below and install it over the previous version — your settings and account are kept.
