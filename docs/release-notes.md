# XtraPlus 1.4.12

### New Features & Improvements
- **Progressive Loading Across All Home Stream Rows**:
  - Updated the home setting (*Load more streams in all rows*, reusing the existing preference key for full backup compatibility) so **Popular**, **Language**, and **Pinned Category** rows progressively load more streams as you scroll horizontally — just like *Followed live* — without leaving the home screen.
  - Deduplicates channels, clears cursors on refresh, and enforces a safe per-row memory cap (300 streams) to keep RAM usage flat.
  - Optimized thumbnail & avatar loading during fast prolonged scrolling (instant cache hits + 90 ms network debounce to avoid HTTP/2 stream floods, higher per-host OkHttp concurrency, and shorter placeholder checks with bounded caches).
- **Direct Chat Message Replies with the TV Remote**:
  - Extended the TV chat scrolling mode with a message selection highlight: press **Up / Down** to step across replyable chat messages (skipping system notices and reply headers), **Page / Channel Up & Down** to jump faster, **OK** to open the TV chat composer pre-filled with a dismissible *"Replying to @User"* banner, and **Back** to exit cleanly.
- **Polish Language Support (`pl`)**:
  - Added full Polish translation (`values-pl`, thanks to `@servisco2-oss` from PR #114) and enabled **Polski** in the TV and mobile language selectors, with all 15 supported languages updated to 100% parity.

### Ad Blocker Fix (Swap+)
- **Fixed Mid-Ad Rewinds & Redundant Shadow Switches on Swap+**:
  - Prevented background shadow warming/realignment from overwriting an already active, fresh shadow mid-ad-break (eliminating pointless `shadow -> shadow` splices during prerolls/midrolls).
  - Guarded non-tail URI alignment with `PROGRAM-DATE-TIME` monotonicity so a shadow switch can never re-inject older segments backwards in time.
  - Normalized identical origin `#EXT-X-MAP` init segment paths across different CDN edge hosts to reduce unnecessary discontinuities on compatible `fMP4` streams.

### Install
- **Direct APK**: Download the 1.4.12 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
