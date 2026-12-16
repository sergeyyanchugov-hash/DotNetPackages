# DotNet Packages

Клиент NuGet на Compose Multiplatform для Android, Desktop и Web. Лабораторная № 5 добавляет локальное хранилище и адаптивный интерфейс к клиенту [NuGet Search API](https://learn.microsoft.com/en-us/nuget/api/search-query-service-resource).

- Главный экран загружает каталог по 20 пакетов. При прокрутке до конца списка следующая страница загружается автоматически.
- Поиск по идентификатору и метаданным выполняет NuGet. Приложение ждёт 300 мс после ввода и отменяет предыдущий запрос при изменении строки.
- Каталог и карточка загружают иконки пакетов с NuGet. При отсутствии иконки показывается локальный значок или заглушка.
- Карточка показывает описание и восемь последних стабильных версий. Кнопка «Показать все» раскрывает полный список стабильных версий из ответа NuGet.
- При сетевой ошибке запрос можно повторить. Если произошла ошибка подгрузки, уже загруженные пакеты остаются на экране.

## Сетевой слой

Общий модуль `:shared` использует Ktor с отдельным движком для каждой платформы. Android использует OkHttp, Desktop — Java HTTP Client, Web (Wasm и JS) — Fetch через Ktor JS. Адрес сервиса задан в [nuget-search-url.txt](shared/src/commonMain/composeResources/files/nuget-search-url.txt). Для публичного поиска ключ API не нужен.

`kotlinx.serialization` игнорирует неизвестные поля ответа. Сетевые DTO преобразуются в модели экрана. ViewModel публикуют снимки состояния через `StateFlow` и передают отмену корутин дальше. Разбор JSON, преобразование DTO и объединение страниц используют `Dispatchers.Default`. На Android и Desktop это фоновый пул. В стандартной Web-сборке корутины работают в одном потоке браузера. Каждый запрос каталога ограничен одной страницей.

## Хранение данных и работа без сети

Общий код использует `expect class PlatformStorage` и пары ключ → строка с JSON. На Android это приватные `SharedPreferences`, на Desktop — файлы в `~/.dotnetpackages`, в браузере — `localStorage` текущего origin. JS и Wasm используют общую реализацию из `webMain`. При смене порта браузер откроет другое хранилище.

- Тема, язык и последний запрос восстанавливаются при запуске. Звезда в карточке сохраняет весь пакет с версиями. Фильтр «Избранное» открывает локальный список.
- В разделе «Избранное» кнопка «Экспорт JSON» сохраняет файл `nuget-favorites.json` в UTF-8. В массиве пакетов сохраняются `id`, `version`, `description`, `versions` и `iconUrl`. Экспорт работает без подключения к NuGet.
- Кэш хранит первые 100 загруженных записей каталога, до 100 результатов последнего успешного поиска и 20 недавних карточек. Избранное хранится отдельно. Повреждённая запись считается отсутствующей.
- При совпадении запроса сразу видны сохранённые данные. После успешного ответа NuGet они обновляются, при ошибке остаются доступны с кнопкой «Обновить». Для новых запросов, несохранённых карточек и удалённых иконок нужна сеть. В браузере для первого открытия нужны также файлы приложения.
- При ширине от 840 dp список и карточка отображаются рядом. В узком окне карточка открывается поверх списка. В браузере можно открыть адрес с фрагментом `#/package/Newtonsoft.Json`, обновить страницу или воспользоваться кнопками истории.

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
./gradlew :app:assembleDebug :app:testDebugUnitTest :shared:desktopJar :shared:desktopTest
./gradlew :shared:wasmJsBrowserDevelopmentWebpack :shared:jsBrowserDevelopmentWebpack \
  --max-workers=1 -Pkotlin.compiler.execution.strategy=in-process -Dorg.gradle.jvmargs=-Xmx5g
./gradlew -PcomposeReports :shared:compileKotlinDesktop
```

Отчёты Compose находятся в `shared/build/compose-reports/`. В файле `*-composables.txt` у `PackageListScreen` и `PackageDetailScreen` должны быть пометки `restartable skippable`.

Для ручной проверки найдите `Newtonsoft.Json`, прокрутите результаты до второй страницы, откройте карточку, раскройте версии и нажмите звезду. Смените тему и язык. Перезапустите приложение без доступа к NuGet, проверьте восстановление поиска, избранного и настроек. Сузьте и расширьте окно с открытой карточкой. Верните сеть и нажмите «Обновить».
