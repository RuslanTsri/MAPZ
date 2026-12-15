# Лабораторна робота №11. Прототип, тестування та розгортання Tempo Metrics

**Студент:** Цимбалюк Руслан Іванович  
**Група:** ІПЗ-23-4  
**Предметна область:** Tempo Metrics (кросплатформний застосунок для спортивних тестувань, REST API сервера Житомирської політехніки)

## 1. Мета
Реалізувати робочий прототип системи **Tempo Metrics** за моделями ЛР №1-10, покрити UC1-UC12 і тест-кейси ЛР10 автотестами, підготувати трасування «модель -> код -> тест», Docker/CI конфігурацію та звіт.

## 2. Моделі як джерело істини (lab11/models)
У `lab11/models/` винесені копії ключових артефактів:
- ЛР1: `lab01_usecase.puml/.svg` (UC1-UC12, актори).
- ЛР2: `lab02_classes.puml/.svg` (класи `TrainingSession`, `Result`, `Player`, `Team`, `BluetoothSensor`, `SyncManager` тощо).
- ЛР5: `lab05_training_session_state.puml/.svg` (стани/переходи T1-T16, guard `attempts < 3`, H*).
- ЛР7: `lab07_spec_Z.txt`, `lab07_spec_vdmsl.vdmsl` (інваріанти).
- ЛР8: `lab08_static.als`, `lab08_dynamic.als` (Alloy-модель).
- ЛР9: C4/component/deployment + `ADR-001_ztu_rest_api.md` (рішення про REST API Житомирської політехніки).
- ЛР10: `lab10_test_cases.csv`, `lab10_bpmn_*.bpmn`, `lab10_risk_table.csv` (тест-кейси ТК-01..ТК-14).

## 3. Структура lab11
```text
lab11/
  .gitlab-ci.yml
  docs/
    ai_protocol.md
    traceability.md
    model_changes.md
  lab11_deployment.puml
  lab11_deployment.svg
  lab11_report.md
  models/...
  prototype/
    Dockerfile
    docker-compose.yml
    index.html
    styles.css
    package.json
    scripts/lcov-to-cobertura.mjs
    src/domain.js
    src/store.js
    src/importers.js
    src/syncManager.js
    src/seed.js
    src/app.js
    samples/players_polissya.csv
    samples/players_polissya.xlsx
    tests/uc.test.mjs
    tests/lab10.test.mjs
```

## 4. Реалізація (зв'язок з моделями)
- `src/domain.js` — явний доменний шар, виведений з ЛР2/ЛР5: `SessionStatus`, `TRANSITIONS T1-T16`, `TrainingSessionStateMachine.canTransition/transition` (guard `attempts < 3`, H*), `ResultEntity` (інваріанти `fullTime>0`, `gates>=0`).
- `src/store.js` — застосунковий сервіс/LocalStore: UC1-UC12, валідація, `is_best`, offline-позначки `LOCAL_ONLY/QUEUED/SYNCED`, OTA manifest/check/apply.
- `src/importers.js` — UC3-UC5 CSV/XLSX (ZIP+XML парсер без сторонніх залежностей) + валідація рядків.
- `src/syncManager.js` — UC11 SyncManager/очереджувач з адаптером сховища (localStorage/MemoryStorage) і мок-викликом REST API `https://api.tempo.ztu.edu.ua/v1/sync`.
- `src/app.js` + `index.html` + `styles.css` — статичний веб-UI (GitHub Pages/Vercel friendly), який демонструє UC1-UC12 вручну.

## 5. Таблиця UC/API/статус

| UC | Сценарій | Реалізація | API (модель) | Статус |
|---|---|---|---|---|
| UC1 | Вхід через Email | `store.loginWithEmail()` | `POST /api/auth/email` | Реалізовано |
| UC2 | Керування командами | `createTeam/updateTeam/deleteTeam()` | `POST/PUT/DELETE /api/teams` | Реалізовано |
| UC3 | Імпорт списку гравців | `validatePlayerImportRows()+commitImportedPlayers()` | `POST /api/players/import` | Реалізовано |
| UC4 | Імпорт CSV | `parseCsvRows()` + sample CSV | `POST /api/players/import` | Реалізовано |
| UC5 | Імпорт XLSX | `parseXlsxRows()` (ZIP+XML) + sample XLSX | `POST /api/players/import` | Реалізовано |
| UC6 | Створення сесії | `createSession()` | `POST /api/sessions` | Реалізовано |
| UC7 | Провести тестування | `simulateBluetoothMeasurement()/reject.../pause/resume` | `POST /api/results` | Реалізовано (мок BLE) |
| UC8 | Зареєструвати результат | `confirmPendingMeasurement()`, `fullTime/gates/is_best` | `POST /api/results` | Реалізовано |
| UC9 | Рейтинги | `getRankings()` | `GET /api/analytics` | Реалізовано |
| UC10 | Експорт аналітики | `exportAnalytics()` CSV/JSON | `GET /api/analytics/export` | Реалізовано |
| UC11 | Синхронізація REST API ЖП | `SyncManager.enqueue/flush/onConnectionRestored` | `POST /api/sync` | Реалізовано (мок API) |
| UC12 | OTA Expo Updates | `checkOtaUpdates/applyOtaUpdate()` | `GET /api/ota/manifest` | Реалізовано (мок OTA) |

## 6. Трасування модель -> код -> тест
Повна таблиця: [`docs/traceability.md`](docs/traceability.md).

Ключові приклади:
- Lab01 UC1-UC12 -> `store.js/importers.js/syncManager.js` -> `tests/uc.test.mjs`.
- Lab02/Lab05 `TrainingSession`/T1-T16/guard attempts<3/H* -> `src/domain.js` -> `tests/lab10.test.mjs` (ТК-01..ТК-14).
- Lab07/Lab08 інваріанти (`fullTime>0`, один `is_best`, не вимірювати завершену) -> `domain.js/store.js` -> `tests/uc.test.mjs` + `tests/lab10.test.mjs`.
- Lab09/ADR-001 REST API ЖП + offline-first -> `syncManager.js/store.js` -> UC11 тест.

## 7. Тестування (Lab10 -> автотести)

Команди:
```bash
cd lab11/prototype
npm test
npm run test:junit
npm run test:coverage
```

Фактичний результат (локально): **26 tests, 26 pass, 0 fail**.
- `tests/uc.test.mjs` — 11 тестів (UC1-UC12 + інваріанти + SyncManager subscribe).
- `tests/lab10.test.mjs` — 15 тестів (ТК-01..ТК-14 + доменний інваріант Result).

JUnit XML: `prototype/reports/junit.xml` (генерується `npm run test:junit` / CI).  
Coverage (node experimental): `prototype/reports/lcov.info`, `prototype/reports/cobertura-coverage.xml` (генерується `npm run test:coverage` / CI).  
Локальний coverage summary: **93.84% lines, 73.25% branch, 92.41% funcs** (all files).

## 8. Docker / Docker Compose
- `prototype/Dockerfile` — Nginx static image для прототипу.
- `prototype/docker-compose.yml` — запуск на `http://localhost:8088`.

Команди:
```bash
cd lab11/prototype
docker compose up --build
```

## 9. CI/CD (GitLab, build/test/deploy)
Файл: `lab11/.gitlab-ci.yml`.

| Stage | Що робить | Артефакти |
|---|---|---|
| build | `node --check` для `domain/store/importers/syncManager/seed/app` | - |
| test | `node --test` з JUnit + lcov + cobertura conversion | `reports/junit.xml`, `reports/lcov.info`, `reports/cobertura-coverage.xml`, GitLab JUnit+coverage report |
| deploy (`pages`) | копіює `lab11/prototype` у `public/` для GitLab Pages (тільки default branch) | `public/` |

Примітка: реальний запуск pipeline потребує репозиторію на `git.ztu.edu.ua` і runner (див. методичку). У цьому середовищі pipeline не запускався віддалено.

## 10. Протокол використання ШІ
Детально: [`docs/ai_protocol.md`](docs/ai_protocol.md).  
Коротко: ШІ використано для аналізу заувачень, трасування моделей у код/тести, генерації CI/документів; результати перевірені локальними тестами та ручною звіркою з UC/ТК.

## 11. Розбіжності модель -> код
Детально: [`docs/model_changes.md`](docs/model_changes.md). Основні: `isBest` vs `is_best`, спрощений UI-стан після 3 спроб vs повний guard у domain state machine, мок REST/OTA/BLE.

## 12. Результат
Прототип Tempo Metrics реалізує UC1-UC12, має автотести UC + ТК-01..ТК-14, JUnit/coverage артефакти, traceability, AI protocol, Docker і GitLab CI конфігурацію. Матеріали готові до розміщення в репозиторії `git.ztu.edu.ua` і запуску pipeline.
