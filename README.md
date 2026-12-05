# Для тебя — Love Button Android

Небольшое романтическое Android-приложение: нажимаешь на сердечко — получаешь случайный комплимент. Все тексты находятся внутри приложения, поэтому интернет не нужен.

## Что уже есть

- Kotlin + Jetpack Compose + Material 3.
- Большая центральная кнопка-сердце с мягкой пульсацией и анимацией нажатия.
- Плавная смена комплиментов.
- 50 комплиментов на русском языке.
- Предыдущий комплимент не повторяется сразу.
- Лёгкая тактильная отдача при нажатии.
- Нет рекламы, аналитики, регистрации и разрешений на доступ к данным телефона.

## Технологии и версии

- Android Gradle Plugin: `9.5.0`
- Kotlin Android / Compose compiler plugin: `2.4.10`
- Jetpack Compose BOM: `2026.11.01`
- Gradle: `9.6.0`
- JDK: `17` или новее
- `minSdk`: 26
- `compileSdk` / `targetSdk`: 36

Версии зафиксированы, динамические зависимости не используются.

## Как открыть

1. Установи актуальную Android Studio и Android SDK Platform 36.
2. Открой папку `love-button-android` в Android Studio.
3. Укажи JDK 17 или новее для Gradle и дождись синхронизации.
4. Подключи Android-телефон с включённой отладкой по USB либо запусти эмулятор.
5. Нажми **Run**.

## Сборка APK

На macOS/Linux:

```bash
sh gradlew assembleDebug
```

На Windows:

```bat
gradlew.bat assembleDebug
```

Скрипты при первом запуске скачивают Gradle 9.6.0 в локальный кэш. APK будет в `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions

При каждом push в `main` GitHub Actions запускает unit-тесты и сборку debug APK. Готовый APK прикрепляется к успешному запуску как артефакт `love-button-debug-apk`.

Этот репозиторий самостоятельный и не связан с BerryQin.
