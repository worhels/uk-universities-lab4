# Лабораторна робота №4 — варіант 14

## Источник требований

В `lab4.pdf`, таблица вариантов на странице 17, для варианта 14 указаны список университетов Великобритании, Hipo University Domains List, `GET http://universities.hipolabs.com/search` и Jackson. Разделы 4.3–4.5 требуют загрузку JSON, локальное сохранение и обновление, показ сохранённых данных при сетевой ошибке, MVVM, Android `ViewModel`, `LiveData`, Retrofit/OkHttp и Room. Конкретные два экрана, подробный состав полей, визуальный стиль и перечень доказательств заданы пользователем.

## Аудит окружения

- Android Studio установлена: build `AI-262.9437.185.2621.16467767` (`build.txt`: `AI-262.9437.185.2621.16467767`).
- Системная Java: Eclipse Temurin 17.0.20+8. Android Studio JBR: OpenJDK 25.0.3.
- Android SDK Platform: `android-37.0`, API level 37, extension level 22.
- Build Tools: `36.0.0` до сборки. Первая проверочная попытка AGP 8.13.2 автоматически загрузила 35.0.0; проект затем переключён на совместимую с API 37 связку AGP 9.1.1 / Gradle 9.3.1 и явно использует имеющиеся Build Tools 36.0.0.
- `adb` 1.0.41, platform-tools 37.0.1. AVD загружен; устройство `emulator-5554` доступно в ADB.
- Глобальный Gradle отсутствовал; добавлен Gradle Wrapper 9.3.1 в проект.
- AVD `Medium_Phone_API_37.0` и образ Google Play x86_64 API 37 существуют. После первичной задержки AVD завершил загрузку; на нём установлено и запущено приложение.
- Платформа API 37 поддерживается актуальной стабильной связкой AGP 9.1.1 / Gradle 9.3.1 / JDK 17. Новую платформу SDK устанавливать не потребовалось. Системный `ANDROID_HOME` не настроен; проект использует локальный игнорируемый `local.properties`.
- SDK и эмулятор достаточны для сборки, instrumentation и ручной проверки.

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
- `connectedDebugAndroidTest`: прошёл на `Medium_Phone_API_37.0`, 1 instrumentation test.
- На AVD проверены первый сетевой запуск, 193 записи в Room, фильтр `Oxford` (2 результата), переход к деталям, landscape-поворот и airplane-mode. В offline-состоянии список сохранил 193 записи из Room и показал сетевую ошибку.
- Выполнен второй сетевой запуск после отключения airplane mode; UI вернулся в состояние `REMOTE`.
- Сняты реальные PNG экранов из AVD и настоящие Android Logcat для сетевого источника и Room.

## Состав evidence

- `assembleDebug.log`, `build_results.txt` — реальный вывод Gradle и HTTP preflight.
- `testDebugUnitTest.log`, `test_results.txt` — вывод и итог unit-тестов.
- `connectedDebugAndroidTest.log` — успешный запуск instrumentation на API 37.
- `logcat_network.txt`, `logcat_database.txt` — Logcat успешных сетевых обновлений и offline fallback из Room.
- `source_files.txt` — перечень файлов проекта.
- `list_screen.png`, `list_screen_loaded.png`, `list_screen_cache.png`, `list_screen_search.png`, `details_screen.png`, `details_screen_landscape.png`, `error_state.png` — снимки реального UI с AVD.

## Ограничения

Проверки выполнены на эмуляторе API 37, но не на физическом устройстве. HTTPS endpoint с компьютера не принял соединение; приложение использует HTTP из методички и разрешает cleartext только для нужного домена.
