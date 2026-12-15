# Трасування "модель -> код -> тест" (ЛР11, Tempo Metrics)

| Модель / артефакт | Елемент моделі | Код (`lab11/prototype/src/`) | Тест (`lab11/prototype/tests/`) |
|---|---|---|---|
| Lab01 Use Case (`models/lab01_usecase.puml`) | UC1 Увійти через Email | `store.js`: `loginWithEmail()` | `uc.test.mjs`: "UC1..." |
| Lab01 / Lab02 | UC2 Керувати командами / `Team` | `store.js`: `createTeam/updateTeam/deleteTeam()` | `uc.test.mjs`: "UC2..." |
| Lab01 / Lab02 | UC3-UC5 Імпорт гравців CSV/XLSX / `Player` | `importers.js`: `parseCsvRows/parseXlsxRows/validatePlayerImportRows`; `store.js`: `commitImportedPlayers()` | `uc.test.mjs`: "UC3 + UC4...", "UC3 + UC5..." |
| Lab02 Class (`models/lab02_classes.puml`) | `TrainingSession` (schedule/start/prepareSensor/onSensorReady/startMeasurement/stopMeasurement/recordResult/reject/confirm/pause/resume/cancel/cancelWithoutResults/archive) | `domain.js`: `TrainingSessionStateMachine` (T1-T16), `store.js` uses statuses/attempt rules | `lab10.test.mjs`: ТК-01..ТК-14 |
| Lab02 Class | `Result` (`fullTime`, `gates`, `isBest`, `syncStatus`) | `store.js`: `simulateBluetoothMeasurement/confirmPendingMeasurement/_recalculateIsBest()` | `uc.test.mjs`: UC6-UC8, invariants |
| Lab02 Class | `BluetoothSensor` (`connect/readMeasurement/retryMeasurement`) | `store.js`: `BLE_CONFIG`, `simulateBluetoothMeasurement()` | `uc.test.mjs`: UC7-UC8 |
| Lab02 Class | `SyncManager` / `LocalStore` / `Syncable` | `syncManager.js`: `SyncManager.enqueue/flush/onConnectionRestored`; `MemoryStorageAdapter`; `store.js` persistence | `uc.test.mjs`: UC11, subscribe |
| Lab05 State (`models/lab05_training_session_state.puml`) | Стани Чернетка/Запланована/Підготовка/Вимірювання/Перевірка/Синхронізація/ОчікуєСинхронізації/Призупинена/Завершена/Скасована, H* | `domain.js`: `SessionStatus`, `TRANSITIONS`, `canTransition()`; `store.js`: attempts/paused/cancelled logic | `lab10.test.mjs`: ТК-01..ТК-14 |
| Lab10 BPMN/Test cases (`models/lab10_test_cases.csv`) | ТК-01..ТК-14 (успішний шлях, таймаут, пауза H*, guard attempts<3, межі, негативні) | `domain.js` transition guard `attempts < 3`, `store.js` import/validation/result rules | `lab10.test.mjs`: ТК-01..ТК-14 |
| Lab07/Lab08 invariants (`models/lab07_spec_*.txt/.vdmsl`, `lab08_*.als`) | fullTime > 0, gates >=0, один is_best на гравця, завершену сесію не вимірюють | `store.js`: validation + `_recalculateIsBest()` + status guard | `uc.test.mjs`: "Інваріанти..." |
| Lab09 ADR/C4 (`models/ADR-001_ztu_rest_api.md`, `lab09_*.puml`) | REST API ЗТУ, offline-first, Expo OTA | `syncManager.js` API base `api.tempo.ztu.edu.ua`; `store.js` OTA methods | `uc.test.mjs`: UC11, UC12 |
