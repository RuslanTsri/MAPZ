# AGENTS.md - Правила для AI-агента (Tempo Metrics, Lab 11)

## 1. Джерело істини
Перед змінами коду звіряйся з моделями в `../models/` (копії артефактів ЛР1-10):
- UC/актори: `../models/lab01_usecase.puml`
- Класи/сутності: `../models/lab02_classes.puml`
- Стани `TrainingSession` (T1-T16, guard attempts<3, H*): `../models/lab05_training_session_state.puml`
- Інваріанти: `../models/lab07_spec_Z.txt`, `../models/lab07_spec_vdmsl.vdmsl`, `../models/lab08_static.als`, `../models/lab08_dynamic.als`
- Архітектура/ADR: `../models/lab09_component.puml`, `../models/ADR-001_ztu_rest_api.md`
- Тест-кейси: `../models/lab10_test_cases.csv`

## 2. Правила реалізації
- Не вигадуй production-конфіг/секрети; REST API Житомирської політехніки та OTA/BLE у прототипі — мок.
- Сутності/поля мають відповідати моделям: `Team`, `Player`, `TrainingSession`, `Result(fullTime,gates,is_best)`, `BluetoothSensor`, `SyncManager`.
- Для змін стану `TrainingSession` спирайся на Lab05 (`src/domain.js` містить явний автомат переходів).
- Інваріанти: `fullTime > 0`, `gates >= 0`, один `is_best` на гравця в межах набору результатів, завершену/скасовану сесію не вимірювати.

## 3. Перевірка перед commit/push
```bash
npm test
npm run test:junit
npm run test:coverage
```
Усі UC1-UC12 та ТК-01..ТК-14 мають проходити. Нові зміни фіксуй у `../docs/model_changes.md` та трасуванні `../docs/traceability.md`.
