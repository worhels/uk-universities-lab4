# Лабораторна робота №4 — варіант 14

## Источник требований

В `lab4.pdf`, таблица вариантов на странице 17, для варианта 14 указаны список университетов Великобритании, Hipo University Domains List, `GET http://universities.hipolabs.com/search` и Jackson. Разделы 4.3–4.5 требуют загрузку JSON, локальное сохранение и обновление, показ сохранённых данных при сетевой ошибке, MVVM, Android `ViewModel`, `LiveData`, Retrofit/OkHttp и Room. Конкретные два экрана, подробный состав полей, визуальный стиль и перечень доказательств заданы пользователем.

## Аудит окружения

- Android Studio установлена: build `AI-262.9437.185.2621.16467767` (`build.txt`: `AI-262.9437.185.2621.16467767`).
- Системная Java: Eclipse Temurin 17.0.20+8. Android Studio JBR: OpenJDK 25.0.3.
- Android SDK Platform: `android-37.0`, API level 37, extension level 22.
- Build Tools: `36.0.0` до сборки. Первая проверочная попытка AGP 8.13.2 автоматически загрузила 35.0.0; проект затем переключён на совместимую с API 37 связку AGP 9.1.1 / Gradle 9.3.1 и явно использует имеющиеся Build Tools 36.0.0.
- `adb` 1.0.41, platform-tools 37.0.1. Сервер запускается, но `adb devices -l` не показывает устройств.
- Глобальный Gradle отсутствовал; добавлен Gradle Wrapper 9.3.1 в проект.
- AVD `Medium_Phone_API_37.0` и образ Google Play x86_64 API 37 существуют. Запущенный процесс не зарегистрировался в ADB. Поэтому установка/запуск приложения на AVD и визуальная проверка не завершены.
- Платформа API 37 поддерживается актуальной стабильной связкой AGP 9.1.1 / Gradle 9.3.1 / JDK 17. Новую платформу SDK устанавливать не потребовалось. Системный `ANDROID_HOME` не настроен; проект использует локальный игнорируемый `local.properties`.
- В целом SDK для сборки доступен. Не хватает рабочего подключённого устройства в ADB для instrumentation и ручных сценариев.

## Реализация

- Java, XML, `ConstraintLayout`, `RecyclerView`, Material Components; тёмная графитовая палитра, оранжевый акцент, тонкие контуры, компактные карточки и адаптивный список.
- `model/remote`: Retrofit API, Jackson DTO; endpoint фильтруется `country=United Kingdom`.
- `model/local`: Room entity, DAO и база. Синхронизация удаляет старый снимок и записывает новый в одной транзакции.
- `mapper`: перенос DTO в Room entity, JSON списков и устойчивый SHA-256 идентификатор для upsert без дублей.
- `repository`: синхронный HTTP-вызов выполняется на однопоточном executor, результат отдаётся через `LiveData`; при ошибке список остаётся в Room, состояние сообщает cache/error.
- `viewmodel`: отдельные list/details ViewModel; поиск наблюдается через LiveData и Room-запрос, сохраняется при смене конфигурации.
- `ui`: `ListActivity`, `DetailsActivity`, RecyclerView adapter. Экран деталей читает данные из Room и открывает только HTTP(S) адрес.
- Сначала проверен HTTPS endpoint: соединение не установлено. HTTP endpoint ответил 200 и вернул 193 записи, все с `country = United Kingdom`. Для соответствия API методички включён cleartext только для точного домена `universities.hipolabs.com`; глобальный cleartext запрещён.

## Проверки

- `assembleDebug`: прошёл; APK создан.
- `testDebugUnitTest --rerun-tasks`: прошёл, 2 теста, 0 ошибок/падений.
- `connectedDebugAndroidTest`: instrumentation APK собран, выполнение остановлено Gradle с `DeviceException: No connected devices!`.
- Ручные network/cache/search/details/rotation/offline сценарии не выполнены, поскольку устройство недоступно в ADB. В частности, успешный запрос с PowerShell проверяет доступность API на компьютере, а не сетевой вызов из Android.
- Реальные скриншоты экранов и Android Logcat не получены. PNG не создавались, чтобы не выдавать макеты или заглушки за снимки приложения. `error_state.png` также не создавался: состояние ошибки в Android не наблюдалось.

## Состав evidence

- `assembleDebug.log`, `build_results.txt` — реальный вывод Gradle и HTTP preflight.
- `testDebugUnitTest.log`, `test_results.txt` — вывод и итог unit-тестов.
- `connectedDebugAndroidTest.log` — отказ из-за отсутствия подключённого устройства.
- `logcat_network.txt`, `logcat_database.txt` — статус невозможности получить Logcat при пустом списке устройств ADB.
- `source_files.txt` — перечень файлов проекта.

Ожидаемые PNG `list_screen.png`, `list_screen_loaded.png`, `list_screen_cache.png`, `list_screen_search.png`, `details_screen.png`, `details_screen_landscape.png` не приложены: Android UI на эмуляторе не запускался.

## Ограничения

До исправления/запуска AVD остаются неподтверждёнными instrumentation, фактическая работа приложения на устройстве, кэширование реального ответа в Room и полный набор пользовательских сценариев. Для их выполнения запустите `Medium_Phone_API_37.0` в Android Studio так, чтобы он появился в `adb devices`, затем повторите `connectedDebugAndroidTest` и съёмку экранов.
