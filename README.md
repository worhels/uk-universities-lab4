# UK Universities — Lab 4, variant 14

Java Android app with a remote university directory, a local Room cache, and a dark data-dashboard UI.

## Requirements

- Android Studio and JDK 17
- Android SDK Platform 37.0
- Android SDK Build Tools 36.0.0

The project includes Gradle Wrapper 9.3.1 and Android Gradle Plugin 9.1.1. On Windows, set the Android SDK path in `local.properties` (the file is intentionally ignored by Git), then run:

```powershell
& .\gradlew.bat assembleDebug
& .\gradlew.bat testDebugUnitTest
& .\gradlew.bat connectedDebugAndroidTest
```

## Architecture

- `model/remote`: Retrofit API and Jackson DTO.
- `model/local`: Room entity, DAO, and database.
- `repository`: background refresh, content comparison, transactional Room diff, and cache fallback.
- `mapper`: DTO/entity conversion and stable IDs.
- `viewmodel`: lifecycle-aware list/search and details state.
- `ui`: directory and detail activities plus RecyclerView adapter, premium data-directory styling and offline/empty/error states.

The app uses the HTTP endpoint required by the lab. Cleartext is permitted only for `universities.hipolabs.com`. HTTPS was checked from the host and did not accept a connection; HTTP returned UK universities. Repository compares stable IDs and fields, writes only additions/changes, removes records missing from the response, and skips Room writes for identical responses.

## Verification status

Build, unit tests, and connected instrumentation pass on the API 37 AVD. Unit tests cover Jackson, sync diffs, duplicates, cache retention after HTTP errors, and search. Connected tests cover Room search by name/domain. Remote loading, Room cache/offline fallback after force-stop/relaunch, search by name/domain, empty results, details, and rotation were manually checked. Real screenshots and Logcat are in `evidence/lab4/`.
