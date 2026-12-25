# FreshGram

> **Languages:** **English** · [Русский](README.ru.md) · [Українська](README.uk.md)
>
> **Docs:** [Is FreshGram a Virus? (Security FAQ)](SECURITY_FAQ.md) · [Architecture & How It Works](ARCHITECTURE.md)

**FreshGram** is an open-source Android Telegram client (based on Telegram 13.5.0) focused on Material 3 / Liquid Glass customization, built-in Python plugin support (exteraGram/Chaquopy compatible), enhanced passcode security, and an upgraded music player.

---

## Key Features

- **Material 3 Monet Onboarding & Login** (`FreshGramLoginTheme`):
  - Dynamic Material You / Monet palette on intro and login screens with clean left-aligned headers.
- **Customizable Bottom Navigation Bar** (`FreshGramBottomBarActivity`, `MainTabsActivity`):
  - Glass transparency or solid background, frost rim, and animated falling snow (`bottomBarSnowSpeed`, `bottomBarSnowDensity`).
  - Custom button order (`bottomBarTabOrder`), hideable text labels (`bottomBarHideLabels`), show-all or per-tab visibility toggles (`Chats`, `Contacts`, `Settings`, `Calls`, `Profile`), and quick account switching directly from the Profile tab (`bottomBarQuickAccountSwitch`).
- **Chat Bars & Liquid Glass** (`FreshGramAppearanceActivity`, `ChatActivity`):
  - Toggleable liquid glass effect (`chatBarsLiquidGlass`), transparent vs. solid panels (`chatBarsTransparent`), adjustable panel opacity (`chatBarsOpacity`, 10%–100%, works on Android 11/SDK 30+ as well), and configurable button/panel scale (`chatBarsScale`, 80%–120%).
- **Upgraded Music Player & Mini-Player** (`app.exteraless.player.*`, `FragmentContextView`):
  - Opaque themed mini-player in chats.
  - Material 3 full player (`PlayerSheet`) with cover-extracted Monet/dynamic colors, wavy seekbar (`WavySeekBar`), reorderable playback queue (`PlayerQueueSheet`), and synced/plain lyrics (embedded tags + online lookup via LRCLIB, lrcmux, Better Lyrics, Paxsenix, Binimum, LyricsPlus).
- **Security 2.0 & Passcode** (`FreshGramSecurityActivity`):
  - Extra numeric lock, Duress / Fake Passcode mode (hides selected chats in dialog list, search, and archive, and locks FreshGram settings), and one-tap quick lock button.
- **Python Plugins & In-App Updater**:
  - Chaquopy-powered Python plugin engine (`com.pulsixgram.messenger.plugins`) compatible with exteraGram plugins.
  - Built-in GitHub Releases updater (`FreshGramUpdateChecker`) downloading APK updates via Android `DownloadManager`.

## Links

- **GitHub Releases:** [suspect2xx/FreshGram/releases](https://github.com/suspect2xx/FreshGram/releases)
- **Telegram Channel:** [@freshram](https://t.me/freshram)
- **Telegram Chat:** [@FreshRamChat](https://t.me/FreshRamChat)
- **Files Mirror:** [@filesfresh](https://t.me/filesfresh)
