# XtraPlus 1.4.9.6

### Improvements & Fixes
- **Sync to Live Button with Live Latency (TV & Mobile, opt-in)**:
  - New optional **Sync to live** button (`• 2.4 s ⏭`) under **Settings → Player → Player buttons → Sync to live** on both **TV and Mobile** (disabled by default).
  - Displays live stream latency with a color-coded status dot (green live, amber lagging, purple in VOD Adblock mode) and jumps as close to the live edge as possible on click — or notifies you if you are already at the live edge.
  - Automatically switches to the red **`● LIVE`** button when rewound in DVR or paused (no duplicate buttons).
  - Works safely in **VOD Adblock** mode (stays in VOD mode) and avoids interrupting active **Swap / Swap+** ad breaks with a clear toast.
  - The **TV Remote Shortcut (*Sync to live*)** uses the same sync behavior and toast feedback.
- **Mobile & TV Card UI Polish**:
  - **Mobile Cards & Background**: Added a compact eye icon on viewer badges (`👁 13.3K`) across 1-column, multi-column, compact, and Category/Game cards; aligned and scaled the language flag badge (`🇫🇷 FR`) across all column counts; shortened stream uptime (`1 h 21` / `39 min`) in 1-column view; added the white dot to the `● LIVE` badge; added extra bottom padding so category text never clips; removed the tinted accent glow behind mobile screens for a crisp solid theme / AMOLED black background.
  - **TV Home Cards**: Moved the `👁` viewer badge to the bottom-left corner (matching Mobile across all 4 corners on stream and Multi-Stream cards, with the active *Playing / PiP* badge beside `● LIVE` at top-left), and refined the French top-week header wording (*"Plus regardé cette semaine : …"*).
- **Fix `RW` / Media-Key Long-Press Rewind on TV Live Streams**:
  - Fixed an issue where long-pressing `RW` (or other media keys) to trigger a custom TV remote shortcut on a live stream also rewound playback ~30 s into the past. VOD, DVR, and mobile seeking remain unchanged.

### Install
Download the 1.4.9.6 APK below and install it over the previous version — your settings and account are kept.
