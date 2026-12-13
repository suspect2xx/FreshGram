<p align="center">
  <img src="TMessagesProj/src/main/res/drawable-xxxhdpi/freshgram_logo.webp" width="140" alt="FreshGram Logo" />
</p>

<h1 align="center">FreshGram</h1>

<p align="center">
  Неофициальный open-source клиент Telegram для Android (на базе 13.4.6) с упором на безопасность, кастомизацию, встроенный AdBlock, обновлённый плеер и поддержку Python-плагинов.
</p>

---

## Основные возможности

- **Безопасность**
  - Дополнительный пароль входа поверх аккаунта и защита от несанкционированного доступа (`FreshGramSecurityActivity`).
  - Блокировка скриншотов и скрытие превью в меню недавних приложений (`FLAG_SECURE`).
- **Плагины (Python 3.11 / Chaquopy)**
  - Полная поддержка движка плагинов (совместимого с плагинами PulsixGram и базовым API exteraGram), менеджер репозиториев, статический анализатор и встроенный `pip`.
- **Внешний вид и нижняя панель**
  - Настройка углов аватарок, скругления секций, разделителей, шрифтов, иконок и Material 3 элементов (переключатели, слайдеры, FAB, индикаторы загрузки).
  - Кастомизация нижней панели навигации: прозрачность, эффект обмерзания и настраиваемый падающий снег (скорость и плотность).
- **Плеер и профиль**
  - Карточка текущего или сохранённого трека в профиле с палитрой цветов обложки и быстрым управлением (`NowPlayingCard`).
  - Обновлённый аудиоплеер (`AudioPlayerAlert`) со скруглённой обложкой и переработанными элементами управления.
- **Приватность, антиреклама и скорость**
  - Встроенный AdBlock (`libetgadblock`), скрытие рекламных постов в каналах и баннеров Premium.
  - Режим невидимого чтения (`ghostRead`) и скрытие статуса «печатает...» (`ghostTypingHidden`).
  - Ускорение загрузки/отправки медиа, скрытие номера телефона, отображение ID/DC в профиле, секунды во времени и отключение округления чисел.

---

## Сборка из исходников

### Требования
- **JDK 17** (или встроенный JBR из Android Studio)
- **Android SDK** (compileSdk 36, NDK `29.0.14206865`, CMake `3.22.1`)
- **Python 3.11** (необходим для Chaquopy и сборки `plugins-pysdk`)

### Настройка ключей
Секретные ключи (`APP_ID`, `APP_HASH`, пароли keystore) вынесены из репозитория.

1. Скопируйте [`local.properties.example`](local.properties.example) в `local.properties`:
   ```properties
   sdk.dir=C:\\Android\\Sdk
   APP_ID=ваш_app_id
   APP_HASH=ваш_app_hash
   ```
   Получить `APP_ID` и `APP_HASH` можно на [my.telegram.org](https://my.telegram.org/apps).
2. При необходимости сборки `release` добавьте свой keystore и укажите параметры подписи в `gradle.properties` (локально, не коммитя пароли).

### Команда сборки (Debug, `arm64-v8a`)
```bash
./gradlew :TMessagesProj_App:assembleAfatDebug -Pandroid.injected.build.abi=arm64-v8a
```
Готовый APK появится в `TMessagesProj_App/build/intermediates/apk/afat/debug/app.apk`.

---

## Лицензия

Исходный код распространяется на условиях лицензии **GNU General Public License v2.0** (и **GPLv3** для модулей движка плагинов), как и оригинальный клиент Telegram для Android.
