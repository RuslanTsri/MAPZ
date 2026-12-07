# AGENTS.md — Правила для ШІ-агента проєкту Tempo Metrics

## 1. Джерела істини
Усі зміни бізнес-логіки спершу фіксуються в остаточних моделях у `../../coursework/models/`, а вже потім у коді:
- Класи та зв'язки: `../../coursework/models/lab02_classes.puml`
- Машина станів `TrainingSession`: `../../coursework/models/lab05_training_session_state.puml`
- Формальні інваріанти: `../../coursework/models/lab07_spec_z.txt`, `../../coursework/models/lab08_dynamic.als`
- Архітектура та контейнери: `../../coursework/models/lab09_containers.puml`, `../../coursework/models/ADR-001_ztu_rest_api.md`

## 2. Правила відображення моделей у код
- **Класи та сутності:** `User`, `Coach`, `Athlete`, `Team`, `Player`, `TrainingSession`, `Result`, `BluetoothSensor`, `SyncManager`, `LocalStore`.
- **Іменування:** класи й стани — `PascalCase` (`Draft`, `Measuring`, `Completed`), методи й поля — `camelCase` (`fullTime`, `isBest` / `is_best` у JSON API).
- **Інваріанти:**
  - `fullTime > 0` та `gates.length <= 8` обов'язково перевіряються перед збереженням;
  - Для кожного гравця в межах набору результатів лише один запис має `is_best: true`;
  - Повторні відхилення обмежені `attempts < 3`;
  - У станах `Завершена` (`Completed`) або `Скасована` (`Cancelled`) нові вимірювання заборонені.

## 3. Перевірки перед комітом
Перед кожним комітом обов'язково виконати:
```bash
cd lab11/prototype && node --test tests/uc.test.mjs
```
Усі тести (`UC1`–`UC12`, інваріанти, `SyncManager`) мають бути зеленими.
