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
- `repository`: background refresh, atomic cache replacement, and cache fallback.
- `mapper`: DTO/entity conversion and stable IDs.
- `viewmodel`: lifecycle-aware list/search and details state.
- `ui`: directory and detail activities plus RecyclerView adapter.

The app uses the HTTP endpoint required by the lab. Cleartext is permitted only for `universities.hipolabs.com`. HTTPS was checked from the host and did not accept a connection; HTTP returned 193 UK records.

## Verification status

Build and local unit tests pass. The API responds from the host machine. Instrumentation and real-device screenshots still require an AVD or device that is visible to `adb devices`; current evidence and test limitations are in `evidence/lab4/`.
