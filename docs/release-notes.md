# XtraPlus 1.4.11

### Ad Blocker & PiP Fixes
- **Fixed Trailing Ad Leaks on Classic Swap**:
  - Strengthened classic Swap HLS ad-segment classification to detect `/stitched/` segment URLs, open ad `#EXT-X-DATERANGE` markers, and additional ad-agency `#EXTINF` titles alongside Amazon/Adform/DCM.
  - Fixed epoch-based segment alignment when draining buffered ad segments before returning to the main player after an ad break, preventing the last few seconds of an ad from leaking right before live playback resumes.
  - Replaced the fixed 3-minute Swap cutoff timer with an adaptive safety timeout that stays active while an ad break is still running (up to a 7-minute safety cap).
- **Fixed Preroll Ads in Picture-in-Picture with Swap + Proxy During Ads**:
  - Fixed `TvPreviewSource` bypassing Swap and custom proxies whenever any proxy option was enabled (including *Custom proxy → During ads only*), ensuring PiP windows and live previews properly use configured proxies and ad-free Swap fallbacks.
- **Fixed ~30s Latency Drift in Picture-in-Picture**:
  - Applied the live playback target offset configuration (`LiveConfiguration`) and user-aware lightweight buffer bounds to live PiP streams so PiP stays close to the live edge instead of drifting ~30s behind (while leaving Adblock VOD mode untouched).

### Install
- **Direct APK**: Download the 1.4.11 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
