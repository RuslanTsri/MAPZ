# Глосарій моделі Tempo Metrics (остаточна узгоджена версія)

**Предметна область:** **Tempo Metrics** — спортивні тестування з BLE-сенсором часу (`STM32BLE`), офлайн-синхронізація (`SyncManager`) та аналітика спортсменів для Innovation HUB ЖТДУ та ФК «Полісся».  
**Архітектурне рішення (ADR-001):** хмарний Supabase замінено на власний REST API (`Node.js / TypeScript`) та реляційну БД на сервері Житомирської політехніки.

## Ключові класи та переліки (`coursework/models/lab02_classes.puml`)
- `User` (абстрактний), `Coach`, `Athlete`
- `Team`, `Player`, `TrainingSession`, `Result` (`fullTime`, `gates`, `isBest` / `is_best`, `syncStatus`)
- `BluetoothSensor` (`STM32BLE`), `SyncManager`, `LocalStore`, інтерфейс `Syncable`
- `SessionStatus`: `DRAFT`, `SCHEDULED`, `PREPARING`, `MEASURING`, `CHECKING`, `SYNCING`, `PENDING_SYNC`, `PAUSED`, `COMPLETED`, `CANCELLED`
- `SyncStatus`: `LOCAL_ONLY`, `QUEUED`, `SYNCED`
- `SensorStatus`: `DISCONNECTED`, `CONNECTING`, `READY`, `TIMEOUT`

## Остаточні моделі курсової роботи (`coursework/models/`)
- **UML (Лаб. 1–6):** `lab01_usecase.puml`, `lab02_classes.puml`, `lab03_objects.puml`, `lab03_components.puml`, `lab03_deployment.puml`, `lab04_activity.puml`, `lab05_training_session_state.puml`, `lab06_sequence_a.puml`, `lab06_sequence_b.puml`
- **Формальні (Лаб. 7–8):** `lab07_spec_z.txt`, `lab07_spec.vdmsl`, `lab08_static.als`, `lab08_dynamic.als`
- **Архітектура (Лаб. 9):** `lab09_context.puml`, `lab09_containers.puml`, `lab09_modules.puml`, `ADR-001_ztu_rest_api.md`
- **BPMN і тестування (Лаб. 10):** `lab10_tempo_process.bpmn`, `lab10_states_numbered.puml`, `lab10_test_cases.csv`
- **Прототип і CI/CD (Лаб. 11):** `lab11/prototype/`, `lab11/prototype/AGENTS.md`, `lab11/prototype/Dockerfile`, `lab11/prototype/docker-compose.yml`, `.gitlab-ci.yml`
