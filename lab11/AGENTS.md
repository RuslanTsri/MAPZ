# AGENTS.md — Правила генерування коду для Tempo Metrics (Лаб. 11)

## 1. Джерела істини
Код проєкту виводиться безпосередньо з моделей у каталозі `models/`:
- Діаграма класів: `models/lab02_classes.puml`
- Діаграма станів `TrainingSession`: `models/lab05_training_session_state.puml` (`models/lab10_states_numbered.puml`)
- Формальні інваріанти: `models/lab07_spec_z.txt`, `models/lab07_spec.vdmsl`, `models/lab08_static.als`, `models/lab08_dynamic.als`
- Архітектура та контейнери: `models/lab09_containers.puml`, `models/ADR-001_ztu_rest_api.md`
- Тест-кейси: `models/lab10_test_cases.csv`

## 2. Правила відображення моделей у Java 21
- Усі класи, переліки та інтерфейси (`User`, `Coach`, `Athlete`, `Team`, `Player`, `TrainingSession`, `Result`, `BluetoothSensor`, `SyncManager`, `LocalStore`, `Syncable`) розташовуються в пакеті `ua.ztu.mapz.tempometrics.domain`.
- Стани `SessionStatus` (`DRAFT`, `SCHEDULED`, `PREPARING`, `MEASURING`, `CHECKING`, `SYNCING`, `PENDING_SYNC`, `PAUSED`, `COMPLETED`, `CANCELLED`, `ARCHIVED`) та переходи `T1`–`T16`, `I1`, `H*` реалізуються в `TrainingSession`.
- Інваріанти `fullTime > 0`, `gates.size() <= 8`, `attempts <= 3`, унікальність `isBest` та обов'язковість синхронізації перед `COMPLETED` перевіряються на рівні домену.

## 3. Перевірки перед комітом
- Усі тест-кейси `ТК-01`–`ТК-14` оформлені як JUnit 5 тести з `@DisplayName("ТК-NN …")`.
- Перед комітом має виконуватися `mvn verify` (JUnit + JaCoCo).
