# XtraPlus 1.4.9.7

### Improvements & Fixes
- **Full Mobile & Web-Login Account Support**:
  - Fixed account authentication across all screens when signed in via web/mobile login (with zero change for Android TV code login):
    - **Following → Videos**: the Videos tab now properly appears and loads followed VODs on mobile.
    - **Following → Channels**: live followed channels now properly display the red ring, **`LIVE`** badge, game, and viewer count on mobile.
    - **Following → Categories**: now loads your Twitch account's followed categories on mobile.
    - **Follow / Unfollow**, **channel notifications**, **native Twitch recent chat messages**, **Polls & Predictions** detection, channel suggestions, and live notifications now work seamlessly with web/mobile login (including automatic `Client-Integrity` recovery when needed).
  - **Mobile Device-Code Login (`twitch.tv/activate`)**:
    - Replaced the broken secondary login page with the official Twitch device-code flow, with step-by-step instructions, automatic code copy when opening `twitch.tv/activate`, and automatic completion when returning to the app.
    - Added a direct **Code on twitch.tv/activate** option in the mobile Accounts sheet so already-logged-in users can add the code token without logging out.
- **Two-Way Twitch VOD History Sync on Mobile (Mobile ↔ TV ↔ Twitch)**:
  - VODs watched on mobile now sync their playback progress to your Twitch account so you can seamlessly resume them on Android TV (and VODs started on TV or web automatically resume at the right position on mobile with updated progress bars).
  - Controlled by the **Sync VOD history with Twitch** toggle in settings (enabled by default).
- **Following → Channels — New *Live first* Default Sort (TV & Mobile)**:
  - Added a dedicated **Live first** default sort option (*Descending*: live channels at the top; *Ascending*: offline channels first, live channels at the bottom).
  - *Last broadcast*, *Alphabetically*, and *Time followed* now strictly respect their chosen order while still displaying the red ring and **`LIVE`** badge on live channels.
- **Mobile UI Polish**:
  - **XtraPlus Brand Header Everywhere**: The XtraPlus logo and contextual subtitle (channel name, category name, team, or Saved) now appear consistently across sub-screens next to the back button.
  - **Channel Page Direct Actions**: Added direct **Follow (`♡/♥`)** and **Notifications (`🔔`)** circular buttons right beside **Watch live**, keeping the top bar clean with *Search*, *Share*, and *Download* in the overflow menu.
  - **VOD Cards Polish**: Fixed blurred placeholder thumbnails overflowing past the 16:9 frame on ongoing VODs and prevented badge overlap in 2-column mobile grids.
  - **Landscape → Portrait Rotation Fix**: Fixed 16:9 thumbnail constraints (`centerCrop`) and cleared recycled card layouts on orientation changes so stream and VOD cards never stretch or misalign when rotating back to portrait.
  - **Modern Search → Channels Cards**: Updated mobile channel search results to the same centered avatar card design as *Following → Channels* (circular avatar, red live ring & `LIVE` badge, single-line username, and follower count).

### Install
Download the 1.4.9.7 APK below and install it over the previous version — your settings and account are kept.
