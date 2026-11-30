# XtraPlus 1.4.9.5

### Improvements & New Features
- **Redesigned Adblock Badge (TV & Mobile, Swap & Swap+)**:
  - **Swap+** now shows full ad-break progress, live countdown, and the active shadow player & resolution (e.g. `frontpage · 1080p`), matching **Swap**.
  - **Sleeker TV Badge**: Smaller, frosted mini-card with roll label, live countdown, player/resolution subtitle, and a **segmented progress bar** (one segment per ad instead of `2/3` text).
  - **Compact Mobile Badge**: Ultra-compact micro-capsule with shield, live countdown, and a **segmented progress bar** for both **Swap** and **Swap+**.
  - Keeps *"Back to live…"* progress, *"On hold"* notices, fallback notices, and badge toggle behavior unchanged.
- **Native Twitch Recent Chat Messages**: When logged in, chat now loads recent messages directly from Twitch (GraphQL) so recent chat history works on **all** channels — even small channels not tracked by third-party recent-messages servers (with automatic fallback when logged out or disabled under *Settings → Chat*).
- **Smoother TV Side Menu (Navigate without OK)**: Increased the auto-switch settle delay so scrolling up and down through the side menu stays fluid without loading intermediate pages, and paused Home video previews while the side menu is open.
- **Faster VOD Loading & Thumbnail**: VOD audio recovery now probes muted sections in parallel (~1s instead of ~7–8s on VODs with multiple muted sections), VODs now display their thumbnail instead of a black screen while loading on TV, and the TV loading spinner properly uses your chosen accent color.
- **Richer Recommended Channels & Followed VODs "See all"**: The TV Home *Recommended channels* row now displays many more streamers and its *See all* opens a matching full grid of recommended channels; *Latest VODs from followed channels* now has a *See all* card opening *Followed videos* (even if the side-menu shortcut is hidden).
- **Smoother Multi-Stream Startup**: Restored the pre-1.4.8 live buffer in Multi-Stream so multiple high-bitrate streams no longer stutter during the first seconds.
- **Mobile Points, Drops, Polls & Clip Creation Fix**: Fixed authentication fallback so Channel Points, Twitch Drops, Polls/Predictions, and Create Clip work seamlessly when logged in via standard web/mobile login (no longer returning `unauthenticated` or empty Drops).
- **Stats for Nerds — Player & Proxy Info**: Added active **Player** (e.g. `Main (embed)`, `Swap+ (frontpage)`, `Swap (autoplay)`, `VOD`) and **Proxy** (`None (direct)` or active proxy host/scope) lines to Stats for Nerds on TV and Mobile.
- **Faster Offline / Stalled Stream Detection**: When a live stream stalls on initial loading with no video for ~8 seconds, XtraPlus now immediately checks whether the streamer went offline (showing *"Stream ended"* right away) or automatically reloads the stream.
- **Reliable Now-Playing Notification on Fast Zapping**: Coalesces rapid playback notification updates so Android never drops the latest channel info during quick channel switching.

### Install
Download the 1.4.9.5 APK below and install it over the previous version — your settings and account are kept.
