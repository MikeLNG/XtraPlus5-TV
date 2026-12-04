# XtraPlus 1.4.14

### Android TV Navigation Fix
- **Side Menu Focus on Startup**:
  - Fixed an issue where opening the app with **Hide side menu on launch** disabled could leave the TV side menu open without an active D-pad focus item, making **Up / Down** scrolling unresponsive until pressing **Right** and **Left**.
  - Restores focus cleanly to the active menu entry as soon as the main window gains focus on cold launch (with no effect when **Hide side menu on launch** is enabled, in fullscreen player, multi-stream, or dialogs).
  - Added defensive vertical D-pad recovery in the side menu so **Up / Down** always recover from the active entry instead of swallowing key presses if focus was not yet initialized.

### Install
- **Direct APK**: Download the 1.4.14 APK below and install it over the previous version — your settings and account are kept.
- **Android TV / Fire TV (Downloader app)**: Enter code **`8750269`** (or `aftv.news/8750269`) to always download the latest release automatically.
