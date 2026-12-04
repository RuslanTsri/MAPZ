# Лабораторна робота №11. Прототипування, автотести та розгортання Tempo Metrics

**Студент:** Цимбалюк Руслан Іванович · **Група:** ІПЗ-23-4 · **Предметна область:** **Tempo Metrics**

## 1. Мета
Реалізувати робочий статичний веб-прототип системи **Tempo Metrics** за моделями Лаб. №1–№10, покрити всі 12 варіантів використання (`UC1`–`UC12`) автотестами та описати схему розгортання.

## 2. Посилання та файли
- **Реліз у Google Play:** https://play.google.com/store/apps/details?id=com.scienceparkztu.tempometrics&hl=ru
- **URL задеплоєного веб-прототипу (GitHub Pages / Vercel):** `[вказати URL після деплою lab11/prototype/]`
- **Веб-прототип:** [lab11/prototype/index.html](prototype/index.html) (модулі [store.js](prototype/src/store.js), [importers.js](prototype/src/importers.js), [syncManager.js](prototype/src/syncManager.js), [seed.js](prototype/src/seed.js), [app.js](prototype/src/app.js))
- **Приклади файлів для імпорту:** [players_polissya.csv](prototype/samples/players_polissya.csv), [players_polissya.xlsx](prototype/samples/players_polissya.xlsx)
- **Автотести:** [tests/uc.test.mjs](prototype/tests/uc.test.mjs)
- **Діаграма розгортання:** [lab11_deployment.puml](lab11_deployment.puml) ([SVG](lab11_deployment.svg))

## 3. Матриця покриття UC1–UC12

| UC | Варіант використання | Екран / функція у прототипі | API-ендпоінт (мок ЖТДУ) | Статус тесту |
|---|---|---|---|---|
| UC1 | Увійти через Email | Форма входу (`loginWithEmail`) для ролей Тренер / Спортсмен | `POST /api/auth/email` | Пройдено |
| UC2 | Керувати командами | Блок «Команди (CRUD)» (`createTeam`, `updateTeam`, `deleteTeam`) | `POST/PUT/DELETE /api/teams` | Пройдено |
| UC3 | Імпортувати список гравців | Попередній перегляд, валідація рядків, `commitImportedPlayers` | `POST /api/players/import` | Пройдено |
| UC4 | Імпортувати список із CSV | Завантаження `.csv` або кнопка «Приклад CSV» (`parseCsvRows`) | `POST /api/players/import` | Пройдено |
| UC5 | Імпортувати список із XLSX | Завантаження `.xlsx` (`parseXlsxRows` — ZIP + XML) | `POST /api/players/import` | Пройдено |
| UC6 | Створити тренувальну сесію | Форма «Тренувальні сесії» (`createSession`) | `POST /api/sessions` | Пройдено |
| UC7 | Провести спортивне тестування | Вибір сесії й спортсмена, підтвердження/відхилення (до 3 спроб) | `POST /api/results` | Пройдено |
| UC8 | Зареєструвати результат тестування | Кнопка «Симуляція Bluetooth-сенсора часу» (`fullTime`, `gates`, `is_best`) | `POST /api/results` | Пройдено |
| UC9 | Переглянути командні й загальні рейтинги | Таблиця рейтингів із фільтром по команді (`getRankings`) | `GET /api/analytics` | Пройдено |
| UC10 | Експортувати аналітику для штабу | Кнопки «Експорт CSV» / «Експорт JSON» (`exportAnalytics`) | `GET /api/analytics/export` | Пройдено |
| UC11 | Синхронізувати дані з REST API | Перемикач Онлайн/Офлайн, черга `SyncManager`, кнопка «Синхронізувати» | `POST /api/sync` | Пройдено |
| UC12 | Отримати OTA-оновлення застосунку | Кнопка «OTA Expo Updates» (`checkOtaUpdates`, `applyOtaUpdate`) | `GET /api/ota/expo-updates-manifest` | Пройдено |

## 4. Результати запуску автотестів (`node --test`)

Команда запуску з каталогу `lab11/prototype`:
```bash
node --test tests/uc.test.mjs
```

Лог виконання:
```text
✔ UC1: Вхід через Email (Тренер та Спортсмен) (3.5332ms)
✔ UC2: Керування командами (CRUD) (0.5224ms)
✔ UC3 + UC4: Імпорт списку гравців із CSV з валідацією рядків (0.9978ms)
✔ UC3 + UC5: Імпорт списку гравців із XLSX (41.9098ms)
✔ UC6 + UC7 + UC8: Створення сесії, симуляція Bluetooth-сенсора, підтвердження та is_best (0.7566ms)
✔ UC7 (альтернативний потік): Відхилення некоректного виміру та ліміт 3 спроб (0.4389ms)
✔ UC9 + UC10: Командні та загальні рейтинги + експорт аналітики (CSV/JSON) (1.546ms)
✔ UC11: Офлайн-черга SyncManager та синхронізація з REST API Політехніки (0.6199ms)
✔ UC12: Перевірка та застосування OTA-оновлень Expo Updates (0.3623ms)
ℹ tests 9
ℹ suites 0
ℹ pass 9
ℹ fail 0
ℹ cancelled 0
ℹ skipped 0
ℹ todo 0
ℹ duration_ms 145.6314
```

## 5. Покроковий сценарій перевірки прототипу (без відео)
1. Відкрийте `lab11/prototype/index.html` через локальний веб-сервер (наприклад, `npx serve lab11/prototype`) або задеплоєний URL — одразу завантажаться seed-дані команд «ФК «Полісся» U-19» та «ЖТДУ Легка атлетика».
2. **UC1:** У блоці «Вхід через Email» натисніть «Увійти» з `coach@polissya.ztu.edu.ua` (Тренер) — у шапці зʼявиться бейдж користувача.
3. **UC2:** Створіть нову команду у блоці «Команди (CRUD)» і переконайтеся, що вона зʼявилась у списках вибору.
4. **UC3–UC5:** У блоці «Імпорт гравців» натисніть «Приклад CSV» або завантажте `samples/players_polissya.csv` / `samples/players_polissya.xlsx`, перегляньте валідацію (3 валідних, 1 помилковий рядок у CSV) та натисніть «Підтвердити імпорт валідних».
5. **UC6–UC8:** Створіть нову тренувальну сесію, оберіть її та гравця, натисніть **«Симуляція Bluetooth-сенсора часу»**, перевірте згенеровані `fullTime` та 4 гейти і натисніть «Підтвердити результат».
6. **UC9–UC10:** Перевірте оновлення таблиці рейтингів (зірочка `⭐` біля `is_best`) та натисніть «Експорт CSV» або «Експорт JSON».
7. **UC11:** Перемкніть «REST API ЖТДУ: Онлайн» в офлайн-режим, підтвердьте ще одне вимірювання BLE — лічильник черги `SyncManager` збільшиться до `1`. Поверніть «Онлайн» і натисніть «Синхронізувати (1)».
8. **UC12:** Натисніть «OTA Expo Updates» у шапці та застосуйте знайдене оновлення `1.2.1`.

## 6. Таблиця простежуваності (Модель → Код → Тест)

| Елемент моделі (Лаб. 1–10) | Елемент коду (`lab11/prototype/`) | Автотест (`tests/uc.test.mjs`) |
|---|---|---|
| UC1 «Увійти через Email» (Лаб. 1) | `TempoMetricsApp.loginWithEmail()` (`src/store.js`) | `UC1: Вхід через Email` |
| Класи `Coach`, `Athlete` (Лаб. 2) | Поле `role` у `users` (`src/seed.js`, `src/store.js`) | `UC1: Вхід через Email` |
| UC2, клас `Team` (Лаб. 1, 2) | `createTeam()`, `updateTeam()`, `deleteTeam()` (`src/store.js`) | `UC2: Керування командами (CRUD)` |
| UC3–UC4, `Player` (Лаб. 1, 2) | `parseCsvRows()`, `validatePlayerImportRows()` (`src/importers.js`) | `UC3 + UC4: Імпорт із CSV` |
| UC5 «Імпортувати з XLSX» (Лаб. 1) | `parseXlsxRows()` — ZIP + XML (`src/importers.js`) | `UC3 + UC5: Імпорт із XLSX` |
| UC6, `TrainingSession` (Лаб. 1, 2) | `createSession()` (`src/store.js`) | `UC6 + UC7 + UC8` |
| UC7–UC8, `BluetoothSensor` (Лаб. 1, 2) | `simulateBluetoothMeasurement()` (`src/store.js`) | `UC6 + UC7 + UC8` |
| `Result` (`fullTime`, `gates`, `is_best`) (Лаб. 2) | `confirmPendingMeasurement()`, `_recalculateIsBest()` (`src/store.js`) | `UC6 + UC7 + UC8` |
| Перехід `T8` / умова `спроби < 3` (Лаб. 5, 10) | `rejectPendingMeasurement()` (`attempts >= 3 -> Призупинена`) | `UC7: Відхилення та ліміт 3 спроб` |
| UC9 «Переглянути рейтинги» (Лаб. 1) | `getRankings()` (`src/store.js`) | `UC9 + UC10` |
| UC10 «Експортувати аналітику» (Лаб. 1) | `exportAnalytics()` CSV/JSON (`src/store.js`) | `UC9 + UC10` |
| UC11, `SyncManager` (Лаб. 1, 3, 6, 9) | `SyncManager.enqueue()`, `flush()` (`src/syncManager.js`) | `UC11: Офлайн-черга SyncManager` |
| UC12 «Expo Updates (OTA)» (Лаб. 1, 3, 9) | `checkOtaUpdates()`, `applyOtaUpdate()` (`src/store.js`) | `UC12: OTA Expo Updates` |
| ADR-001 REST API ЖТДУ (Лаб. 9) | `SyncManager._recordApiCall()` (`api.tempo.ztu.edu.ua`) | `UC11: Офлайн-черга SyncManager` |
| CI/CD конвеєр (Лаб. 11) | `.github/workflows/ci.yml` (`node --test`) | Прогін усіх 9 тестів у CI |

## 7. Протокол використання ШІ та розбіжності «модель ↔ код»
- **Запити до ШІ:** (1) генерація структури статичного веб-прототипу без зовнішніх залежностей; (2) реалізація ZIP+XML парсера `.xlsx` на чистому JS; (3) реалізація `SyncManager` із `localStorage` та мок-REST API ЖТДУ; (4) написання набору тестів `node --test` на `UC1`–`UC12`; (5) налаштування GitHub Actions CI.
- **Виявлені та виправлені дефекти:** виправлено розрахунок `is_best` (щоб лише один найкращий результат гравця мав `is_best: true` навіть при однаковому часі), додано підтримку `DecompressionStream` / `node:zlib` для `.xlsx` як у браузері, так і в Node.js.
- **Розбіжності «модель ↔ код» (для оновлення моделей):**
  1. У `lab02_classes.puml` атрибут `isBest` записано в camelCase, тоді як у REST API та seed-даних КЗ використовується `is_best` (варто зафіксувати `is_best` як JSON-мапінг).
  2. У `lab05_state.puml` при `attempts >= 3` сесія переходить у `Скасована`, а в прототипі для зручності тренера вона переводиться у `Призупинена` (можливість відновлення).
  3. У прототипі додано метод `resetSeed()` для демонстрації, якого немає в доменних класах Лаб. 2 (технічна утиліта UI).

## 8. Висновки
Прототип Tempo Metrics (`lab11/prototype/`), автотести `node --test` (9/9 пройдено), CI/CD workflow (`.github/workflows/ci.yml`) та діаграма розгортання повністю реалізують `UC1`–`UC12` і узгоджені з моделями Лаб. №1–№10.
