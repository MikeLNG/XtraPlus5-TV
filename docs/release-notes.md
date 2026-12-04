# XtraPlus 1.4.13

### Buffer Settings Improvements (Mobile & Android TV)
- **Buffer Presets**:
  - Added a **Buffer preset** selector directly at the top of *Buffer settings* on both **Android TV** and **Mobile** with 3 clear modes:
    - **Default (Recommended)** — balanced low-latency live defaults (`15 000 ms` min / `50 000 ms` max / `2 000 ms` playback with 600 ms fast startup / `2 000 ms` rebuffer / `2 000 ms` target live offset / Media3 automatic playback speed).
    - **Stability (Unstable network)** — larger safety margin for Wi-Fi or unstable connections (`30 000 ms` min / `60 000 ms` max / `3 000 ms` playback / `4 000 ms` rebuffer / `4 000 ms` target live offset).
    - **Custom (Advanced)** — unlocks all 7 individual buffer and live latency fields for manual tuning.
- **Safety Lock & Upgrade Compatibility**:
  - Manual buffer fields remain visible (so you can inspect the active values) but are locked in read-only mode unless **Custom** is selected.
  - Existing users who already customized buffer values automatically keep their configuration under **Custom** on upgrade without losing any setting.
- **Warning Banner & Reset Button**:
  - Added an **Advanced settings** warning banner clearly noting that only **Default** and **Stability** are recommended, while **Custom** mode is used at your own risk and is not supported.
  - Added a **Reset to default values** button at the bottom of *Buffer settings* (Mobile & TV) to restore the recommended **Default** values in one click.
- **Swap+ Midroll Buffer Cushion**:
  - When **Adblock (Swap+)** is enabled on the **Default** preset, the live target offset automatically uses **`3 000 ms`** (+1 s, keeping chat synced automatically and fast 600 ms startup unchanged) to absorb small publication delays between Twitch's primary and shadow streams on midroll entry. **Stability** (`4 000 ms`) and **Custom** values are preserved untouched.
- **Translations**:
  - Translated all new buffer settings strings across all 15 supported languages (100% parity).

### Install
- **Direct APK**: Download the 1.4.13 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
