# FreshGram

> **Языки:** [English](README.md) · **Русский** · [Українська](README.uk.md)
>
> **Документация:** [Вирус ли FreshGram? (Разбор безопасности)](SECURITY_FAQ.md) · [Архитектура и схема работы](ARCHITECTURE.md)

**FreshGram** — открытый Android-клиент Telegram (на базе Telegram 13.5.0) с упором на кастомизацию интерфейса (Material 3 / Liquid Glass), поддержкой Python-плагинов (совместимость с системой плагинов exteraGram), усиленной защитой и прокачанным музыкальным плеером.

---

## Основные возможности

- **Экраны входа в стиле Material 3 Monet** (`FreshGramLoginTheme`):
  - Динамическая палитра Material You на экранах приветствия, ввода номера, кода и пароля.
- **Настраиваемая нижняя панель** (`FreshGramBottomBarActivity`, `MainTabsActivity`):
  - Полупрозрачное стекло или сплошной фон, эффект обмерзания и падающий снег с настройкой скорости и интенсивности.
  - Свободный порядок кнопок (`bottomBarTabOrder`), скрытие подписей (`bottomBarHideLabels`), режим «Показывать все вкладки» или выбор каждой вкладки отдельно (`Чаты`, `Контакты`, `Настройки`, `Звонки`, `Профиль`) и быстрая смена аккаунта с кнопки Профиля (`bottomBarQuickAccountSwitch`).
- **Панели чата и жидкое стекло** (`FreshGramAppearanceActivity`, `ChatActivity`):
  - Переключатель жидкого стекла (`chatBarsLiquidGlass`), прозрачности панелей (`chatBarsTransparent`), ползунок непрозрачности от 10% до 100% (`chatBarsOpacity` — работает и на Android 11 / SDK 30) и настройка размера кнопок/панелей от 80% до 120% (`chatBarsScale`).
- **Новый музыкальный плеер и мини-плеер** (`app.exteraless.player.*`, `FragmentContextView`):
  - Непрозрачный темизированный мини-плеер в чатах.
  - Полноэкранный MD3-плеер (`PlayerSheet`) с палитрой из обложки, волнистым ползунком (`WavySeekBar`), очередью воспроизведения с перетаскиванием треков (`PlayerQueueSheet`) и синхронизированными/обычными текстами песен (из файла и онлайн через LRCLIB и др.).
- **Безопасность 2.0** (`FreshGramSecurityActivity`):
  - Дополнительный цифровой код-пароль, ложный код-пароль (Duress-режим скрывает выбранные чаты из списка, поиска и архива и блокирует вход в настройки FreshGram), кнопка быстрого замка в списке чатов.
- **Python-плагины и автообновление**:
  - Движок Python-плагинов на базе Chaquopy, совместимый с плагинами exteraGram.
  - Встроенный загрузчик обновлений с GitHub Releases через системный `DownloadManager`.

## Ссылки

- **Релизы на GitHub:** [suspect2xx/FreshGram/releases](https://github.com/suspect2xx/FreshGram/releases)
- **Канал проекта:** [@freshram](https://t.me/freshram)
- **Чат проекта:** [@FreshRamChat](https://t.me/FreshRamChat)
- **Зеркало файлов:** [@filesfresh](https://t.me/filesfresh)
