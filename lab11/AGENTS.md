# AGENTS.md — правила для AI-агента Tempo Metrics (Лаб. 11)

## 1. Джерело істини
Перед змінами коду звіряйся з моделями в `models/`:
- Класи/сутності: `models/lab02_classes.puml`
- Стани `TrainingSession`: `models/lab05_training_session_state.puml` (`models/lab10_states_numbered.puml`)
- Інваріанти: `models/lab07_spec_z.txt`, `models/lab07_spec.vdmsl`, `models/lab08_static.als`, `models/lab08_dynamic.als`
- Архітектура/ADR: `models/lab09_containers.puml`, `models/ADR-001_ztu_rest_api.md`
- Тест-кейси: `models/lab10_test_cases.csv`

## 2. Правила реалізації (Java 21)
- Усі сутності з моделей (`User`, `Coach`, `Athlete`, `Team`, `Player`, `TrainingSession`, `Result`, `BluetoothSensor`, `SyncManager`, `LocalStore`, `Syncable`) мають бути в пакеті `ua.ztu.mapz.tempometrics.domain`.
- `SessionStatus`: `DRAFT, SCHEDULED, PREPARING, MEASURING, CHECKING, SYNCING, PENDING_SYNC, PAUSED, COMPLETED, CANCELLED` (10 станів). `InProgress` — лише підсумкова група в моделях, а не окремий стан; у коді використовуй `PREPARING..PENDING_SYNC`.
- Переходи `T1`–`T16`, внутрішній перехід `I1` та гіперстан `H*` мають бути в автоматі `TrainingSession` без пропусків.
- Інваріанти: `fullTime > 0`, `gates.size() <= 8`, `attempts <= 3`, один `isBest` на гравця в межах набору результатів; завершену/скасовану сесію не вимірювати.

## 3. Перевірка перед push
- Усі тест-кейси `ТК-01`–`ТК-14` мають JUnit 5 тести з `@DisplayName("ТК-NN ...")`.
- Перед комітом запустити `mvn verify` (JUnit + JaCoCo).
