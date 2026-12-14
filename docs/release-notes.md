# XtraPlus5-TV 1.4.16-tv-ds8

- **Fixed: OK on "Muted · Skip"** now skips (also with remotes whose OK sends Enter).
- **Fixed: VOD Up / Down shortcuts**: the remote keys are now caught before anything else can take them, as in Xtra5s.
- **Percentage seek** (as in Xtra5s): after Up holds the seek bar, Left / Right move the marker 5% of the video per press; hold to keep moving. Plain Left / Right from the video keep their 10 s steps.

# XtraPlus5-TV 1.4.16-tv-ds7

- **VOD remote shortcuts** (as in Xtra5s), with the controls hidden in a VOD or download: **Up** holds the seek bar where the video is (Left / Right move, OK seeks, Back cancels); **Down** opens the categories. Your own Up / Down actions in the remote settings still win; clips and live streams are unchanged.

# XtraPlus5-TV 1.4.16-tv-ds6

- **Favourites first** (Following > Channels, as in Xtra5s): a switch in the sort panel, on by default. Your starred channels go at the top, both groups in the chosen sort.
- **Gold ring and star** (as in Xtra5s): a favourite's picture gets a gold ring and a gold star on the Channels tab, channel search and the live stream cards.

# XtraPlus5-TV 1.4.16-tv-ds5

- **Back goes back**: Back from a channel returns to the Following tab you came from (e.g. Channels), not Live.
- **No refresh on the way back**: coming back to a list (Back from a channel, the player shrunk to the mini player or closed, a multi-stream closed, the app reopened) only reloads it when it's more than 5 minutes old. Opening a section from the side menu still loads it fresh.

# XtraPlus5-TV 1.4.16-tv-ds4

- **Seeking like Xtra5s** (VODs and live rewind): Left / Right only move the marker; OK seeks there, Back cancels, and 6 seconds without a press cancels.
- **Less on screen while seeking**: from the video, only the timeline, its times, the thumbnail and the seek pill show; they go 2 seconds after OK / Back. Any other key brings the full controls.
- **A thumbnail on every press** (finished VODs): the storyboard picture at once, then the exact frame a moment later.

# XtraPlus5-TV 1.4.16-tv-ds3

- **VOD countdown** (from Xtra5s): the end of the timeline shows "−time left in this category / length" (the time left in the video in the last category or without categories). It follows the spot you move to while scrubbing; the times keep a fixed width so the seek bar doesn't shift.

# XtraPlus5-TV 1.4.16-tv-ds2

- **Skip muted parts** (VODs): while a part that's still muted plays (red on the seek bar), a "Muted · Skip" button shows at the bottom right; a short OK skips to where the sound comes back. Settings > XtraTV > Player > Skip button for muted parts.
- **Channels tab**: no more LIVE badges (they went stale); every channel shows when it was last live. "Live first" sort removed (the Live tab shows who's live).
- **Multi-stream setup**: every stream starts at 100%.

# XtraPlus5-TV 1.4.16-tv-ds1

XtraPlus 1.4.16 with Xtra5s / DankChat5-DS features (see XTRAPLUS5TV_CHANGES.txt).

- **Highlight groups and special message colours** (Settings > Chat > Highlight colours): named groups of highlighted users with their own colours, and colours for mentions, first-time chatters, rewards, subs, cheers (from a number of bits) and bots.
- **Replies**: a small reply arrow, and the replier's own @name left out of the grey line.
- **Volume**: hold OK in the player or on a multi-stream's stream, then Left / Right; on a touchpad, hold the click on a video and slide.
- **Multi-stream setup**: the quality and volume of each stream before it starts; saved groups remember them.
- Installs next to XtraPlus as XtraPlus5-TV.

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
