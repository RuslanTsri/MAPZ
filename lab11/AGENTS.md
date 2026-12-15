# AGENTS.md — Правила для ШІ-агента (Лабораторна робота №11, Tempo Metrics)

## 1. Джерела істини
Усі зміни бізнес-логіки спершу фіксуються в моделях у `models/`:
- Класи та зв'язки: `models/lab02_classes.puml`
- Машина станів `TrainingSession`: `models/lab05_training_session_state.puml`, `models/lab10_states_numbered.puml`
- Формальні інваріанти: `models/lab07_spec_z.txt`, `models/lab07_spec.vdmsl`, `models/lab08_dynamic.als`
- Тест-кейси: `models/lab10_test_cases.csv`
- Архітектура та контейнери: `models/lab09_containers.puml`, `models/ADR-001_ztu_rest_api.md`

## 2. Правила відображення моделей у Java 21
- Пакет доменної моделі: `ua.ztu.mapz.tempometrics.domain`.
- Пакет серверного застосунку: `ua.ztu.mapz.tempometrics.app`.
- Класи, переліки та методи зберігають точні імена з `models/lab02_classes.puml`: `User`, `Coach`, `Athlete`, `Team`, `Player`, `TrainingSession`, `Result`, `BluetoothSensor`, `SyncManager`, `LocalStore`, `Syncable`.
- Інваріанти Z/VDM-SL/Alloy: `fullTime > 0`, `gates.size() <= 8`, `attempts <= 3`, єдиний `isBest` на гравця в межах сесії, `COMPLETED` допускається лише після синхронізації всіх результатів.

## 3. Перевірка перед комітом
```bash
mvn test verify
```
Усі тести (`ТК-01`–`ТК-14`, приховані шляхи та інваріанти) мають проходити без винятків.
