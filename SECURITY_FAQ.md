# Вирус ли FreshGram? / Is FreshGram a Virus?

> [English README](README.md) · [Русский README](README.ru.md) · [Архитектура](ARCHITECTURE.md)

Короткий ответ: **нет, FreshGram — не вирус**. Весь исходный код открыт в этом репозитории и собирается напрямую из официальной кодовой базы Telegram Android.

---

## Почему антивирусы или Google Play Protect могут выдавать предупреждение?

Иногда при установке APK вне Google Play (через GitHub Releases или Telegram) система Android или сканеры вроде VirusTotal показывают предупреждение типа `Unknown app`, `Riskware` или эвристический детект. На это есть 4 технические причины:

1. **Неофициальная подпись APK (`com.freshgram.messenger`)**
   - Официальный Telegram подписан ключом Telegram Messenger LLP и опубликован в Google Play.
   - У любого форка (FreshGram, exteraGram, Nekogram и т.д.) собственный пакет и собственный ключ подписи. Play Protect автоматически помечает малораспространённые APK с новым ключом как «неизвестное приложение».
2. **Встроенный Python-рантайм (Chaquopy)**
   - В FreshGram встроен интерпретатор Python (`libpython` + `chaquopy`) для работы пользовательских плагинов.
   - Эвристические антивирусы часто настороженно реагируют на мессенджеры, внутри которых есть динамический загрузчик скриптов (`.py`), хотя без вашего действия никакие плагины не устанавливаются и не запускаются.
3. **Нативные библиотеки C++ (`libtmessages.so`, `webrtc`, `ffmpeg`)**
   - Это стандартные нативные модули Telegram (шифрование MTProto, голосовые звонки WebRTC, декодирование медиа), скомпилированные NDK.
4. **Разрешения уровня мессенджера**
   - Доступ к камере, микрофону, контактам, геопозиции, уведомлениям, установке обновлений (`REQUEST_INSTALL_PACKAGES`) нужен для базовых функций Telegram (звонки, голосовые, отправка фото, встроенный апдейтер APK с GitHub).

---

## Что FreshGram НЕ делает

- Не отправляет ваши переписки, сессии (`auth_key`) или контакты на сторонние серверы — вся работа с аккаунтом идёт напрямую через официальные дата-центры Telegram по протоколу **MTProto**.
- Не содержит скрытого майнера, стиллера или рекламы.
- Онлайн-поиск текстов песен (`OnlineLyrics.java`) отправляет **только название трека и исполнителя** по публичному API (LRCLIB и др.) и только тогда, когда вы открываете вкладку текста песни.

---

## Как проверить APK самостоятельно

1. **Сравните источник**: скачивайте сборки только из [GitHub Releases](https://github.com/suspect2xx/FreshGram/releases) или официального канала [@freshram](https://t.me/freshram) / [@filesfresh](https://t.me/filesfresh).
2. **Проверьте исходники**: все изменения FreshGram лежат открыто в `TMessagesProj/src/main/java/org/telegram/messenger/FreshGramConfig.java`, `org/telegram/ui/FreshGram*`, `app/exteraless/player/*` и `com/pulsixgram/messenger/plugins/*`.
3. **Соберите из исходников**:
   ```bash
   ./gradlew :TMessagesProj_App:assembleAfatRelease
   ```

---

## Short English Summary

**FreshGram is open-source and not malware.** Any Play Protect or heuristic AV warnings come from:
1. Custom package ID (`com.freshgram.messenger`) and non-Google-Play signing key.
2. Embedded Chaquopy Python runtime for user-installed plugins.
3. Standard Telegram C++ NDK libraries (`MTProto`, `WebRTC`, `FFmpeg`) and normal messenger permissions (`REQUEST_INSTALL_PACKAGES` for the built-in GitHub updater).

All chat traffic goes strictly to Telegram's official servers via MTProto. You can audit every line of code in this repo or compile the APK yourself.
