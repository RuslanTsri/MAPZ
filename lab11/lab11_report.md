# Лабораторна робота №11. Генерування коду з моделей за допомогою ШІ-агента, тестування та конвеєр CI/CD (Tempo Metrics)

**Студент:** Цимбалюк Руслан Іванович · **Група:** ІПЗ-23-4 · **Предметна область:** **Tempo Metrics**  
**Відеозахист:** `[ДОДАТИ ПОСИЛАННЯ НА ВІДЕОЗАХИСТ ПЕРЕД ПОДАННЯМ]`

## 1. Мета
Вивести програмну реалізацію системи **Tempo Metrics** на Java 21 безпосередньо з діаграм класів і станів (Лаб. 2, 5), перетворити тест-кейси Лаб. 10 (`ТК-01`–`ТК-14`) на автоматизовані тести JUnit 5 із перевіркою інваріантів (Лаб. 7–8), налаштувати багатоетапне збирання Docker із PostgreSQL, конвеєр GitLab CI/CD (`build`, `test` зі звітом JUnit і покриттям JaCoCo, `deploy`) та зафіксувати наскрізну простежуваність і протокол використання ШІ.

## 2. Вихідні моделі (`models/`) та правила для ШІ-агента (`AGENTS.md`)
У каталозі [models/](models/) зібрано узгоджені вихідні артефакти предметної області **Tempo Metrics**:
- Діаграма класів: [models/lab02_classes.puml](models/lab02_classes.puml) (`User`, `Coach`, `Athlete`, `Team`, `Player`, `TrainingSession`, `Result`, `BluetoothSensor`, `SyncManager`, `LocalStore`, `Syncable`).
- Діаграма станів: [models/lab05_training_session_state.puml](models/lab05_training_session_state.puml) та нумерована [models/lab10_states_numbered.puml](models/lab10_states_numbered.puml) (`T1`–`T16`, `I1`, `H*`).
- Формальні специфікації та інваріанти: [models/lab07_spec_z.txt](models/lab07_spec_z.txt), [models/lab07_spec.vdmsl](models/lab07_spec.vdmsl), [models/lab08_static.als](models/lab08_static.als), [models/lab08_dynamic.als](models/lab08_dynamic.als).
- Архітектура та тест-кейси: [models/lab09_containers.puml](models/lab09_containers.puml), [models/ADR-001_ztu_rest_api.md](models/ADR-001_ztu_rest_api.md), [models/lab10_tempo_process.bpmn](models/lab10_tempo_process.bpmn), [models/lab10_test_cases.csv](models/lab10_test_cases.csv).

Правила генерування та перевірки перед комітом зафіксовано в [AGENTS.md](AGENTS.md).

## 3. Реалізація доменної моделі та машини станів (Java 21)
З моделей [lab02_classes.puml](models/lab02_classes.puml) та [lab05_training_session_state.puml](models/lab05_training_session_state.puml) згенеровано проєкт Maven (`ua.ztu.mapz:tempo-metrics:1.0.0`, [pom.xml](pom.xml)):
- **Доменна модель (`ua.ztu.mapz.tempometrics.domain`):**
  - Переліки [SessionStatus](src/main/java/ua/ztu/mapz/tempometrics/domain/SessionStatus.java), [SessionEvent](src/main/java/ua/ztu/mapz/tempometrics/domain/SessionEvent.java), [SyncStatus](src/main/java/ua/ztu/mapz/tempometrics/domain/SyncStatus.java), [SensorStatus](src/main/java/ua/ztu/mapz/tempometrics/domain/SensorStatus.java), [AthleteStatus](src/main/java/ua/ztu/mapz/tempometrics/domain/AthleteStatus.java).
  - Класи [User](src/main/java/ua/ztu/mapz/tempometrics/domain/User.java), [Coach](src/main/java/ua/ztu/mapz/tempometrics/domain/Coach.java), [Athlete](src/main/java/ua/ztu/mapz/tempometrics/domain/Athlete.java), [Team](src/main/java/ua/ztu/mapz/tempometrics/domain/Team.java), [Player](src/main/java/ua/ztu/mapz/tempometrics/domain/Player.java), [Result](src/main/java/ua/ztu/mapz/tempometrics/domain/Result.java), [BluetoothSensor](src/main/java/ua/ztu/mapz/tempometrics/domain/BluetoothSensor.java), [LocalStore](src/main/java/ua/ztu/mapz/tempometrics/domain/LocalStore.java), [SyncManager](src/main/java/ua/ztu/mapz/tempometrics/domain/SyncManager.java), інтерфейс [Syncable](src/main/java/ua/ztu/mapz/tempometrics/domain/Syncable.java).
  - Машина станів [TrainingSession](src/main/java/ua/ztu/mapz/tempometrics/domain/TrainingSession.java): реалізує переходи `T1`–`T16`, внутрішній перехід `I1` (без виклику `entry`/`exit`), глибоку історію `H*` (`PAUSE` → `RESUME`), лічильник спроб `attempts < 3`, унікальність `isBest` та викидає [TransitionRejectedException](src/main/java/ua/ztu/mapz/tempometrics/domain/TransitionRejectedException.java) на прихованих шляхах.
- **Серверний контейнер (`ua.ztu.mapz.tempometrics.app`):**
  - [TempoMetricsApp](src/main/java/ua/ztu/mapz/tempometrics/app/TempoMetricsApp.java) надає HTTP-ендпоінти `/health`, `POST /sessions/{id}/{event}`, `GET /sessions/{id}` із журналюванням у пам'яті або в PostgreSQL через [JdbcSessionEventLog](src/main/java/ua/ztu/mapz/tempometrics/app/JdbcSessionEventLog.java).
- **Додатковий UI веб-прототип:** [lab11/prototype/](prototype/index.html) (`node --test tests/uc.test.mjs`, 11/11 тестів пройдено).

## 4. Автоматизовані тести JUnit 5 та покриття JaCoCo
Тест-кейси Лаб. 10 ([models/lab10_test_cases.csv](models/lab10_test_cases.csv)) реалізовано на JUnit 5:
- [TrainingSessionStateMachineTest.java](src/test/java/ua/ztu/mapz/tempometrics/domain/TrainingSessionStateMachineTest.java):
  - `ТК-01`–`ТК-09`, `ТК-13` із анотаціями `@DisplayName("ТК-NN …")`;
  - `@ParameterizedTest` (`@MethodSource("hiddenPathCases")`) для негативних тестів прихованих шляхів (`ТК-10`, `ТК-11`, `ТК-12`, `ТК-14` та додаткові заборонені переходи).
- [TempoMetricsInvariantsTest.java](src/test/java/ua/ztu/mapz/tempometrics/domain/TempoMetricsInvariantsTest.java):
  - перевірка інваріанта БП2 (`fullTime > 0`, `gates.size() <= 8`);
  - перевірка унікальності `isBest` при однаковому часі (контрприклад Alloy `DistinctTimesInSession`);
  - перевірка інваріанта Z (`status = COMPLETED => всі результати SYNCED`);
  - перевірка поведінки сутностей `Coach`, `Team`, `Player`, `Athlete`, `BluetoothSensor`.

Звіт покриття коду формується плагіном `jacoco-maven-plugin` (`mvn verify` → `target/site/jacoco/jacoco.csv`).

## 5. Контейнеризація Docker Compose та конвеєр CI/CD
- Багатоетапний [Dockerfile](Dockerfile): етап `build` (`maven:3.9-eclipse-temurin-21`) компілює та пакує `tempo-metrics.jar`, етап запуску (`eclipse-temurin:21-jre-alpine`) запускає сервіс із `HEALTHCHECK` на `/health`.
- [docker-compose.yml](docker-compose.yml): 2 сервіси за C4-діаграмою контейнерів ([models/lab09_containers.puml](models/lab09_containers.puml)) — `db` (`postgres:16-alpine` з healthcheck `pg_isready`) та `app` (`tempo-metrics`, порт `8080`).
- Конвеєр [../.gitlab-ci.yml](../.gitlab-ci.yml) на `git.ztu.edu.ua`:
  - `build`: `mvn compile`;
  - `test`: `mvn verify` зі збереженням артефактів JUnit (`target/surefire-reports/TEST-*.xml`) і покриття JaCoCo (`target/site/jacoco/`);
  - `deploy_review`: `docker compose up -d --build` + димовий тест `/health` та `POST /sessions/s1/SCHEDULE` → `SCHEDULED`.

## 6. Таблиця наскрізної простежуваності «модель → код → тест»

| Елемент моделі (`models/`) | Елемент коду (`src/main/java/...`) | Тест JUnit 5 (`src/test/java/...`) | Етап CI/CD |
|---|---|---|---|
| `T1`, `T2`, `T4`, `T6`, `T7`, `T9`, `T15`, `T16` (`lab05`, `lab10`) | `TrainingSession.fire(...)` (`DRAFT` → `ARCHIVED`) | `ТК-01` (`tk01FullHappyPath`) | `test` |
| `T11`, `T12` (`Syncing ↔ PendingSync`) | `SyncManager.enqueue()`, `flush()`, `onSyncTimeout()` | `ТК-02` (`tk02OfflineQueueAndRestore`) | `test` |
| `T13`, `T14` (глибока історія `H*`) | `TrainingSession.historyState`, `PAUSE`, `RESUME` | `ТК-03` (`tk03PauseAndResumeDeepHistory`) | `test` |
| `T3`, `T5` (`Draft/Scheduled → Cancelled`) | `TrainingSession.handleDraft()`, `handleScheduled()` | `ТК-04`, `ТК-13` | `test` |
| `T8 [attempts < 3]`, `T10` (`>= 3`) | `TrainingSession.handleChecking()`, `MAX_ATTEMPTS = 3` | `ТК-05`, `ТК-06`, `ТК-07` | `test` |
| `T4 [team != null && testType != ""]` | Перевірка у `TrainingSession.handleScheduled()` | `ТК-08` (`tk08StartRejectedWithoutTeam`) | `test` |
| `I1 updateSensorStatus(status)` | `TrainingSession.handleMeasuring()` без `entry`/`exit` | `ТК-09` (`tk09InternalTransitionUpdateSensorStatus`) | `test` |
| Приховані шляхи (`Preparing`, `Completed`, `PendingSync`, `Syncing`) | `TransitionRejectedException` у `TrainingSession.reject()` | `ТК-10`–`ТК-12`, `ТК-14` (`hiddenPathsAreRejected`) | `test` |
| Інваріант Z/VDM-SL: `fullTime > 0`, `gates <= 8` | `Result.recordMeasurement()`, `validate()` | `resultMeasurementBoundsInvariant` | `test` |
| Інваріант Alloy `DistinctTimesInSession` / `isBest` | `TrainingSession.recalculateIsBestForPlayer()` | `uniqueIsBestEvenOnTie` | `test` |
| Інваріант Z: `COMPLETED ⇒ all SYNCED` | `TrainingSession.handleSyncing()` (`CONFIRM_SYNC`) | `completedSessionMeansAllResultsSynced` | `test` |
| Класи `Coach`, `Team`, `Player`, `Athlete`, `BluetoothSensor` | Відповідні класи в `domain/` | `domainEntitiesBehavior` | `test` |
| C4-контейнери та `lab03_deployment.puml` | `TempoMetricsApp`, `JdbcSessionEventLog`, `Dockerfile`, `docker-compose.yml` | Димовий тест `POST /sessions/s1/SCHEDULE` | `deploy_review` |

## 7. Протокол використання ШІ

| № | Завдання до ШІ | Результат генерації | Ручна перевірка та виправлені дефекти |
|---|---|---|---|
| 1 | Генерація каркаса доменних класів Java 21 за `lab02_classes.puml` | Класи `User`, `Coach`, `Athlete`, `Team`, `Player`, `Result`, `BluetoothSensor`, `SyncManager`, `LocalStore` | Додано перевірки інваріантів `fullTime > 0` і `gates.size() <= 8` у `Result.recordMeasurement()` |
| 2 | Реалізація машини станів `TrainingSession` (`T1`–`T16`, `I1`, `H*`) | Метод `fire(SessionEvent, Object)` і обробники станів | Виправлено облік `measuringEntryCount` при `I1`, щоб внутрішній перехід не викликав `entry`/`exit`; додано прапорець `marked` для унікальності `isBest` |
| 3 | Перетворення `lab10_test_cases.csv` на JUnit 5 тести | `TrainingSessionStateMachineTest` і `TempoMetricsInvariantsTest` | Звірено всі `@DisplayName("ТК-NN …")` із таблицею `ТК-01`–`ТК-14` та додано параметризований тест прихованих шляхів |
| 4 | Налаштування Maven, JaCoCo, Docker та `.gitlab-ci.yml` | `pom.xml`, `Dockerfile`, `docker-compose.yml`, `.gitlab-ci.yml` | Перевірено компіляцію всіх 21 файлів Java (`javac`) і узгоджено димовий тест у `deploy_review` з ендпоінтом `/sessions/s1/SCHEDULE` |

## 8. Висновки
Повторно виконано Лабораторну роботу №11 у суворій відповідності до моделей: прибрано сторонні матеріали, створено каталог `models/`, реалізовано доменну модель і машину станів `TrainingSession` на Java 21, перетворено всі 14 тест-кейсів `ТК-01`–`ТК-14` та інваріанти на тести JUnit 5 із покриттям JaCoCo, налаштовано Docker Compose (`app` + `PostgreSQL`) і конвеєр GitLab CI/CD (`build` → `test` → `deploy_review`), а також задокументовано простежуваність і протокол ШІ.
