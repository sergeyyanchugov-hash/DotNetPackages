# DotNet Packages

Клиент NuGet на Compose Multiplatform для Android, Desktop и Web. Лабораторная № 4 подключает каталог к [NuGet Search API](https://learn.microsoft.com/en-us/nuget/api/search-query-service-resource).

- Главный экран загружает каталог по 20 пакетов. При прокрутке до конца списка следующая страница загружается автоматически.
- Поиск по идентификатору и метаданным выполняет NuGet. Приложение ждёт 300 мс после ввода и отменяет предыдущий запрос при изменении строки.
- Каталог и карточка загружают иконки пакетов с NuGet. При отсутствии иконки показывается локальный значок или заглушка.
- Карточка показывает описание и восемь последних стабильных версий. Кнопка «Показать все» раскрывает полный список стабильных версий из ответа NuGet.
- При сетевой ошибке запрос можно повторить. Если произошла ошибка подгрузки, уже загруженные пакеты остаются на экране.

## Сетевой слой

Общий модуль `:shared` использует Ktor с отдельным движком для каждой платформы. Android использует OkHttp, Desktop — Java HTTP Client, Web (Wasm и JS) — Fetch через Ktor JS. Адрес сервиса задан в [nuget-search-url.txt](shared/src/commonMain/composeResources/files/nuget-search-url.txt). Для публичного поиска ключ API не нужен.

`kotlinx.serialization` игнорирует неизвестные поля ответа. Сетевые DTO преобразуются в модели экрана. ViewModel публикуют снимки состояния через `StateFlow` и передают отмену корутин дальше. Разбор JSON, преобразование DTO и объединение страниц используют `Dispatchers.Default`. На Android и Desktop это фоновый пул. В стандартной Web-сборке корутины работают в одном потоке браузера. Каждый запрос каталога ограничен одной страницей. Загруженные данные хранятся в памяти.

## Запуск

Для Android нужен Android SDK Platform 37. Desktop запускается с JDK 21. Для Wasm нужен браузер с поддержкой WasmGC.

| Платформа | Команда |
| --- | --- |
| Android, сборка APK | `./gradlew :app:assembleDebug` |
| Android, установка APK на устройство | `./gradlew :app:installDebug` |
| Desktop | `./gradlew :shared:desktopRun` |
| Web, Wasm | `./gradlew :shared:wasmJsBrowserDevelopmentRun` |
| Web, JS | `./gradlew :shared:jsBrowserDevelopmentRun` |

## Проверки

```bash
python3 tools/check-strings.py
./gradlew :app:assembleDebug :app:testDebugUnitTest :shared:desktopJar :shared:wasmJsBrowserDevelopmentWebpack
./gradlew -PcomposeReports :shared:compileKotlinDesktop
```

Отчёты Compose находятся в `shared/build/compose-reports/`. В файле `*-composables.txt` у `PackageListScreen` и `PackageDetailScreen` должны быть пометки `restartable skippable`.

Для ручной проверки откройте `Newtonsoft.Json`, раскройте список версий и сверните его обратно. Вернитесь в каталог и прокрутите до конца списка, чтобы проверить автоподгрузку. Чтобы проверить обработку ошибок, повторите поиск без сети, затем восстановите соединение и нажмите «Повторить».
