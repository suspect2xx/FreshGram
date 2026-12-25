# Архитектура FreshGram / Architecture

> [English README](README.md) · [Русский README](README.ru.md) · [Security FAQ](SECURITY_FAQ.md)

Документ описывает внутреннее устройство **FreshGram**: как связаны ядро Telegram, конфигурация, кастомный UI (онбординг, нижняя панель, стеклянные панели чата), MD3-плеер, система плагинов и безопасность.

---

## Общая схема взаимодействия модулей

```mermaid
flowchart TD
    Core["Telegram Core (MTProto, MediaController, MessagesController, UserConfig)"]
    Cfg["FreshGramConfig (SharedPreferences: freshgram_config)"]
    Notif["NotificationCenter (mainUserInfoChanged, audioInfoLoaded, storiesEnabledUpdate)"]

    Core --> Notif
    Cfg --> Notif

    subgraph UI["UI & Кастомизация"]
        Login["FreshGramLoginTheme + IntroActivity + LoginActivity"]
        Bottom["MainTabsActivity + GlassTabView + BottomBarEffectsView"]
        Chat["ChatActivity + BlurredBackgroundProviderImpl + FragmentContextView"]
        Prefs["FreshGramPreferencesActivity / Appearance / BottomBar / Security"]
    end

    subgraph Player["MD3 Музыкальный Плеер (app.exteraless.player)"]
        Entry["Md3Player.create()"]
        Sheet["PlayerSheet (Cover, WavySeekBar, PlayerColors)"]
        Queue["PlayerQueueSheet (Drag-to-reorder -> MediaController.movePlaylistItem)"]
        Lyrics["LyricsView + OnlineLyrics (ID3/LRC + LRCLIB/etc)"]
    end

    subgraph Plugins["Плагины и Обновления"]
        Py["PythonPluginsEngine (Chaquopy)"]
        Upd["FreshGramUpdateChecker (GitHub Releases + DownloadManager)"]
        Sec["Security 2.0 (ExtraLock + Fake Passcode / Duress)"]
    end

    Cfg --> Prefs
    Prefs -->|posts updates| Notif
    Notif --> Bottom
    Notif --> Chat
    Core --> Login
    Core --> Entry
    Entry --> Sheet
    Sheet --> Queue
    Sheet --> Lyrics
    Core --> Py
    Core --> Sec
    Core --> Upd
```

---

## Подробное описание подсистем

### 1. Хранение настроек (`FreshGramConfig`)
- Файл: [FreshGramConfig.java](TMessagesProj/src/main/java/org/telegram/messenger/FreshGramConfig.java)
- Хранит все флаги клиента в `SharedPreferences` через типобезопасные обёртки `Prefs.BoolPref`, `Prefs.IntPref`, `Prefs.StringPref`:
  - **Нижняя панель**: `bottomBarTransparent`, `bottomBarFrost`, `bottomBarSnow`, `bottomBarSnowSpeed`, `bottomBarSnowDensity`, `bottomBarHideLabels`, `bottomBarQuickAccountSwitch`, `bottomBarTabOrder`, `bottomBarShowAllTabs`, `bottomBarShowChats/Contacts/Settings/Calls/Profile`.
  - **Панели и кнопки чата**: `chatBarsLiquidGlass`, `chatBarsTransparent`, `chatBarsOpacity` (10–100%), `chatBarsScale` (80–120%).
  - **Плеер**: `md3Player`, `opaqueMiniPlayer`.
  - **Безопасность**: `extraLockEnabled`, `extraLockHash`, `fakePasscodeEnabled`, `fakePasscodeHash`, `fakePasscodeActive` (volatile-флаг активного Duress-режима).

### 2. Нижняя панель навигации (`MainTabsActivity` + `GlassTabView`)
- Файл: [MainTabsActivity.java](TMessagesProj/src/main/java/org/telegram/ui/MainTabsActivity.java), [GlassTabView.java](TMessagesProj/src/main/java/org/telegram/ui/Components/glass/GlassTabView.java)
- **Как работает порядок кнопок**: `viewPager` сохраняет фиксированное соответствие страниц фрагментам (`Chats`, `Contacts/News`, `Settings/Calls`, `Profile`), а `applyBottomBarCustomization()` переупорядочивает визуальные дочерние `GlassTabView` внутри `tabsView` согласно `bottomBarTabOrder`, восстанавливая `setViewVisible(tab, true, false)` и применяя `checkUi_optionalTabsVisible(false)`.
- **Скрытие подписей**: `GlassTabView.setHideLabel(true)` скрывает `TextView` и центрирует иконку/аватар по вертикали (`Gravity.CENTER`).
- **Смена аккаунта**: долгое нажатие на вкладку `Профиль` открывает меню аккаунтов; при включённом `bottomBarQuickAccountSwitch` повторный тап по активной вкладке `Профиль` сразу переключает на следующий активный аккаунт через `LaunchActivity.instance.switchToAccount(...)`.

### 3. Жидкое стекло и прозрачность панелей чата (`ChatActivity` + `BlurredBackgroundProviderImpl`)
- Файлы: [ChatActivity.java](TMessagesProj/src/main/java/org/telegram/ui/ChatActivity.java), [BlurredBackgroundProviderImpl.java](TMessagesProj/src/main/java/org/telegram/ui/Components/blur3/drawable/color/impl/BlurredBackgroundProviderImpl.java)
- **Android 12+ (API 31+)**: используется аппаратный `GlassSourceRenderNode` (`RenderNode` + `RenderEffect`) с живым захватом и преломлением контента под шапкой и панелью ввода.
- **Android 11 и ниже (API < 31)**: так как `RenderEffect` отсутствует на уровне ОС, при включённом `chatBarsTransparent` используется `GlassSourceColor(Color.TRANSPARENT)` вместо непрозрачного `navbarContentSourceWallpaper`, а альфа берётся из `chatBarsOpacity / 100f` — поэтому лента сообщений и фото реально просвечивают под шапкой и панелью ввода со стеклянным контуром.

### 4. Музыкальный плеер и мини-плеер (`app.exteraless.player`)
- Файлы: [Md3Player.java](TMessagesProj/src/main/java/app/exteraless/player/Md3Player.java), [PlayerSheet.java](TMessagesProj/src/main/java/app/exteraless/player/PlayerSheet.java), [PlayerQueueSheet.java](TMessagesProj/src/main/java/app/exteraless/player/PlayerQueueSheet.java), [LyricsView.java](TMessagesProj/src/main/java/app/exteraless/player/LyricsView.java), [OnlineLyrics.java](TMessagesProj/src/main/java/app/exteraless/player/OnlineLyrics.java), [FragmentContextView.java](TMessagesProj/src/main/java/org/telegram/ui/Components/FragmentContextView.java)
- **Мини-плеер**: в `FragmentContextView` для `STYLE_AUDIO_PLAYER` при `opaqueMiniPlayer = true` фон выставляется в непрозрачный тематический цвет `Theme.key_inappPlayerBackground`.
- **Полноэкранный плеер**: при открытии трека `Md3Player.create(...)` запускает `PlayerSheet`:
  - `PlayerColors` извлекает палитру из обложки или берёт цвета текущей темы.
  - `PlayerQueueSheet` отображает текущий плейлист и позволяет менять порядок треков перетаскиванием (`MediaController.movePlaylistItem`).
  - `LyricsView` + `OnlineLyrics` читают встроенные тексты (ID3/Vorbis/LRC) или подгружают синхронизированный текст онлайн, кэшируя результат на диск.
  - `PlayerStrings` гарантирует локализацию с прямым фолбэком в ресурсы приложения, исключая `LOC_ERR`.

### 5. Экраны входа (`FreshGramLoginTheme`)
- Файлы: [FreshGramLoginTheme.java](TMessagesProj/src/main/java/org/telegram/ui/Components/FreshGramLoginTheme.java), [IntroActivity.java](TMessagesProj/src/main/java/org/telegram/ui/IntroActivity.java), [LoginActivity.java](TMessagesProj/src/main/java/org/telegram/ui/LoginActivity.java)
- Подменяет базовые ключи темы авторизации на Material 3 Monet-палитру (адаптивные светлые и тёмные тона, акцентные кнопки и поля ввода) и логотип FreshGram.
