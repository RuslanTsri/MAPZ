# Лабораторна робота №11. Генерування коду з моделей за допомогою ШІ-агента та конвеєр CI/CD

**Студент:** Цимбалюк Руслан Іванович · **Група:** ІПЗ-23-4 · **Предметна область:** **Tempo Metrics**

## 1. Мета
Реалізувати доменну модель та машину станів `TrainingSession` системи **Tempo Metrics** на Java 21 безпосередньо за моделями Лаб. №1–№10 (`models/`), перетворити тест-кейси `ТК-01`–`ТК-14` з Лаб. №10 на автотести JUnit 5 з оцінкою покриття JaCoCo, налаштувати багатоетапний Docker-образ (`app` + PostgreSQL) та конвеєр GitLab CI/CD (`build` → `test` → `deploy_review`), а також доповнити роботу інтерактивним веб-прототипом.

## 2. Вихідні дані та артефакти
- **Вихідні моделі:** [models/](models/) (`lab02_classes.puml`, `lab05_training_session_state.puml`, `lab07_spec_z.txt`, `lab08_dynamic.als`, `lab10_states_numbered.puml`, `lab10_test_cases.csv`, `ADR-001_ztu_rest_api.md`)
- **Правила для ШІ-агента:** [AGENTS.md](AGENTS.md)
- **Проєкт Java 21 + Maven:** [pom.xml](pom.xml), [src/main/java/ua/ztu/mapz/tempometrics/](src/main/java/ua/ztu/mapz/tempometrics/)
- **Автотести JUnit 5:** [TrainingSessionStateMachineTest.java](src/test/java/ua/ztu/mapz/tempometrics/domain/TrainingSessionStateMachineTest.java), [TempoMetricsInvariantsTest.java](src/test/java/ua/ztu/mapz/tempometrics/domain/TempoMetricsInvariantsTest.java)
- **Docker та CI/CD:** [Dockerfile](Dockerfile), [docker-compose.yml](docker-compose.yml), [.gitlab-ci.yml](../.gitlab-ci.yml)
- **Діаграма розгортання:** [lab11_deployment.puml](lab11_deployment.puml)
- **Додатковий UI веб-прототип:** [prototype/index.html](prototype/index.html) (`11/11` тестів `node --test`)
- **Відеозахист:** `[додати посилання на відеозахист перед поданням форми]`

## 3. Виконання

### 3.1. Правила `AGENTS.md` та відображення моделей у Java 21
У файлі [AGENTS.md](AGENTS.md) зафіксовано, що єдиним джерелом істини є моделі в `models/`. Класи та зв'язки з [lab02_classes.puml](models/lab02_classes.puml) відображено у пакеті `ua.ztu.mapz.tempometrics.domain`:
- абстрактний клас `User` та нащадки `Coach`, `Athlete`;
- сутності `Team`, `Player`, `Result`, `BluetoothSensor`, `SyncManager`, `LocalStore`, `TrainingSession`, інтерфейс `Syncable`;
- переліки `SessionStatus`, `SessionEvent`, `SyncStatus`, `SensorStatus`, `AthleteStatus`.

### 3.2. Реалізація машини станів `TrainingSession` і доменних інваріантів
У класі [TrainingSession.java](src/main/java/ua/ztu/mapz/tempometrics/domain/TrainingSession.java) реалізовано всі стани та переходи `T1`–`T16`, внутрішній перехід `I1` (`updateSensorStatus()` без виклику `entry`/`exit`), глибоку історію `H*` при `pause()`/`resume()`, охоронні умови `[team != null && testType != ""]` (T4) та `[attempts < 3]` (T8), а також лічильники входів/виходів `measuringEntryCount` і `measuringExitCount`.

У класі [Result.java](src/main/java/ua/ztu/mapz/tempometrics/domain/Result.java) та `TrainingSession.recalculateIsBest()` забезпечено інваріанти з Z / VDM-SL / Alloy 6: `fullTime > 0`, `gates.size() <= 8`, `attempts <= 3` та унікальність `isBest = true` на гравця в межах сесії.

### 3.3. Автоматизовані тести JUnit 5 та веб-прототипу
У [TrainingSessionStateMachineTest.java](src/test/java/ua/ztu/mapz/tempometrics/domain/TrainingSessionStateMachineTest.java) реалізовано всі **14 тест-кейсів `ТК-01`–`ТК-14`** із [lab10_test_cases.csv](models/lab10_test_cases.csv) з анотаціями `@DisplayName("ТК-NN …")` та параметризований тест `@ParameterizedTest` для 6 прихованих шляхів таблиці «стан × подія». У [TempoMetricsInvariantsTest.java](src/test/java/ua/ztu/mapz/tempometrics/domain/TempoMetricsInvariantsTest.java) реалізовано 4 тести інваріантів і взаємодії класів.

Локально виконано синтаксичну перевірку всіх вихідних файлів `src/main/java` за допомогою `javac` (код виходу `0`), а також прогін автотестів веб-прототипу `node --test tests/uc.test.mjs` (**11/11 пройдено**). Повний прогін `mvn verify` (JUnit 5 + звіт покриття JaCoCo `target/site/jacoco/jacoco.csv`) налаштовано в етапі `test` конвеєра [.gitlab-ci.yml](../.gitlab-ci.yml) у середовищі `maven:3.9-eclipse-temurin-21`.

### 3.4. Контейнеризація Docker та конвеєр GitLab CI/CD
Для мінімального серверного застосунку [TempoMetricsApp.java](src/main/java/ua/ztu/mapz/tempometrics/app/TempoMetricsApp.java) (`GET /health`, `POST /sessions/{id}/{event}`, `GET /sessions/{id}`) із журналом переходів у PostgreSQL ([JdbcSessionEventLog.java](src/main/java/ua/ztu/mapz/tempometrics/app/JdbcSessionEventLog.java)) створено багатоетапний [Dockerfile](Dockerfile) та [docker-compose.yml](docker-compose.yml) (сервіси `app` і `db`). Конвеєр [.gitlab-ci.yml](../.gitlab-ci.yml) містить етапи `build`, `test` (звіт JUnit XML + відсоток покриття JaCoCo) та `deploy_review` (димовий тест `POST /sessions/s1/SCHEDULE` → `SCHEDULED`).

Файл: [lab11_deployment.puml](lab11_deployment.puml)

```plantuml
@startuml
title Tempo Metrics — Deployment Pipeline (Lab 11: Java 21 + PostgreSQL + Prototype)
left to right direction
skinparam componentStyle uml2

node "Developer Workstation" as PC {
  artifact "lab11/models/*.puml, .als, .bpmn, .csv" as Models
  artifact "lab11/src/ (Java 21 + JUnit 5)" as JavaSrc
  artifact "lab11/prototype/ (Web Demo)" as WebDemo
}

node "GitLab (git.ztu.edu.ua)" as GitLab {
  artifact ".gitlab-ci.yml\nbuild -> test (JUnit + JaCoCo) -> deploy_review" as CI
}

node "Docker Compose Host" as DockerHost {
  node "app container (eclipse-temurin:21-jre-alpine)" as AppCont {
    artifact "tempo-metrics.jar\nGET /health, POST /sessions/{id}/{event}" as Jar
  }
  node "db container (postgres:16-alpine)" as DbCont {
    database "tempometrics DB\nsession_events" as PgDb
  }
}

PC --> GitLab : git push
GitLab --> DockerHost : docker compose up -d --build
Jar --> PgDb : JDBC (TCP 5432)
@enduml
```

## 4. Таблиця простежуваності «модель → код → тест → конвеєр»

| Елемент моделі (Лаб. 1–10) | Реалізація в Java (`src/main/java/...`) | Автотест JUnit 5 (`src/test/java/...`) | Завдання CI |
|---|---|---|---|
| `User`, `Coach`, `Athlete`, `Team`, `Player` (Лаб. 2) | `User`, `Coach`, `Athlete`, `Team`, `Player` | `TempoMetricsInvariantsTest.domainClassesCollaboration` | `test` |
| `BluetoothSensor`, `Syncable`, `LocalStore`, `SyncManager` (Лаб. 2) | `BluetoothSensor`, `Syncable`, `LocalStore`, `SyncManager` | `tk02OfflineSyncQueueAndRestore`, `domainClassesCollaboration` | `test` |
| Повний цикл `T1, T2, T4, T6, T7, T9, T15, T16` (Лаб. 5, 10) | `TrainingSession.schedule()`, `start()`, `onSensorReady()`, `recordResult()`, `confirmResults()`, `confirmSync()`, `archive()` | `TrainingSessionStateMachineTest.tk01FullHappyPath` (`ТК-01`) | `test` |
| Офлайн-черга `T11, T12, T15` (Лаб. 5, 10) | `TrainingSession.onSyncTimeout()`, `onConnectionRestored()` | `TrainingSessionStateMachineTest.tk02OfflineSyncQueueAndRestore` (`ТК-02`) | `test` |
| Глибока історія `H*`: `T13, T14` (Лаб. 5, 10) | `TrainingSession.pause()`, `resume()`, `historyState` | `TrainingSessionStateMachineTest.tk03PauseAndResumeViaDeepHistory` (`ТК-03`) | `test` |
| Скасування `T3`, `T5` (Лаб. 5, 10) | `TrainingSession.cancel()` | `tk04CancelScheduledSession` (`ТК-04`), `tk13CancelDraft` (`ТК-13`) | `test` |
| Повтор забігу `T8` і межа `attempts = 3` (`T10`) (Лаб. 5, 10) | `TrainingSession.rejectMeasurement()`, `cancelWithoutResults()` | `tk05RetryAfterRejectedMeasurement` (`ТК-05`), `tk06...` (`ТК-06`), `tk07...` (`ТК-07`) | `test` |
| Охоронна умова `T4` без команди (Лаб. 5, 10) | `TrainingSession.start()` перевірка `teamId` | `TrainingSessionStateMachineTest.tk08StartWithoutTeamRejected` (`ТК-08`) | `test` |
| Внутрішній перехід `I1` без `entry`/`exit` (Лаб. 5, 10) | `TrainingSession.updateSensorStatus()` | `TrainingSessionStateMachineTest.tk09InternalTransitionDoesNotTriggerEntryExit` (`ТК-09`) | `test` |
| Приховані шляхи (Лаб. 10) | `TrainingSession.requireState()` / `TransitionRejectedException` | `tk10`–`tk12`, `tk14`, `hiddenPathsRejected` (`@ParameterizedTest`) | `test` |
| Інваріант `fullTime > 0`, `gates <= 8` (Лаб. 7, 8) | `Result.recordMeasurement()`, `Result.validate()` | `TempoMetricsInvariantsTest.invariantFullTimePositiveAndMaxGates` | `test` |
| Інваріант унікальності `isBest` (Лаб. 7, 8) | `TrainingSession.recalculateIsBest()` | `TempoMetricsInvariantsTest.invariantUniqueIsBestOnTie` | `test` |
| Інваріант `Completed => SYNCED` (Лаб. 7, 8) | `TrainingSession.confirmSync()` | `TempoMetricsInvariantsTest.invariantCompletedMeansAllSynced` | `test` |
| Контейнери `app` + `db` (Лаб. 9, 11) | `TempoMetricsApp`, `JdbcSessionEventLog`, `Dockerfile`, `docker-compose.yml` | Димовий тест `/health` і `POST /sessions/s1/SCHEDULE` | `deploy_review` |

## 5. Протокол використання ШІ

| № | Запит до ШІ | Отриманий результат | Що перевірено, змінено чи відкинуто вручну |
|---|---|---|---|
| 1 | Генерація каркаса Java 21 класів за `lab02_classes.puml` і `lab05_training_session_state.puml` | Класи пакета `domain` і `TrainingSession` | Вручну додано лічильники `measuringEntryCount`/`measuringExitCount` для перевірки `ТК-01`, `ТК-03` та `ТК-09` (відсутність `entry`/`exit` при `I1`). |
| 2 | Перетворення `lab10_test_cases.csv` на JUnit 5 тести | Клас `TrainingSessionStateMachineTest` | Перевірено, що всі `ТК-01`–`ТК-14` мають точні `@DisplayName`, додано `@ParameterizedTest` для прихованих шляхів. |
| 3 | Налаштування `pom.xml`, `Dockerfile`, `docker-compose.yml`, `.gitlab-ci.yml` | Конфігурація Maven + JaCoCo + Docker | Прибрано сторонній шаблон `delivery/` з репозиторію; адаптовано димовий тест у `.gitlab-ci.yml` під `POST /sessions/s1/SCHEDULE`. |
| 4 | Реалізація веб-прототипу `prototype/` у дизайн-системі `C:\Dev\my-app` | Статичний веб-прототип (`UC1`–`UC12`) | Виправлено дублювання `is_best` при однаковому часі, додано перевірку `fullTime > 0` та прогін `11/11` у `node --test`. |

## 6. Висновки
Доменну модель і машину станів `TrainingSession` системи **Tempo Metrics** повністю виведено з вихідних моделей у [models/](models/) на Java 21, покрито всіма 14 тест-кейсами `ТК-01`–`ТК-14`, параметризованим тестом прихованих шляхів та 4 тестами інваріантів JUnit 5 із підключеним звітом покриття JaCoCo. Налаштовано багатоетапний `Dockerfile`, `docker-compose.yml` (`app` + PostgreSQL) та конвеєр [.gitlab-ci.yml](../.gitlab-ci.yml), а з репозиторію прибрано сторонні матеріали.
