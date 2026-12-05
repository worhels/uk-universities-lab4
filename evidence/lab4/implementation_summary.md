# Лабораторна робота №4 — варіант 14: финальный аудит

## Методичка: пункт 4.3 и вариант

PDF `lab4.pdf`, п. 4.3 (стр. 15):

| Требование | Результат | Подтверждение |
|---|---|---|
| Получать JSON с удалённого сервиса через OkHttp/Retrofit | Выполнено: Retrofit вызывает `GET /search?country=United Kingdom`, ответ декодирует Jackson | `UniversityApi`, реальный Logcat HTTP 200, Jackson unit test |
| Кешировать ответ в локальной БД и показывать его без сети | Выполнено: данные Room наблюдаются на экранах; после airplane mode, `force-stop` и нового запуска список и детали остались доступны из Room | `logcat_network.txt`, `logcat_database.txt`, `list_screen_cache.png`, `details_screen.png` |
| Сравнивать удалённые данные с локальными и обновлять БД при изменениях | Исправлено и проверено: Repository индексирует обе выборки по стабильному SHA-256 ID, сравнивает поля, upsert-ит только новые/изменённые, удаляет отсутствующие. Идентичный ответ не вызывает SQL-записей. Изменения применяются DAO-транзакцией | `UniversityRepositoryTest`, Logcat «Remote data unchanged; skipped Room writes» |
| Два экрана: список и детали по нажатию | Выполнено: отдельные `ListActivity` и `DetailsActivity`; детали повторно читают запись по ID из Room | AVD screenshots и `ListScreenTest` |

Строка варианта 14 в таблице вариантов на стр. 17: список университетов Великобритании, Hipo University Domains List, `GET http://universities.hipolabs.com/search`, Jackson.

## Аудит окружения (ранее выполненная фактическая проверка)

- Android Studio: build `AI-262.9437.185.2621.16467767`.
- Системная Java: Eclipse Temurin 17.0.20+8; JBR Android Studio: OpenJDK 25.0.3. Сборка выполнялась с JDK 17.
- SDK Platform: Android 37.0 / API 37, extension 22; Build Tools 36.0.0.
- ADB 1.0.41 / platform-tools 37.0.1; `emulator-5554` доступен.
- AVD `Medium_Phone_API_37.0`, Google Play x86_64 API 37, использован для UI и instrumentation.
- Глобальный Gradle отсутствует; репозиторий содержит Gradle Wrapper 9.3.1. AGP 9.1.1.
- Локального оснащения достаточно, дополнительных установок для этой проверки не потребовалось. `local.properties` с путём SDK локальный и не отслеживается Git.

## Архитектура и стек

- `model/remote`: Retrofit API и Jackson DTO.
- `model/local`: Room entity, DAO, база; чтение снапшота и атомарное применение только изменившихся строк.
- `mapper`: DTO → Entity, списки кодируются Jackson, SHA-256 ID основан на стране/alpha code/названии и не меняется от правок домена/сайта.
- `repository`: фоновый сетевой запрос на single-thread executor; diff remote vs Room; единичное пакетное применение; при сетевой/HTTP ошибке старые строки не очищаются и публикуются как cache.
- `viewmodel`: list/details ViewModel и LiveData; поиск по имени и домену делегируется SQL-запросу Room; экран деталей наблюдает Room по ID.
- `ui`: XML activities, RecyclerView adapter, ConstraintLayout. После финального UI/UX обновления добавлены radial dark gradient с тонким amber glow, более плотная типографическая шкала и секционные labels, метрики страны/источника/числа записей/последней синхронизации/сортировки, status pills `SYNCING`, `REMOTE`, `CACHE`, `OFFLINE`, карточки с initial/domain/source badge, отдельные блоки идентификаторов и происхождения данных. Detail screen показывает sync timestamp; offline, empty-search и error состояния оформлены в общей теме.
- Зависимости приложения: AppCompat 1.7.1, Material 1.13.0, ConstraintLayout 2.2.1, RecyclerView 1.4.0, Lifecycle LiveData/ViewModel 2.9.4, Room 2.7.2, Retrofit 2.11.0, Jackson Databind 2.18.3. Тесты: JUnit 4.13.2, AndroidX Core Testing 2.2.0, MockWebServer 4.12.0, AndroidX Test/Espresso.
- Разрешён cleartext только для `universities.hipolabs.com`; глобальный cleartext запрещён. HTTPS preflight с хоста не установил соединение, а HTTP endpoint методички ответил 200.

## Результаты проверок

- `assembleDebug`: BUILD SUCCESSFUL.
- `testDebugUnitTest --rerun-tasks`: 6 тестов успешно. Проверяются Jackson snake-case JSON, mapper, добавление, изменение, отсутствие изменений и пропуск Room writes, дедупликация ответа, сохранность кеша при HTTP 503, локальный поиск.
- `connectedDebugAndroidTest --rerun-tasks`: 3 теста успешно на Medium_Phone_API_37.0 (API 37), включая SQL-поиск Room по названию и домену.
- Ручной offline smoke test: после успешного сетевого наполнения кеша включён airplane mode; приложение принудительно закрыто через `am force-stop` и запущено заново. Logcat фиксирует `UnknownHostException` и `Using Room cache with 192 universities`; список отображает 192 записи из Room. Нажатие на запись открыло экран деталей с бейджем `Loaded from cache`. Ни список, ни детали не зависят от доступности API.
- Реальная синхронизация: в Logcat есть `Remote data unchanged; skipped Room writes (192 universities)` при идентичном следующем ответе; повторные строки не создают дубликаты. Контролируемые добавление/изменение/удаление проверены отдельно с MockWebServer и не выдаются за ответы реального API.
- Поиск по имени и домену, переход в детали, поворот и offline после force-stop/relaunch проверены на том же AVD; обновлённые скриншоты сделаны настоящим `adb screencap`.
- Gradle сообщает, что часть используемых возможностей устареет к Gradle 10; текущая связка и сборка успешны.

## Evidence

`evidence/lab4/` содержит обновлённые AVD PNG: remote/cache list, domain search, empty state, remote/cache details, landscape и offline/error; сетевой и Room Logcat, итоговые Gradle/test логи и перечень исходников. Скриншоты сделаны настоящим `adb screencap`, MockWebServer-данные остаются только тестовыми фикстурами.

## Ограничения

Проверка проведена на эмуляторе API 37, не на физическом устройстве. Отключение питания/сети реального устройства отдельно не моделировалось.
