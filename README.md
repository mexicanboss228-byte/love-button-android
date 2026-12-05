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

## Установка на Android

Открой страницу последних релизов:

https://github.com/mexicanboss228-byte/love-button-android/releases/latest

Нажми на файл **LoveButton.apk**, скачай его и открой из уведомления о загрузке или папки «Загрузки». Android может попросить разрешить установку приложений из этого источника — подтверди разрешение и нажми «Установить».

## Технологии и версии

- Android Gradle Plugin: `9.5.0`
- Kotlin Compose compiler plugin: `2.4.10`
- Jetpack Compose BOM: `2026.11.01`
- Gradle: `9.6.0`
- JDK: `17` или новее
- `minSdk`: 26
- `compileSdk`: 37.2
- `targetSdk`: 36

## Разработка

Открой папку проекта в Android Studio с Android SDK Platform 37.2, Build Tools 37.0.0 и JDK 17 или новее.

Для локальной сборки debug APK:

```bash
gradle testDebugUnitTest assembleDebug
```

Готовый APK будет в `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions

При каждом push в `main` GitHub Actions запускает unit-тесты и сборку. Если сборка успешна, workflow публикует отдельный файл `LoveButton.apk` в GitHub Releases. Его можно скачать и установить напрямую, без ZIP-архива.

Этот репозиторий самостоятельный и не связан с BerryQin.
