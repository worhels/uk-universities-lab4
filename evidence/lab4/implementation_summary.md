# Lab 4 UI refinement summary

The project keeps its existing Java MVVM, Repository, Retrofit/Jackson, Room and LiveData flow. The refinement changes screen presentation and adds a Room-backed total-count stream; sync comparison and offline fallback remain in the Repository.

## Interface
- Added shared edge-to-edge WindowInsets handling so status/navigation bars reserve space without covering source badges.
- Added a custom Canvas A–Z distribution chart. Bar heights are computed from the actual Room directory snapshot, not sample or estimated values.
- Split RECORDS (Room total) from RESULTS (current local query result count).
- Replaced the platform search glyph with a vector icon, added a clear control, and disabled suggestions/autofill for mixed name/domain queries.
- Added detailed empty state with its own Canvas glyph and a functional Clear Search button.
- Tightened university cards with a domain icon, divider, custom navigation vector, ripple and brief press feedback.
- Added Record Metadata showing the actual Room key, source/sync state, last successful sync and real domain/page counts.
- Added two-column `layout-land` variants for the list and details screens.
- Added short list/item/status/detail transitions and refresh rotation while syncing.

## Sync timestamp
The Repository attaches a timestamp only after a successful HTTP response has been parsed and Room changes have been applied or confirmed unchanged. The Activity persists that timestamp in the existing `lab4_sync` preferences and renders it unchanged after recreation/restart. Offline failure does not replace it.

## Verification and evidence
- `assembleDebug`: passed.
- `testDebugUnitTest`: 6 passed.
- `connectedDebugAndroidTest`: 4 passed on API 37.
- Manual online/offline, force-stop/relaunch, Room details, domain search, clear search, empty state, portrait and landscape checks passed.
- PNGs are genuine `adb screencap` captures. Network/database Logcat records include the real 192-record fetch, an identical response with skipped Room writes, and offline fallback after restart.
- No Word report was created.
