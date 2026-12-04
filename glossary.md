# Глосарій моделі Tempo Metrics

**Предметна область:** **Tempo Metrics** — спортивні тестування, облік результатів (Bluetooth-сенсор часу) та аналітика спортсменів.  
**Архітектурне рішення (ADR-001):** хмарний Supabase/PostgreSQL із комплексного звіту замінено на власний REST API (`Node.js / TypeScript`) та реляційну БД на сервері Житомирської політехніки.

## Ключові сутності та класи (Лаб. №2)
- `User` (абстрактний / базовий), `Coach` (Тренер), `Athlete` (Спортсмен)
- `Teams` (Команди), `Players` (Гравці), `Sessions` / `TrainingSession` (Тренувальні сесії)
- `Results` (Результати вимірювань: поля `fullTime`, `gates`, `is_best`)
- `BluetoothSensor` (BLE GATT-сенсор часу), `SyncManager` (офлайн-черга синхронізації), `ExpoUpdates` (OTA-оновлення)

## Формальні та архітектурні моделі (Лаб. №7–№11)
- **Лаб. №7:** Z-специфікація та VDM-SL моделі сесії тестування й черги синхронізації ([Лаб7_специфікація_Z.txt](lab07/Лаб7_специфікація_Z.txt), [Лаб7_специфікація.vdmsl](lab07/Лаб7_специфікація.vdmsl))
- **Лаб. №8:** Alloy 6 статична й динамічна моделі ([Лаб8_модель_статична.als](lab08/Лаб8_модель_статична.als), [Лаб8_модель_динаміка.als](lab08/Лаб8_модель_динаміка.als))
- **Лаб. №9:** C4-архітектура ([lab09_context.puml](lab09/lab09_context.puml), [lab09_containers.puml](lab09/lab09_containers.puml), [lab09_components.puml](lab09/lab09_components.puml)) та [lab09_adr_001.md](lab09/lab09_adr_001.md)
- **Лаб. №10:** BPMN-процес тестування й синхронізації ([lab10_order_process.bpmn](lab10/lab10_order_process.bpmn)), нумерована діаграма станів ([lab10_state_numbered.puml](lab10/lab10_state_numbered.puml)) і тест-кейси ([lab10_test_cases.csv](lab10/lab10_test_cases.csv))
- **Лаб. №11:** Статичний веб-прототип ([lab11/prototype/](lab11/prototype/index.html)), автотести `node --test` ([tests/uc.test.mjs](lab11/prototype/tests/uc.test.mjs)) та діаграма розгортання ([lab11_deployment.puml](lab11/lab11_deployment.puml))
