# XtraPlus 1.4.9.3

### Improvements & Fixes
- **Full Media Playlist Proxying for HTTP / HTTPS / SOCKS4 / SOCKS5 Stream Proxies**: Fixed an issue inherited from upstream Xtra where stream proxies only proxied `gql` and `usher` on the main player while fetching HLS media playlists (`*.playlist.ttvnw.net` / `video-weaver.*.hls.ttvnw.net`) directly from the real IP — causing Twitch to still inject ads and fall back to Swap. When *Proxy media playlist* is enabled, media playlists now go through the proxy right from stream start (across OkHttp, Cronet, and HttpEngine) while heavy video segments stay direct for full speed.
- **Stream Proxy Reliability & Defaults**: Fixed Auto-quality fallback in the secondary proxy player, avoided retrying the same proxy if it already served an ad on the main player, enabled all three playlist/token proxy toggles by default for newly added stream proxies, and simplified the *Proxy media playlist* label across all 14 languages.
- **Clearer Adblock Descriptions (TV & Mobile)**: Clarified that **Swap** drops to 360p with brief stream cuts during ads (1440p supported), while **Swap+** keeps the stream smooth and in **1080p** quality even during ad breaks (across all 14 languages).

### Install
Download the 1.4.9.3 APK below and install it over the previous version — your settings and account are kept.
