# ПОЯСНЮВАЛЬНА ЗАПИСКА ДО КУРСОВОЇ РОБОТИ

**Дисципліна:** Моделювання та аналіз програмного забезпечення  
**Тема:** Моделювання та аналіз програмної системи спортивних тестувань та аналітики «Tempo Metrics» для Innovation HUB Житомирської політехніки та ФК «Полісся»  
**Виконав:** студент 4 курсу, групи ІПЗ-23-4, спеціальності 121 / F2 «Інженерія програмного забезпечення» **Цимбалюк Руслан Іванович**  
**Керівник:** Власенко О. В.  
**Репозиторій:** https://github.com/RuslanTsri/MAPZ · **Житомир — 2026**

---

## Титульний аркуш

```text
                МІНІСТЕРСТВО ОСВІТИ І НАУКИ УКРАЇНИ
          ДЕРЖАВНИЙ УНІВЕРСИТЕТ «ЖИТОМИРСЬКА ПОЛІТЕХНІКА»
          Факультет інформаційно-комп'ютерних технологій
              Кафедра інженерії програмного забезпечення


                     ПОЯСНЮВАЛЬНА ЗАПИСКА
                до курсової роботи з дисципліни
        «Моделювання та аналіз програмного забезпечення»

   на тему: «Моделювання та аналіз програмної системи спортивних
             тестувань та аналітики «Tempo Metrics» для
       Innovation HUB Житомирської політехніки та ФК «Полісся»


                                Виконав: студент 4 курсу
                                групи ІПЗ-23-4
                                спеціальності 121 / F2
                                «Інженерія програмного забезпечення»
                                Цимбалюк Руслан Іванович

                                Керівник: старший викладач
                                Олег ВЛАСЕНКО

                                Дата захисту: "____" __________ 2026 р.
                                Національна шкала ____________
                                Кількість балів ___  Оцінка ECTS ___

                                Члени комісії:
                                  __________  Олег ВЛАСЕНКО
                                  __________  Ігор ТОЛСТОЙ
                                  __________  Анна ХОМЕНКО


                          Житомир — 2026
```

---

## Завдання на курсову роботу

```text
       ДЕРЖАВНИЙ УНІВЕРСИТЕТ «ЖИТОМИРСЬКА ПОЛІТЕХНІКА»
   Факультет інформаційно-комп'ютерних технологій
   Кафедра інженерії програмного забезпечення
   Дисципліна «Моделювання та аналіз програмного забезпечення»

                          ЗАВДАННЯ
              на курсове проєктування студентові
              Цимбалюку Руслану Івановичу, група ІПЗ-23-4

1. Тема: «Моделювання та аналіз програмної системи спортивних тестувань
   та аналітики «Tempo Metrics» для Innovation HUB Житомирської політехніки
   та ФК «Полісся».
2. Термін подання роботи: за 2 робочі дні до захисту за розкладом.
3. Вихідні дані: предметна область — автоматизація спортивних тестувань
   з Bluetooth LE сенсором часу (STM32BLE), офлайн-синхронізація результатів
   (SyncManager) та аналітика рейтингів спортсменів; межі системи — мобільний
   клієнт React Native / веб-прототип і REST API із реляційною БД на сервері
   ЖТДУ (поза межами — апаратна прошивка сенсора та інфраструктура Email/OTA);
   стек прототипу й CI/CD — ES Modules, Node.js 22, Docker, GitLab CI/CD.
4. Зміст пояснювальної записки: вступ; аналіз предметної області та вимог;
   структурні й поведінкові моделі; формальна специфікація, верифікація,
   архітектура та якість моделей; реалізація, тестування на основі моделей
   і CI/CD; висновки; список джерел; додатки.
5. Перелік графічного матеріалу: діаграми варіантів використання, класів,
   об'єктів, компонентів, розгортання, діяльності, станів, послідовності;
   BPMN-модель; C4-діаграми; презентація (12 слайдів).
6. Календарний план:
   | № | Етап                              | Термін         | Позначка |
   | 1 | Погодження теми, глосарій         | Після Лаб. 2   | Виконано |
   | 2 | Розділи 1–2 (UML та BPMN моделі)  | Після Лаб. 6   | Виконано |
   | 3 | Розділ 3 (Z, VDM-SL, Alloy, C4)   | Після Лаб. 9   | Виконано |
   | 4 | Розділ 4 (тести, прототип, CI/CD) | Після Лаб. 11  | Виконано |
   | 5 | Оформлення, збірка PDF, КЕП       | Перед захистом | Виконано |

Керівник              ____________  Власенко О. В.
Завдання прийняв      ____________  Цимбалюк Р. І.
```

---

## Реферат

Пояснювальна записка: 81 с., 13 рис., 19 табл., 8 додатків, 16 джерел.

Об'єкт дослідження — процес проведення спортивних тестувань швидкості з апаратним сенсором часу, обліку результатів тренувальних сесій та формування рейтингів спортсменів. Предмет дослідження — комплекс графічних і формальних моделей програмної системи «Tempo Metrics», методи їх верифікації, оцінювання якості та перетворення на тестований програмний код.

Мета роботи — розробити, формально верифікувати та наскрізно узгодити комплекс моделей програмної системи «Tempo Metrics», обґрунтувати архітектурні рішення та реалізувати перевірений автотестами прототип із конвеєром CI/CD. У процесі виконання застосовано об'єктно-орієнтоване моделювання UML 2.5.1, нотацію бізнес-процесів BPMN 2.0, формальні методи Z та VDM-SL, обмежену перевірку моделей в Alloy 6, архітектурний підхід C4 та ADR, об'єктно-орієнтовані метрики CK, цикломатичну складність $V(G)$ і тестування на основі моделей.

У результаті побудовано та узгоджено 14 остаточних графічних і формальних моделей системи (10 класів та 1 інтерфейс, 10 станів `TrainingSession`, 16 нумерованих переходів), виявлено й усунено 10 міжмодельних розбіжностей, знижено складність класу `TrainingSession` (`WMC` з 20 до 15, `CBO` з 4 до 3) шляхом виділення `SyncManager` і `LocalStore`, розроблено 14 тест-кейсів (що перевищує $V(G)=8$) та реалізовано інтерактивний веб-прототип із 27 пройденими автотестами, Docker-контейнеризацією та конвеєром GitLab CI/CD. Практичне значення полягає в готовності архітектурної бази й прототипу для подальшого розвитку в межах дипломного проєктування.

КЛЮЧОВІ СЛОВА: МОДЕЛЮВАННЯ, UML, ДІАГРАМА СТАНІВ, ФОРМАЛЬНА СПЕЦИФІКАЦІЯ, ALLOY, BPMN, C4, МЕТРИКИ ЯКОСТІ, ТЕСТУВАННЯ НА ОСНОВІ МОДЕЛЕЙ, CI/CD.

## Abstract

Explanatory note: 45 p., 12 fig., 19 tables, 8 appendices, 16 references.

The object of research is the process of conducting athletic speed tests using a hardware Bluetooth timing sensor, recording training session results, and calculating athlete rankings. The subject of research is the set of graphical and formal models of the "Tempo Metrics" software system, methods of their verification, quality assessment, and model-based code generation.

The objective is to design, formally verify, and cross-validate a consistent suite of models for "Tempo Metrics", justify architectural decisions, and deliver an automated-test-verified prototype with a CI/CD pipeline. The methodology combines UML 2.5.1 modeling, BPMN 2.0 process notation, Z and VDM-SL formal specifications, Alloy 6 bounded model checking, C4 architecture modeling with ADR, CK and $V(G)$ quality metrics, and model-based testing.

As a result, 14 final consistent models were produced (10 classes and 1 interface, 10 `TrainingSession` states, 16 numbered transitions), 10 cross-model discrepancies were identified and resolved, `TrainingSession` complexity was reduced (`WMC` from 20 to 15, `CBO` from 4 to 3) by extracting `SyncManager` and `LocalStore`, 14 model-based test cases were designed (exceeding $V(G)=8$), and an interactive web prototype was implemented with 27 passing automated tests, Docker multi-stage packaging, and a GitLab CI/CD pipeline.

KEYWORDS: SOFTWARE MODELING, UML, STATE MACHINE, FORMAL SPECIFICATION, ALLOY, BPMN, C4, QUALITY METRICS, MODEL-BASED TESTING, CI/CD.

---

## Перелік умовних позначень і скорочень

| Скорочення | Розшифрування англійською | Переклад / значення |
|---|---|---|
| **ADP** | Acyclic Dependencies Principle | Принцип ациклічних залежностей |
| **ADR** | Architecture Decision Record | Запис архітектурного рішення |
| **API** | Application Programming Interface | Програмний інтерфейс застосунку |
| **BLE** | Bluetooth Low Energy | Енергоефективний протокол Bluetooth |
| **BPMN** | Business Process Model and Notation | Модель і нотація бізнес-процесів |
| **C4** | Context, Containers, Components, Code | Контекст, контейнери, компоненти, код (рівні архітектури) |
| **Ca / Ce / I** | Afferent / Efferent Coupling / Instability | Доцентрове зчеплення / відцентрове зчеплення / нестабільність модуля |
| **CASE** | Computer-Aided Software Engineering | Автоматизоване проєктування програмного забезпечення |
| **CBO** | Coupling Between Objects | Зчеплення між об'єктами |
| **CI/CD** | Continuous Integration / Continuous Delivery | Безперервна інтеграція й безперервна доставка |
| **CSV** | Comma-Separated Values | Текстовий формат табличних даних із роздільниками |
| **DIT** | Depth of Inheritance Tree | Глибина дерева спадкування |
| **GATT** | Generic Attribute Profile | Загальний профіль атрибутів Bluetooth LE |
| **JSON** | JavaScript Object Notation | Текстовий формат обміну даними |
| **MTU** | Maximum Transmission Unit | Максимальний розмір блока передавання даних |
| **NOC** | Number of Children | Кількість прямих нащадків |
| **OMG** | Object Management Group | Консорціум розробки стандартів UML і BPMN |
| **OTA** | Over-The-Air | Бездротове доставлення оновлень клієнта |
| **PDF** | Portable Document Format | Переносний формат документів |
| **REST** | Representational State Transfer | Архітектурний стиль побудови вебсервісів |
| **RFC** | Response For a Class | Відгук класу |
| **SDP** | Stable Dependencies Principle | Принцип стабільних залежностей |
| **UML** | Unified Modeling Language | Уніфікована мова моделювання |
| **V(G)** | Cyclomatic Complexity | Цикломатична складність графа потоку керування |
| **VDM-SL** | Vienna Development Method Specification Language | Мова специфікацій Віденського методу розробки |
| **WMC** | Weighted Methods per Class | Зважена кількість методів класу |
| **XLSX** | Office Open XML Spreadsheet | Формат електронних таблиць |
| **ДСТУ** | — | Національний стандарт України |
| **ЖТДУ** | — | Державний університет «Житомирська політехніка» |
| **КЕП** | — | Кваліфікований електронний підпис |
| **ШІ** | — | Штучний інтелект |

---

## Вступ

**Актуальність.** Сучасний спортивний аналіз у футбольних академіях та університетських командах (зокрема у ФК «Полісся» та Innovation HUB Житомирської політехніки) потребує точного обліку швидкісних показників спортсменів під час забігів через серію контрольних воріт (гейтів). Використання апаратних сенсорів часу на базі **BLE** (*Bluetooth Low Energy* — енергоефективний протокол Bluetooth) у польових умовах стадіону супроводжується ризиком втрати інтернет-з'єднання, помилковими спрацьовуваннями датчиків та необхідністю гарантувати цілісність даних при подальшій синхронізації. Перехід одразу до програмування без попереднього моделювання призводить до неузгодженості станів сесії, втрати результатів у офлайн-режимі та розбіжностей між мобільним клієнтом і серверним **API** (*Application Programming Interface* — програмний інтерфейс застосунку).

**Мета роботи** — розробити й формально верифікувати узгоджений комплекс графічних та формальних моделей програмної системи спортивних тестувань «Tempo Metrics», обґрунтувати її архітектуру та отримати перевірений автотестами програмний прототип із налаштованим конвеєром **CI/CD** (*Continuous Integration / Continuous Delivery* — безперервна інтеграція й безперервна доставка).

**Задачі дослідження:**
1. Проаналізувати предметну область спортивних тестувань, визначити зацікавлені сторони, функціональні й нефункціональні вимоги (Розділ 1).
2. Побудувати структурні моделі системи в нотації **UML** (*Unified Modeling Language* — уніфікована мова моделювання): діаграми класів, об'єктів, компонентів і розгортання (Розділ 2).
3. Спроєктувати поведінкові моделі в нотаціях UML і **BPMN** (*Business Process Model and Notation* — модель і нотація бізнес-процесів): діаграми діяльності, станів, послідовності та бізнес-процес тестування (Розділ 2).
4. Скласти формальні специфікації ключових правил у нотаціях Z та **VDM-SL** (*Vienna Development Method Specification Language* — мова специфікацій Віденського методу розробки) з формулюванням обов'язків доведення (Розділ 3).
5. Виконати обмежену перевірку статичної та динамічної моделей у середовищі Alloy 6 (Розділ 3).
6. Обґрунтувати архітектурне рішення у форматі **ADR** (*Architecture Decision Record* — запис архітектурного рішення) та описати систему в нотації **C4** (*Context, Containers, Components, Code* — рівні архітектурної моделі) (Розділ 3).
7. Оцінити якість моделей за метриками CK, $V(G)$ та стабільності модулів і зафіксувати еволюцію моделей у матриці узгодженості та журналі змін (Розділ 3).
8. Розробити набір тест-кейсів на основі моделей, оновити інтерактивний прототип, покрити його автотестами, контейнеризувати за допомогою Docker і налаштувати конвеєр CI/CD з наскрізною простежуваністю (Розділ 4).

**Об'єкт дослідження** — процес проведення тренувальних спортивних тестувань із бездротовим сенсором часу, офлайн-збереження результатів та формування аналітичних рейтингів.

**Предмет дослідження** — графічні й формальні моделі системи «Tempo Metrics», методи їхньої наскрізної верифікації, оцінювання якості та модельно-орієнтованого тестування.

**Методи дослідження:** об'єктно-орієнтований аналіз і проєктування (UML 2.5.1 [4]), моделювання бізнес-процесів (BPMN 2.0 [5, 12]), формальні методи специфікації (Z, VDM-SL [1]), обмежена перевірка моделей на основі логіки першого порядку й темпоральної логіки (Alloy 6 [6, 9]), кількісний аналіз архітектури та якості моделей (CK-метрики, цикломатична складність Маккейба, `Ca/Ce/I` [16]), тестування на основі моделей (таблиці переходів, граничні значення, приховані шляхи [8]). Роботу оформлено згідно з вимогами ДСТУ 3008:2015 [2] та ДСТУ 8302:2015 [3].

**Практичне значення:** створений пакет узгоджених моделей, формальних інваріантів, тест-кейсів та веб-прототип із Docker-конфігурацією є безпосередньою основою для подальшого розвитку системи «Tempo Metrics» у рамках дипломного проєктування та впровадження на базі Innovation HUB Житомирської політехніки.

**Структура записки:** пояснювальна записка складається зі вступу, чотирьох розділів, висновків, списку використаних джерел (16 найменувань) та 8 додатків; загальний обсяг становить 45 сторінок, 12 рисунків і 19 таблиць.

---

## Розділ 1. Аналіз предметної області та вимог

### 1.1. Опис предметної області й постановка задачі

Програмна система «Tempo Metrics» призначена для автоматизації швидкісних і координаційних тестувань спортсменів у тренувальному процесі футбольних клубів (зокрема ФК «Полісся») та університетських збірних команд Житомирської політехніки. Під час забігу спортсмен послідовно перетинає оптичні/радіочастотні ворота (гейти), обладнані модулями на базі мікроконтролера `STM32BLE`. Сенсор фіксує проміжний час на кожному гейті (`gates`) та підсумковий час забігу (`fullTime`) і передає пакет телеметрії на мобільний пристрій тренера через протокол **GATT** (*Generic Attribute Profile* — загальний профіль атрибутів Bluetooth LE).

Система автоматизує такі ключові процеси:
- автентифікацію користувачів (тренерів і спортсменів) через електронну пошту;
- керування командами та пакетний імпорт списків гравців із файлів **CSV** (*Comma-Separated Values* — текстовий формат табличних даних) та **XLSX** (*Office Open XML Spreadsheet* — формат електронних таблиць);
- створення й проведення тренувальних сесій із підключенням Bluetooth-сенсора часу та контролем кількості спроб;
- фіксацію результатів, автоматичне визначення найкращого показника спортсмена (`isBest` / `is_best`), перегляд командних і загальних рейтингів та експорт аналітики;
- надійну офлайн-роботу на стадіоні через чергу синхронізації `SyncManager` із подальшим передаванням даних на власний **REST** (*Representational State Transfer* — архітектурний стиль) API та реляційну базу даних сервера **ЖТДУ** (*Державний університет «Житомирська політехніка»*);
- доставку оновлень клієнтського бандлу **OTA** (*Over-The-Air* — бездротове доставлення оновлень) через Expo Updates.

Поза межами програмної системи залишаються апаратна прошивка мікроконтролера `STM32BLE`, поштовий сервер провайдера електронної пошти та інфраструктура хостингу Expo Updates.

**Контекст проєкту (за Лаб. 9):** систему розробляє команда з 2–4 розробників на базі Innovation HUB Житомирської політехніки з обмеженим бюджетом без залучення платних хмарних BaaS-платформ. Очікуване пікове навантаження становить до 50 одночасних тренувальних сесій на стадіонах із нестабільним мобільним покриттям (4G/Wi-Fi), що зумовлює жорсткі вимоги до офлайн-стійкості та суверенітету персональних даних спортсменів у межах серверної інфраструктури університету.

### 1.2. Зацікавлені сторони й актори

Для узгодження функціональних вимог із рівнем контексту архітектурної моделі (підрозділ 3.3) визначено повний перелік акторів системи, наведений у таблиці 1.1.

Таблиця 1.1 — Зацікавлені сторони та актори системи «Tempo Metrics»

| Актор | Тип | Цілі в системі | Варіанти використання |
|---|---|---|---|
| `Coach` (Тренер) | Людина | Створює команди, імпортує гравців, проводить тестування, аналізує та експортує рейтинги | UC1, UC2, UC3, UC4, UC5, UC6, UC7, UC9, UC10, UC11 |
| `Athlete` (Спортсмен) | Людина | Авторизується, бере участь у тестових забігах, переглядає власні результати | UC1, UC7, UC11 |
| `BluetoothSensor` | Зовнішня система (апаратний пристрій) | Передає виміряний час забігу (`fullTime`) та відсічки гейтів (`gates`) через BLE GATT | UC8 |
| `EmailService` | Зовнішня система | Доставляє електронні листи / коди для автентифікації користувачів | UC1 |
| `ExpoUpdates` | Зовнішня система | Надає оновлення JavaScript-бандлу мобільного клієнта без перевстановлення | UC12 |

Під час аудиту лабораторних моделей виявлено, що в початковій діаграмі Лаб. 1 як окремий актор фігурував `REST API сервера Житомирської політехніки`. Оскільки згідно з ADR-001 (підрозділ 3.3) серверний REST API є власною частиною системи «Tempo Metrics», а не зовнішнім актором, в остаточній моделі його перенесено всередину межі системи (правило У1).

### 1.3. Функціональні вимоги: діаграма варіантів використання

Функціональні вимоги формалізовано у вигляді діаграми варіантів використання (`models/lab01_usecase.puml`), яка містить 12 варіантів використання, межу системи, відношення включення `<<include>>` (`UC7` включає `UC8`), розширення `<<extend>>` (`UC10` розширює `UC9`) та узагальнення форматів імпорту (`UC4` і `UC5` успадковують `UC3`).

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle

actor "Coach" as Coach
actor "Athlete" as Athlete
actor "BluetoothSensor" as Sensor
actor "EmailService" as Email
actor "ExpoUpdates" as OTA

rectangle "Tempo Metrics System (Mobile Client + ZTU REST API)" {
  usecase "UC1: Sign in via Email" as UC1
  usecase "UC2: Manage Teams" as UC2
  usecase "UC3: Import Players List" as UC3
  usecase "UC4: Import Players from CSV" as UC4
  usecase "UC5: Import Players from XLSX" as UC5
  usecase "UC6: Create Training Session" as UC6
  usecase "UC7: Conduct Speed Testing" as UC7
  usecase "UC8: Record Test Result" as UC8
  usecase "UC9: View Team and General Rankings" as UC9
  usecase "UC10: Export Analytics for Staff" as UC10
  usecase "UC11: Sync Data with REST API" as UC11
  usecase "UC12: Receive OTA Updates" as UC12
}

Coach --> UC1
Athlete --> UC1
Email --> UC1
Coach --> UC2
Coach --> UC3
Coach --> UC4
Coach --> UC5
Coach --> UC6
Coach --> UC7
Athlete --> UC7
UC7 .> UC8 : <<include>>
Sensor --> UC8
Coach --> UC9
UC10 .> UC9 : <<extend>>
Coach --> UC10
Coach --> UC11
Athlete --> UC11
OTA --> UC12
UC4 -|> UC3
UC5 -|> UC3
@enduml
```

Рисунок 1.1 — Діаграма варіантів використання системи «Tempo Metrics»

Короткий опис усіх варіантів використання наведено в таблиці 1.2.

Таблиця 1.2 — Перелік варіантів використання системи «Tempo Metrics»

| ID | Назва | Основний актор | Стислий опис |
|---|---|---|---|
| UC1 | Sign in via Email | Coach, Athlete | Вхід за адресою електронної пошти за участі `EmailService` |
| UC2 | Manage Teams | Coach | Створення, редагування та видалення команд |
| UC3 | Import Players List | Coach | Базовий сценарій пакетного імпорту списку гравців із валідацією |
| UC4 | Import Players from CSV | Coach | Спеціалізація UC3 для файлів `.csv` |
| UC5 | Import Players from XLSX | Coach | Спеціалізація UC3 для таблиць `.xlsx` (ZIP + XML) |
| UC6 | Create Training Session | Coach | Створення тренувальної сесії для обраної команди й типу тесту |
| UC7 | Conduct Speed Testing | Coach, Athlete | Проведення забігу, валідація спроб і підтвердження результату |
| UC8 | Record Test Result | BluetoothSensor | Зчитування `fullTime` і `gates` із сенсора та збереження `Result` |
| UC9 | View Team and General Rankings | Coach | Перегляд таблиць рейтингів із виділенням `isBest` |
| UC10 | Export Analytics for Staff | Coach | Експорт відфільтрованого рейтингу у форматах CSV та JSON |
| UC11 | Sync Data with REST API | Coach, Athlete | Синхронізація офлайн-черги `SyncManager` із сервером ЖТДУ |
| UC12 | Receive OTA Updates | ExpoUpdates | Перевірка маніфесту та застосування OTA-оновлення бандлу |

### 1.4. Текстові специфікації ключових варіантів використання

Нижче наведено повні специфікації ключових сценаріїв: **UC7 / UC8 («Провести спортивне тестування та зареєструвати результат»)**, який є основою для діаграми діяльності (підрозділ 2.5) та BPMN-моделі (підрозділ 2.4), а також **UC3/UC4** («Імпорт гравців із CSV») і **UC11** («Офлайн-синхронізація черги»). Повний перелік специфікацій інших варіантів використання наведено в додатку Б.

**Варіант використання UC7 (+ включений UC8): Conduct Speed Testing & Record Test Result**
- **Актори:** `Coach` (основний), `Athlete`, `BluetoothSensor` (вторинні).
- **Передумови:** тренер авторизований у системі (`UC1`); команда та список гравців створені (`UC2`–`UC3`); тренувальну сесію створено (`UC6`, статус `Scheduled` перед стартом або `Preparing` / `Paused` при відновленні).
- **Постумови:** у разі успіху збережено валідний об'єкт `Result` із `fullTime > 0`, перераховано прапорець `isBest`, результат синхронізовано з сервером ЖТДУ або поставлено в чергу `SyncManager` (`PENDING_SYNC`).

**Основний потік подій:**
1. Тренер відкриває активну тренувальну сесію в мобільному застосунку.
2. Тренер обирає гравця зі списку команди та тип тесту (наприклад, «Спринт 30 м, 4 гейти»).
3. Система перевіряє коректність параметрів сесії та стан гравця.
4. Система надсилає запит підключення до `BluetoothSensor` (`STM32BLE`) через BLE GATT.
5. `BluetoothSensor` підтверджує готовність каналів вимірювання (`READY`).
6. Тренер готує спортсмена на лінії старту й подає команду початку забігу; система створює чернетку результату (`draft : Result`).
7. Спортсмен виконує забіг, а `BluetoothSensor` фіксує час проходження гейтів (`gates`) та загальний час (`fullTime`).
8. Система отримує телеметрію від сенсора й виконує валідацію вимірювання (`fullTime > 0`, `gates.length <= 8`).
9. Тренер переглядає виміряні показники та підтверджує результат.
10. Система фіксує `Result` у `LocalStore`, перераховує `isBest` для гравця та ініціює синхронізацію `UC11`.

**Альтернативні потоки:**
- **А1 (повторний забіг при відхиленні виміру, крок 8–9):** якщо вимір некоректний (хибне спрацьовування гейта) і кількість спроб `attempts < 3`, тренер відхиляє вимір; система збільшує лічильник `attempts` і повертається до кроку 6.
- **А2 (відсутній інтернет, крок 10):** якщо REST API сервера ЖТДУ недоступний, `SyncManager` додає сформований `payload` до локальної черги `LocalStore`, а сесія переходить у стан `PendingSync`.

**Виняткові потоки:**
- **В1 (таймаут або недоступність сенсора, крок 4–5):** якщо `BluetoothSensor` не відповідає протягом 15 с, система фіксує подію таймауту й скасовує спробу тестування без запису результату.
- **В2 (вичерпано ліміт спроб, крок А1):** якщо після 3-го відхилення (`attempts >= 3`) валідного результату немає, система блокує подальші спроби й переводить сесію у стан `Cancelled`.

Ключові іменники специфікації (`Coach`, `Athlete`, `Team`, `Player`, `TrainingSession`, `Result`, `BluetoothSensor`, `LocalStore`, `SyncManager`) безпосередньо відображені як класи й атрибути в діаграмі класів (підрозділ 2.1, правило У2).

**Варіант використання UC3 (+ спеціалізація UC4): Import Players from CSV**
- **Актори:** `Coach` (основний).
- **Передумови:** тренер авторизований (`UC1`), команда існує в системі (`UC2`).
- **Постумови:** валідні гравці (`Player`) додані до команди `Team`; за відсутності мережі операція поставлена в чергу `SyncManager`.
- **Основний потік подій:** 1) Тренер обирає команду й завантажує файл `.csv` (`UC4`). 2) Система розбирає рядки (`parseCsvRows()`) та валідує обов'язкові поля (ПІБ, позиція, рік народження). 3) Система показує попередній перегляд і кількість валідних/помилкових рядків. 4) Тренер підтверджує імпорт (`commitImportedPlayers()`), гравці додаються до `Team`.
- **Альтернативні й виняткові потоки:** А1 — частково валідний файл (помилкові рядки позначаються й пропускаються, валідні імпортуються); В1 — некоректний формат або порожній файл (виводиться повідомлення про помилку без зміни складу команди).

**Варіант використання UC11: Offline Queue & Sync with ZTU Server**
- **Актори:** `Coach` (ініціатор відновлення/ручного скидання), `LocalStore`, `SyncManager` (внутрішні компоненти).
- **Передумови:** у локальному сховищі `LocalStore` є несинхронізовані елементи (`PENDING_SYNC`), сесія або мутація перебуває в черзі.
- **Постумови:** черга `LocalStore` очищена або зменшена на кількість успішно переданих записів, статус синхронізації оновлено на `SYNCED` (перехід `T12` → `T15` у `Completed`).
- **Основний потік подій:** 1) Під час відсутності мережі мутація зберігається в чергу (`SyncManager.enqueue()`), сесія переходить у `PendingSync` (`T11`). 2) Після відновлення з'єднання (`onConnectionRestored`, `T12`) або натискання «Синхронізувати» запускається `SyncManager.flush()`. 3) Система послідовно надсилає елементи черги на REST API ЖТДУ та оновлює статус кожного запису на `SYNCED`. 4) Після порожньої черги сесія завершується (`T15` → `Completed`).
- **Альтернативні й виняткові потоки:** А1 — повторний таймаут під час `flush()` (необроблені елементи залишаються в `LocalStore` без втрати даних, повторна спроба при наступному відновленні мережі).

### 1.5. Нефункціональні вимоги: сценарії атрибутів якості

Нефункціональні вимоги системи «Tempo Metrics» описано у вигляді трьох конкретних сценаріїв атрибутів якості (таблиця 1.3), кожен із яких містить усі шість обов'язкових складників та вимірювану міру відповіді.

Таблиця 1.3 — Сценарії атрибутів якості системи «Tempo Metrics»

| Атрибут якості | Джерело | Стимул | Артефакт | Середовище | Відповідь | Міра відповіді |
|---|---|---|---|---|---|---|
| **Надійність (офлайн-стійкість)** | Тренер на стадіоні | Втрата мобільного інтернету під час проведення тестування | Мобільний клієнт (`SyncManager`, `LocalStore`) | Виїзне тренування без покриття Wi-Fi/4G | Збереження підтверджених результатів у локальну офлайн-чергу та автоматичне надсилання після відновлення мережі | 0 втрачених записів `Result`; час синхронізації черги $\le 5$ с після появи мережі |
| **Продуктивність** | Тренер | Запит рейтингу команди та експорту аналітики | REST API сервера ЖТДУ (`Analytics`) | Штатне навантаження (до 50 одночасних сесій) | Вибірка агрегованих записів за індексом `(playerId, isBest)` у реляційній БД | Час відповіді API $p_{95} \le 300$ мс |
| **Безпека (суверенітет даних)** | Вимога ФК «Полісся» та NDA | Передавання, зберігання й обробка персональних результатів гравців | REST API та БД на сервері ЖТДУ | Штатна експлуатація системи | Ізоляція даних на власному університетському сервері, автентифікація через Email-токени | 100 % даних зберігається у периметрі ЖТДУ; 0 сторонніх хмарних BaaS |

### 1.6. Обґрунтування інструментальних засобів моделювання

Для побудови, перевірки та супроводу комплексу моделей обрано інструменти, що підтримують текстове збереження артефактів у системі контролю версій Git:
- **PlantUML** [10, 11] — для усіх UML- і C4-діаграм (версіонування коду діаграм, детермінований рендеринг у SVG/PDF без ручного малювання).
- **Alloy Analyzer 6** [6, 9] — для автоматизованої перевірки статичних інваріантів та темпоральних властивостей (безпеки й живучості) переходів `TrainingSession`.
- **Camunda Modeler / bpmn.io** [5, 12] — для візуалізації та експорту валідної BPMN 2.0 XML-схеми процесу тестування.
- **VS Code + Node.js 22 + Docker + GitLab CI/CD** [13, 14, 15] — для реалізації інтерактивного прототипу, запуску автотестів `node --test`, контейнеризації та автоматизованого контролю якості в конвеєрі.

### Висновки до розділу 1

У розділі 1 визначено межі програмної системи «Tempo Metrics», проєктний контекст (команда 2–4 розробники, серверна інфраструктура ЖТДУ), узгоджено 5 акторів (усунуто помилкове винесення власного REST API за межі системи), формалізовано 12 варіантів використання, деталізовано ключовий сценарій `UC7/UC8` та сформульовано 3 вимірювані сценарії атрибутів якості.

---

## Розділ 2. Проєктування системи: структурні й поведінкові моделі

### 2.1. Діаграма класів і словник моделі

Остаточна діаграма класів (`models/lab02_classes.puml`) побудована на основі сутностей предметної області, узгоджена з діаграмами послідовності (підрозділ 2.7), формальною специфікацією (підрозділ 3.1) та рекомендаціями метрик якості (підрозділ 3.4). Зокрема, із класу `TrainingSession` виокремлено спеціалізовані класи `SyncManager` і `LocalStore`, а всі ідентифікатори уніфіковано латиницею.

```plantuml
@startuml
title Tempo Metrics — Final Domain Model
skinparam classAttributeIconSize 0
hide empty members

enum SessionStatus {
  DRAFT
  SCHEDULED
  PREPARING
  MEASURING
  CHECKING
  SYNCING
  PENDING_SYNC
  PAUSED
  COMPLETED
  CANCELLED
}

enum SyncStatus {
  LOCAL_ONLY
  QUEUED
  SYNCED
}

enum SensorStatus {
  DISCONNECTED
  CONNECTING
  READY
  TIMEOUT
}

enum AthleteStatus {
  ACTIVE
  INJURED
  INACTIVE
}

abstract class User {
  # id: UUID
  # email: String
  # fullName: String
  + authenticate(email: String): SessionToken
  + updateEmail(email: String): void
}

class Coach {
  - coachCode: String
  - active: Boolean
  - teamsCreated: Integer
  + createTeam(name: String): Team
  + exportAnalytics(team: Team): File
}

class Athlete {
  - athleteCode: String
  - birthDate: Date
  - participationStatus: AthleteStatus
  + viewResults(): List<Result>
  + updateProfile(fullName: String): void
}

class Team {
  - id: UUID
  - name: String
  - coachId: UUID
  - createdAt: DateTime
  + rename(name: String): void
  + addPlayer(player: Player): void
}

class Player {
  - id: UUID
  - teamId: UUID
  - fullName: String
  - jerseyNumber: Integer
  - externalCode: String
  + updateData(data: PlayerData): void
  + changeTeam(team: Team): void
}

class TrainingSession {
  - id: UUID
  - teamId: UUID
  - testType: String
  - startedAt: DateTime
  - status: SessionStatus
  - attempts: Integer
  + schedule(): void
  + start(startedAt: DateTime): void
  + prepareSensor(): void
  + onSensorReady(): void
  + startMeasurement(): void
  + stopMeasurement(): void
  + updateSensorStatus(status: SensorStatus): void
  + recordResult(result: Result): void
  + rejectMeasurement(): void
  + confirmResults(): void
  + pause(): void
  + resume(): void
  + cancel(): void
  + cancelWithoutResults(): void
  + archive(): void
}

class Result {
  - id: UUID
  - sessionId: UUID
  - playerId: UUID
  - fullTime: Decimal
  - gates: List<Decimal>
  - isBest: Boolean
  - syncStatus: SyncStatus
  + initDraft(sessionId: UUID, playerId: UUID): void
  + recordMeasurement(fullTime: Decimal, gates: List<Decimal>): void
  + finalize(isBest: Boolean): void
  + validate(): Boolean
  + averageGateSplit(): Decimal
}

class BluetoothSensor {
  - id: String
  - deviceName: String
  - connectionStatus: SensorStatus
  + connect(): Boolean
  + readMeasurement(): Decimal
  + retryMeasurement(): Decimal
  + disconnect(): void
}

class SyncManager {
  - queueSize: Integer
  - online: Boolean
  - isSyncing: Boolean
  + enqueue(payload: Json): void
  + flush(): Integer
  + onSyncTimeout(): void
  + onConnectionRestored(): void
  + confirmSync(): void
}

class LocalStore {
  - storageKey: String
  - queueKey: String
  - cachedCount: Integer
  + getSession(sessionId: UUID): TrainingSession
  + getPlayer(playerId: UUID): Player
  + saveResult(result: Result): void
  + getQueue(): List<Json>
  + markSynced(ids: List<UUID>): void
}

interface Syncable {
  + buildPayload(): Json
  + markSynced(): void
}

User <|-- Coach
User <|-- Athlete
Coach "1" -- "0..*" Team : manages
Team "0..1" o-- "0..*" Player : roster
Team "1" -- "0..*" TrainingSession : conducts
TrainingSession "1" *-- "0..*" Result : contains
Athlete "0..1" -- "0..1" Player : linkedProfile
Player "1" -- "0..*" Result : achieves
BluetoothSensor "0..1" -- "0..*" Result : measures
TrainingSession "1" -- "1" SyncManager : syncsVia
SyncManager "1" --> "1" LocalStore : persistsIn

Team ..|> Syncable
Player ..|> Syncable
TrainingSession ..|> Syncable
Result ..|> Syncable
@enduml
```

Рисунок 2.1 — Остаточна діаграма класів системи «Tempo Metrics»

**Обґрунтування відношень «ціле — частина»:**
- `TrainingSession *-- Result` (**композиція**): результат тестування не має сенсу поза тренувальною сесією; видалення сесії знищує всі її результати (життєвий цикл частини повністю залежить від цілого).
- `Team o-- Player` (**агрегація**): гравець може бути переведений до іншої команди або тимчасово перебувати поза заявкою команди (`0..1`), тому видалення команди не знищує обліковий запис гравця.

Словник основних класів моделі наведено в таблиці 2.1.

Таблиця 2.1 — Словник доменної моделі «Tempo Metrics»

| Елемент моделі | Вид | Призначення |
|---|---|---|
| `User` | Абстрактний клас | Базовий профіль користувача з email-автентифікацією |
| `Coach` / `Athlete` | Класи | Конкретні ролі користувачів системи |
| `Team` / `Player` | Класи | Спортивна команда та запис гравця у складі команди |
| `TrainingSession` | Клас | Тренувальна сесія тестування з життєвим циклом `SessionStatus` |
| `Result` | Клас | Замір швидкості (`fullTime`, `gates`, `isBest`, `syncStatus`) |
| `BluetoothSensor` | Клас | Адаптер BLE GATT-сенсора часу (`STM32BLE`) |
| `SyncManager` / `LocalStore` | Класи | Менеджер офлайн-черги синхронізації та локальне сховище |
| `Syncable` | Інтерфейс | Контракт серіалізації та позначення синхронізації сутностей |

### 2.2. Діаграма об'єктів

Діаграма об'єктів (`models/lab03_objects.puml`) демонструє узгоджений знімок даних завершеної сесії `sessionDemo` (`status = COMPLETED`) із підтвердженим найкращим результатом `resultDemo` (`isBest = true`, `syncStatus = SYNCED`), що ілюструє інваріант формальної специфікації: у завершеній сесії всі результати є синхронізованими.

```plantuml
@startuml
title Tempo Metrics — Object Snapshot (15.10.2026)
skinparam objectAttributeIconSize 0

object "coachDemo : Coach" as coach {
  id = "u-1001"
  email = "coach@polissya.ztu.edu.ua"
  fullName = "Oleksandr Kovalenko"
  coachCode = "C-01"
  active = true
  teamsCreated = 2
}

object "teamDemo : Team" as team {
  id = "t-204"
  name = "FC Polissya U-19"
  coachId = "u-1001"
  createdAt = "2026-09-01T09:00"
}

object "playerDemo : Player" as player {
  id = "p-017"
  teamId = "t-204"
  fullName = "Maksym Bondar"
  jerseyNumber = 17
  externalCode = "POL-017"
}

object "sessionDemo : TrainingSession" as session {
  id = "s-301"
  teamId = "t-204"
  testType = "Sprint 30m (4 gates)"
  startedAt = "2026-10-15T16:30"
  status = COMPLETED
  attempts = 1
}

object "resultDemo : Result" as result {
  id = "r-880"
  sessionId = "s-301"
  playerId = "p-017"
  fullTime = 3.94
  gates = [1.10, 2.05, 2.99, 3.94]
  isBest = true
  syncStatus = SYNCED
}

coach -- team : manages
team o-- player : roster
team -- session : conducts
session *-- result : contains
player -- result : achieves
@enduml
```

Рисунок 2.2 — Діаграма об'єктів знімка завершеної тренувальної сесії

### 2.3. Діаграми компонентів і розгортання

Діаграма компонентів (`models/lab03_components.puml`) відображає модульну декомпозицію клієнта та сервера ЖТДУ із чіткими наданими й потрібними інтерфейсами.

```plantuml
@startuml
title Tempo Metrics — Components (Client & ZTU Server)
left to right direction
skinparam componentStyle uml2

package "Mobile Client · React Native / TypeScript" {
  component "UI Views\nSrc/views" as UI
  component "Auth Module\nEmail flow" as Auth
  component "Roster Service\nTeams & Players" as Roster
  component "Sports Service\nSessions & Results" as Sessions
  component "BLE Adapter\nSTM32BLE GATT" as BLE
  component "SyncManager\nOffline-first queue" as Sync
  component "LocalStore\nAsyncStorage" as LocalStore
  component "Analytics & Export\nCSV / JSON" as Analytics
}

package "ZTU Server (Modular Monolith)" {
  component "REST API\nNode.js / TypeScript" as API
  database "Relational DB\nZTU Server" as DB
}

component "EmailService" as Mail
component "BluetoothSensor" as Sensor
component "ExpoUpdates" as OTA

interface "IAuth" as IAuth
interface "IRoster" as IRoster
interface "ISessions" as ISessions
interface "IAnalytics" as IAnalytics
interface "IBluetooth" as IBluetooth
interface "IBluetoothDevice" as IBluetoothDevice
interface "ISync" as ISync
interface "ILocalStore" as ILocalStore
interface "IRESTApi" as IREST
interface "IDataStore" as IData
interface "IEmailDelivery" as IEmail
interface "IOTAUpdates" as IOTA

Auth -() IAuth
Roster -() IRoster
Sessions -() ISessions
Analytics -() IAnalytics
BLE -() IBluetooth
Sensor -() IBluetoothDevice
Sync -() ISync
LocalStore -() ILocalStore
API -() IREST
DB -() IData
Mail -() IEmail
OTA -() IOTA

UI --( IAuth : requires
UI --( IRoster : requires
UI --( ISessions : requires
UI --( IAnalytics : requires
UI --( IOTA : update runtime
Auth --( IEmail : requires
Auth --( ISync : user profile sync
Roster --( IREST : requires
Roster --( ISync : enqueue changes
Sessions --( IBluetooth : requires
BLE --( IBluetoothDevice : GATT protocol
Sessions --( ISync : enqueue results
Analytics --( IREST : read / export
Sync --( IREST : sync payloads
Sync --( ILocalStore : persist queue
API --( IData : SQL read / write
@enduml
```

Рисунок 2.3 — Діаграма компонентів системи «Tempo Metrics»

Остаточну діаграму розгортання (`models/lab03_deployment.puml`) оновлено відповідно до **ADR-001** (модульний моноліт на сервері ЖТДУ замість хмарного Supabase) та конфігурації `docker-compose.yml` (контейнери `tempo-web` і `tempo-db` з постійним томом даних).

```plantuml
@startuml
title Tempo Metrics — Final Deployment Diagram (ADR-001 & Docker)
left to right direction
skinparam componentStyle uml2

node "Mobile Device\nAndroid / iOS" as Mobile {
  artifact "TempoMetrics.apk / ipa\nReact Native + TypeScript" as App
  artifact "SyncManager & LocalStore" as LocalQueue
}

node "Bluetooth Time Sensor\nSTM32BLE" as BLEDevice {
  artifact "GATT Measurement Service\n5 gates · MTU 256" as GATT
}

node "ZTU Application Server\nDocker Compose Host" as AppServer {
  artifact "tempo-web (Nginx + Prototype)\nDockerfile multi-stage" as WebProto
  artifact "tempo-api (Node.js / TypeScript)\n/auth, /teams, /sessions, /sync" as APIArtifact
}

node "ZTU Data Node\nDocker Volume" as DataServer {
  database "tempo-db (PostgreSQL / Relational Store)\nTeams · Players · Sessions · Results" as DBArtifact
}

cloud "EmailService" as EmailService {
  artifact "Email OTP / Magic Link API" as EmailArtifact
}

cloud "ExpoUpdates (OTA)" as Updates {
  artifact "JS Bundle Manifest" as UpdateArtifact
}

Mobile --> BLEDevice : Bluetooth LE / GATT
Mobile --> AppServer : HTTPS · REST/JSON
WebProto ..> APIArtifact : HTTPS · REST/JSON
AppServer --> DataServer : TCP/IP · SQL
Mobile --> EmailService : HTTPS · Auth API
Mobile --> Updates : HTTPS · OTA Bundle
@enduml
```

Рисунок 2.4 — Остаточна діаграма розгортання системи «Tempo Metrics»

### 2.4. Модель бізнес-процесу в BPMN

Бізнес-процес проведення тестування та синхронізації результатів формалізовано у стандарті BPMN 2.0 [5, 12] у файлі [lab10_tempo_process.bpmn](models/lab10_tempo_process.bpmn) (експортованому з bpmn.io). На відміну від початкового однопулового варіанта, колаборація `Collab_TempoTesting` структурована на **три окремі пули (учасники)** із явними **потоками повідомлень (`messageFlow`)**:
1. **Пул `Тренер (Користувач)` (`Participant_Coach`)** — старт сесії, очікування відповіді клієнта через подієвий шлюз `Gw_WaitClientResponse`, перевірка й підтвердження результату (`Gw_ValidResult`), перегляд рейтингів та завершення.
2. **Пул `Мобільний клієнт Tempo Metrics (BLE + SyncManager)` (`Participant_Client`)** — підключення Bluetooth-сенсора з межовим таймером `Timer_BleTimeout` (30 с), фіксація `fullTime` і `gates`, перевірка доступності мережі (`Gw_Online`), офлайн-черга `Task_EnqueueSync` і відновлення зв'язку `Event_ConnectionRestored`.
3. **Пул `REST API сервера ЖТДУ` (`Participant_API`)** — приймання `POST /api/results`, збереження в БД, паралельний шлюз (`Gw_ParallelSplit` / `Gw_ParallelJoin` для перерахунку `is_best` та журналювання аудиту) і надсилання підтвердження.

Між пулами визначено **8 потоків повідомлень (`messageFlow`)**: `MsgFlow_StartSession` (параметри сесії), `MsgFlow_BleTimeoutNotice` (сповіщення про таймаут BLE), `MsgFlow_ResultForReview` (результат на перевірку), `MsgFlow_RejectRetry` (запит на повторний забіг), `MsgFlow_ConfirmResult` (підтвердження результату), `MsgFlow_SaveResult` (`POST /api/results`), `MsgFlow_SyncAck` (`200 OK` клієнту) та `MsgFlow_RankingsReady` (оновлені рейтинги тренеру).

```xml
<bpmn:collaboration id="Collab_TempoTesting">
  <bpmn:participant id="Participant_Coach" name="Тренер (Користувач)" processRef="Process_Coach" />
  <bpmn:participant id="Participant_Client" name="Мобільний клієнт Tempo Metrics (BLE + SyncManager)" processRef="Process_Client" />
  <bpmn:participant id="Participant_API" name="REST API сервера ЖТДУ" processRef="Process_API" />

  <bpmn:messageFlow id="MsgFlow_StartSession" name="Параметри сесії та спортсмена" sourceRef="Task_SelectSession" targetRef="Start_ClientMsg" />
  <bpmn:messageFlow id="MsgFlow_BleTimeoutNotice" name="Повідомлення про таймаут BLE" sourceRef="Send_BleTimeout" targetRef="Catch_BleTimeout" />
  <bpmn:messageFlow id="MsgFlow_ResultForReview" name="Виміряний результат (fullTime, gates)" sourceRef="Send_ForReview" targetRef="Catch_ResultForReview" />
  <bpmn:messageFlow id="MsgFlow_RejectRetry" name="Запит на повторний забіг" sourceRef="Send_RejectRetry" targetRef="Catch_RetryMeasurement" />
  <bpmn:messageFlow id="MsgFlow_ConfirmResult" name="Підтверджений результат" sourceRef="Send_ConfirmResult" targetRef="Catch_ConfirmedResult" />
  <bpmn:messageFlow id="MsgFlow_SaveResult" name="POST /api/results (payload)" sourceRef="Send_SyncPayload" targetRef="Start_ApiMsg" />
  <bpmn:messageFlow id="MsgFlow_SyncAck" name="200 OK (acceptedIds)" sourceRef="Send_SyncAck" targetRef="Catch_SyncAck" />
  <bpmn:messageFlow id="MsgFlow_RankingsReady" name="Оновлені рейтинги та is_best" sourceRef="Send_SyncAck" targetRef="Catch_RankingsReady" />
</bpmn:collaboration>
```

![Рисунок 2.5 — BPMN-модель процесу проведення тестування та синхронізації результатів](build/diagrams/lab10_bpmn.png)

Рисунок 2.5 — BPMN-модель процесу проведення тестування та синхронізації результатів

Зіставлення BPMN-моделі з діаграмою діяльності наведено в таблиці 2.2.

Таблиця 2.2 — Узгодженість BPMN-моделі та діаграми діяльності

| Елемент BPMN (`lab10_tempo_process.bpmn`) | Елемент діаграми діяльності (`lab04_activity.puml`) | Пояснення узгодженості |
|---|---|---|
| Пули `Participant_Coach`, `Participant_Client`, `Participant_API` + 8 `messageFlow` | Доріжки `Coach`, `MobileApp`, `ZTUServer` | Повна відповідність зон відповідальності та міжпроцесної взаємодії |
| `Task_ConnectBLE` + межовий `Timer_BleTimeout` + `MsgFlow_BleTimeoutNotice` | Перевірка `Sensor ready?` | Таймаут BLE уточнено як межову подію 30 с із повідомленням тренеру |
| `Gw_ValidResult` + `MsgFlow_RejectRetry` (цикл при `спроби < 3`) | Цикл `while [invalid measurement and attempts < 3]` | Гарантований вихід за лічильником спроб |
| `Gw_Online` + `Task_EnqueueSync` + `Event_ConnectionRestored` | Розгалуження `ZTU REST API online?` | Офлайн-потік із поверненням після сигналу мережі |
| `Gw_ParallelSplit` (`Перерахунок is_best` ∥ `Аудит`) + `MsgFlow_SyncAck` | Крок `Persist Result and recalculate isBest` | Деталізовано паралельну серверну обробку та підтвердження |

### 2.5. Діаграма діяльності

Діаграма діяльності (`models/lab04_activity.puml`) описує перебіг ключового сценарію UC7/UC8 у п'яти доріжках (`Coach`, `Athlete`, `MobileApp`, `BluetoothSensor`, `ZTUServer`), містить паралельну секцію `fork`/`join`, цикл `while` з гарантованим виходом (`attempts < 3`), сигнали й об'єктні вузли класу `Result` у конкретних станах.

```plantuml
@startuml
title Tempo Metrics — Speed Test Run and Result Sync
skinparam shadowing false

|Coach|
start
:Open training session;
:Select player and testType;

|MobileApp|
:Validate session, roster and testType;
if (Session data valid?) then (yes)
  :Send BLE connect request>;
  |BluetoothSensor|
  :Accept connection request<;
  :Confirm sensor ready>;
  |MobileApp|
  :Receive sensor ready<;
  if (Sensor ready?) then (yes)
    fork
      |Coach|
      :Prepare athlete at start line;
      :Send start signal to athlete>;
    fork again
      |Athlete|
      :Receive start signal<;
      :Perform sprint run;
    fork again
      |BluetoothSensor|
      :Await gate triggers<;
      :Record fullTime and gates;
      :Send measurement to app>;
    fork again
      |MobileApp|
      :Init draft Result;
      :Await sensor telemetry<;
    end fork

    :Validate measurement;
    while (Retry test? [invalid measurement and attempts < 3]) is (yes)
      :Increment attempts;
      |Coach|
      :Re-prepare athlete;
      :Send retry start signal>;
      |Athlete|
      :Repeat sprint run;
      |BluetoothSensor|
      :Receive retry trigger<;
      :Measure time again;
      :Send repeated measurement>;
      |MobileApp|
      :Receive repeated measurement<;
      :Validate measurement;
    endwhile (no)

    if (Result valid?) then (yes)
      :Save Result in LocalStore;
      :Result [CHECKING, LOCAL_ONLY]; <<object>>
      :Build payload via Syncable;
      if (ZTU REST API online?) then (yes)
        :Send HTTPS REST/JSON request>;
        |ZTUServer|
        :Receive sync request<;
        :Validate sessionId and playerId;
        :Persist Result and recalculate isBest;
        :Return 200 OK>;
        |MobileApp|
        :Receive server confirmation<;
        :Mark Result SYNCED;
        stop
      else (no)
        :Enqueue payload in SyncManager;
        :Result [PENDING_SYNC, QUEUED]; <<object>>
        stop
      endif
    else (no)
      :Cancel session without results;
      :Save failure reason for Coach;
      stop
    endif
  else (no)
    :Notify Coach about sensor timeout;
    :Finish test without result;
    stop
  endif
else (no)
  :Show session validation errors;
  :Abort scenario without saving;
  stop
endif
@enduml
```

Рисунок 2.6 — Діаграма діяльності проведення забігу та синхронізації

Проходження маркера для основного та альтернативного сценаріїв наведено в таблиці 2.3.

Таблиця 2.3 — Проходження маркера діаграмою діяльності

| Сценарій | Послідовність вузлів | Результат / відсутність блокувань |
|---|---|---|
| **Основний (онлайн, валідний вимір)** | `Open session` → `Validate` (yes) → `BLE connect` (yes) → `fork` (4 гілки) → `join` → `while` (no) → `Result valid?` (yes) → `Result [CHECKING, LOCAL_ONLY]` → `Online?` (yes) → `ZTUServer` → `Mark SYNCED` → `stop` | Усі гілки `fork` синхронізуються на `end fork`; маркер досягає `stop` без зависань |
| **Альтернативний (1 повтор + офлайн)** | `fork/join` → `while` (yes, `attempts=1 < 3`) → повторний забіг → `while` (no) → `Result valid?` (yes) → `Online?` (no) → `Enqueue` → `Result [PENDING_SYNC, QUEUED]` → `stop` | Цикл завершується за умовою `attempts < 3`; маркер коректно доходить до `stop` |

### 2.6. Діаграма станів ключового класу

Життєвий цикл ключового класу `TrainingSession` (`models/lab05_training_session_state.puml`) містить 10 станів (включно зі складеним станом `InProgress` із послідовними підстанами `Preparing`, `Measuring`, `Checking`, `Syncing`, `PendingSync`), псевдостан глибокої історії `H*` всередині `InProgress`, дії `entry`/`exit` у `Measuring`, внутрішній перехід `I1` та 16 пронумерованих переходів `T1`–`T16`.

```plantuml
@startuml
title Tempo Metrics — TrainingSession State Machine
hide empty description

[*] --> Draft : T1
Draft --> Scheduled : T2 schedule()
Draft --> Cancelled : T3 cancel()
Scheduled --> InProgress : T4 start(startedAt) [team != null && testType != ""]
Scheduled --> Cancelled : T5 cancel()

state "InProgress" as InProgress {
  [*] --> Preparing
  Preparing : entry / prepareSensor()
  Preparing --> Measuring : T6 onSensorReady()

  state "Measuring" as Measuring {
    Measuring : entry / startMeasurement()
    Measuring : exit / stopMeasurement()
    Measuring : I1 updateSensorStatus(status)
  }
  Measuring --> Checking : T7 recordResult(result)

  Checking --> Measuring : T8 rejectMeasurement() [attempts < 3]
  Checking --> Syncing : T9 confirmResults() [hasValidResult == true]
  Checking --> Cancelled : T10 cancelWithoutResults() [attempts >= 3 && !hasValidResult]

  Syncing --> PendingSync : T11 onSyncTimeout() / enqueue(payload)
  PendingSync --> Syncing : T12 onConnectionRestored() / flush()
  state H <<history*>>
}

Measuring --> Paused : T13 pause()
Paused --> H : T14 resume()
Syncing --> Completed : T15 confirmSync()

Completed --> [*] : T16 archive()
Cancelled --> [*]
@enduml
```

Рисунок 2.7 — Діаграма станів класу `TrainingSession`

Перелік станів і переходів наведено в таблиці 2.4. Навмисно відсутній перехід `Completed → Measuring`: після остаточної синхронізації та закриття сесії повторні вимірювання в ній заборонені для збереження цілісності рейтингів (за потреби тренер створює нову сесію).

Таблиця 2.4 — Таблиця переходів класу `TrainingSession`

| ID | Початковий стан | Подія `[умова]` / дія | Цільовий стан |
|---|---|---|---|
| T1 | `[*]` | Створення сесії | `Draft` |
| T2 | `Draft` | `schedule()` | `Scheduled` |
| T3 | `Draft` | `cancel()` | `Cancelled` |
| T4 | `Scheduled` | `start(startedAt) [team != null && testType != ""]` | `InProgress` (`Preparing`) |
| T5 | `Scheduled` | `cancel()` | `Cancelled` |
| T6 | `Preparing` | `onSensorReady()` | `Measuring` |
| I1 | `Measuring` | `updateSensorStatus(status)` (внутрішній, без `entry`/`exit`) | `Measuring` |
| T7 | `Measuring` | `recordResult(result)` | `Checking` |
| T8 | `Checking` | `rejectMeasurement() [attempts < 3]` | `Measuring` |
| T9 | `Checking` | `confirmResults() [hasValidResult == true]` | `Syncing` |
| T10 | `Checking` | `cancelWithoutResults() [attempts >= 3 && !hasValidResult]` | `Cancelled` |
| T11 | `Syncing` | `onSyncTimeout() / enqueue(payload)` | `PendingSync` |
| T12 | `PendingSync` | `onConnectionRestored() / flush()` | `Syncing` |
| T13 | `Measuring` | `pause()` | `Paused` |
| T14 | `Paused` | `resume()` | `InProgress[H*]` |
| T15 | `Syncing` | `confirmSync()` | `Completed` |
| T16 | `Completed` | `archive()` | `[*]` |

### 2.7. Діаграми послідовності

Два ключові сценарії взаємодії подано діаграмами `lab06_sequence_a.puml` (проведення тестування) та `lab06_sequence_b.puml` (офлайн-синхронізація), які містять синхронні й асинхронні виклики, створення та знищення тимчасових об'єктів `draft : Result` і `payload : Syncable`, фрагменти `alt`, `par`, `loop`, `opt` та посилання `ref`.

```plantuml
@startuml
title Tempo Metrics — UC7/UC8: Speed Testing and Result Recording
actor "Coach" as Coach
actor "Athlete" as Athlete
participant "session : TrainingSession" as Session
participant "sensor : BluetoothSensor" as Sensor
participant "store : LocalStore" as Store
participant "sync : SyncManager" as Sync

Coach -> Session : start(startedAt)
activate Session
Session -> Store : getSession(sessionId)
activate Store
Store --> Session : session
deactivate Store
Session -> Session : prepareSensor()
Session --> Coach : sessionReady

Coach -> Store : getPlayer(playerId)
activate Store
Store --> Coach : player
deactivate Store

Session -> Sensor : connect()
activate Sensor
Sensor --> Session : true (READY)
deactivate Sensor

alt [sensor.connectionStatus == READY]
  Coach -> Athlete : startSignal
  create "draft : Result" as Draft
  Session -> Draft : initDraft(sessionId, playerId)
  activate Draft
  par
    Sensor ->> Session : readMeasurement()
    Session -> Draft : recordMeasurement(fullTime, gates)
    Session --> Sensor : ack
  else
    Athlete -> Session : sprintCompleted
  end
  loop [invalid && attempts < 3]
    Session -> Draft : validate()
    Session -> Sensor : retryMeasurement()
    Sensor ->> Draft : recordMeasurement(fullTime, gates)
  end
  Session -> Coach : showResultForReview
  Coach -> Session : confirmResults()
  Session -> Draft : finalize(isBest)
  Session -> Store : saveResult(draft)
  Session -> Draft : destroy()
  destroy Draft
  deactivate Draft
  ref over Session, Sync, Store : UC11 Sync Data with REST API
  Session --> Coach : resultRecorded
else [sensor.connectionStatus == TIMEOUT]
  Session ->> Coach : notifySensorTimeout
  Session -> Session : cancelWithoutResults()
  Session --> Coach : testCancelled
end
deactivate Session
@enduml
```

Рисунок 2.8 — Діаграма послідовності сценарію UC7/UC8

```plantuml
@startuml
title Tempo Metrics — UC11: Offline-First Sync with ZTU REST API
actor "Coach" as Coach
participant "session : TrainingSession" as Session
participant "sync : SyncManager" as Sync
participant "store : LocalStore" as Store
participant "api : ZTURestAPI" as API
actor "ExpoUpdates" as OTA

Coach -> Session : confirmResults()
activate Session
Session -> Sync : flush()
activate Sync
Sync -> Store : getQueue()
activate Store
Store --> Sync : payloadList
deactivate Store

alt [session.status == PENDING_SYNC || session.status == SYNCING]
  create "payload : Syncable" as Payload
  Sync -> Payload : buildPayload()
  activate Payload
  Sync ->> API : POST /api/sync {payload}
  activate API
  alt [sync.online == true]
    API --> Sync : 200 {acceptedIds}
    Sync -> Store : markSynced(acceptedIds)
    Sync -> Sync : confirmSync()
    Sync -> Payload : destroy()
    destroy Payload
  else [sync.online == false]
    API --> Sync : 503 timeout
    Sync -> Sync : onSyncTimeout()
    Sync -> Sync : enqueue(payload)
    Sync ->> Coach : status = PENDING_SYNC
  end
  deactivate API
  deactivate Payload
else [session.status == DRAFT || session.status == PAUSED]
  Sync ->> Coach : syncNotApplicable
end

opt [OTA update available]
  Coach ->> OTA : GET /api/ota/expo-updates-manifest
  OTA --> Coach : version 1.2.2
end

Sync --> Session : flushedCount
deactivate Sync
Session --> Coach : syncFinished
deactivate Session
@enduml
```

Рисунок 2.9 — Діаграма послідовності сценарію UC11

Усі повідомлення діаграм послідовності зіставлено з операціями класів-отримувачів у таблиці 2.5 (правило У8), а синхронні/асинхронні виклики узгоджено з ADR-001 (правило У10).

Таблиця 2.5 — Простежуваність повідомлень діаграм послідовності до операцій класів

| Повідомлення | Клас-отримувач (`lab02_classes.puml`) | Тип | Відповідність діаграмі станів |
|---|---|---|---|
| `start(startedAt)` | `TrainingSession` | Синхронний | Перехід `T4` (`Scheduled → Preparing`) |
| `connect()`, `retryMeasurement()` | `BluetoothSensor` | Синхронний | Перехід `T6` (`Preparing → Measuring`) |
| `initDraft()`, `recordMeasurement()`, `validate()`, `finalize()` | `Result` | Синхронний / асинхронний | Підготовка результату в `Measuring`/`Checking` |
| `confirmResults()`, `cancelWithoutResults()` | `TrainingSession` | Синхронний | Переходи `T9`, `T10` |
| `flush()`, `enqueue()`, `onSyncTimeout()`, `confirmSync()` | `SyncManager` | Синхронний / асинхронний | Переходи `T11`, `T12`, `T15` |
| `getSession()`, `getPlayer()`, `saveResult()`, `getQueue()`, `markSynced()` | `LocalStore` | Синхронний | Персистентність локальної черги |

### Висновки до розділу 2

У розділі 2 сформовано остаточний набір структурних і поведінкових моделей «Tempo Metrics». Головні виправлення порівняно з проміжними лабораторними: уніфіковано всі назви класів, станів і операцій латиницею, виокремлено `SyncManager` та `LocalStore` у діаграмі класів і забезпечено 100 % покриття повідомлень діаграм послідовності операціями класів.

---

## Розділ 3. Формальна специфікація, верифікація, архітектура та якість моделей

### 3.1. Формальна специфікація в Z і VDM-SL

Для усунення неоднозначності вимог до обліку результатів і переходів `TrainingSession` сформульовано 5 ключових бізнес-правил природною мовою [1, 6]:
- **БП1:** кожен результат `Result` належить рівно одній тренувальній сесії (`results : RESULT ⇸ SESSION`).
- **БП2:** виміряний час забігу має бути додатним (`fullTime > 0`), а кількість відсічок гейтів не перевищує 8 (`gatesCount ≤ maxGates = 8`).
- **БП3:** кількість спроб у межах однієї сесії обмежена трьома (`0 ≤ attempts ≤ 3`).
- **БП4:** сесія може перейти в стан `COMPLETED` лише за умови, що всі її результати синхронізовано (`r ∈ synced`).
- **БП5:** для кожної пари `(Session, Player)` у системі існує не більше одного найкращого результату `bestResult` (`isBest = true`), вираженого частковою ін'єкцією `(SESSION × PLAYER) ⤔ RESULT`.

Нижче наведено ключові фрагменти формальної специфікації в нотації Z (повні тексти Z та VDM-SL винесено в додаток В). В ідентифікаторах специфікацій апостроф замінено символом `ʼ`, оскільки `'` у Z позначає стан «після».

```text
[SESSION, RESULT, TEAM, PLAYER]

SessionStatus ::= DRAFT | SCHEDULED | PREPARING | MEASURING
                | CHECKING | SYNCING | PENDING_SYNC
                | PAUSED | COMPLETED | CANCELLED

┌─ TestingRegistry ────────────────────────────────────────────────
│ status       : SESSION ⇸ SessionStatus
│ sessionTeam  : SESSION ⇸ TEAM
│ resultPlayer : RESULT ⇸ PLAYER
│ results      : RESULT ⇸ SESSION
│ measurement  : RESULT ⇸ (ℕ × ℕ)
│ attempts     : SESSION ⇸ 0 .. maxAttempts
│ synced       : ℙ RESULT
│ bestResult   : (SESSION × PLAYER) ⤔ RESULT
├──────────────────────────────────────────────────────────────────
│ dom sessionTeam = dom status ∧ dom attempts = dom status
│ dom resultPlayer = dom results ∧ dom measurement = dom results
│ ran results ⊆ dom status
│ ∀ r : dom results • first (measurement r) > 0 ∧
│                     second (measurement r) ≤ maxGates
│ ∀ s : dom status • status s = COMPLETED ⇒
│     (∀ r : dom results • results r = s ⇒ r ∈ synced)
└──────────────────────────────────────────────────────────────────
```

Ключові операції `RecordMeasurement` (Δ-операція, перехід `T7`) та `GetSessionResults` (Ξ-запит) у Z:

```text
┌─ RecordMeasurement (T7) ─────────────────────────────────────────
│ ΔTestingRegistry
│ r? : RESULT; s? : SESSION; p? : PLAYER; fullTime?, gatesCount? : ℕ
├──────────────────────────────────────────────────────────────────
│ s? ∈ dom status ∧ status s? = MEASURING ∧ attempts s? < maxAttempts
│ fullTime? > 0 ∧ gatesCount? ≤ maxGates ∧ r? ∉ dom results
│ resultsʼ = results ⊕ {r? ↦ s?}
│ resultPlayerʼ = resultPlayer ⊕ {r? ↦ p?}
│ measurementʼ = measurement ⊕ {r? ↦ (fullTime?, gatesCount?)}
│ attemptsʼ = attempts ⊕ {s? ↦ attempts s? + 1}
│ statusʼ = status ⊕ {s? ↦ CHECKING}
│ sessionTeamʼ = sessionTeam ∧ syncedʼ = synced ∧ bestResultʼ = bestResult
└──────────────────────────────────────────────────────────────────

┌─ GetSessionResults ──────────────────────────────────────────────
│ ΞTestingRegistry; s? : SESSION; list! : ℙ RESULT
├──────────────────────────────────────────────────────────────────
│ s? ∈ dom status ∧ list! = {r : dom results | results r = s?}
└──────────────────────────────────────────────────────────────────
```

У **VDM-SL** (`models/lab07_spec.vdmsl`) ту саму модель подано з явними інваріантами типів `FullTime` (`t > 0 and t <= 100000`) і `GatesCount` (`g <= MAX_GATES`), явною функцією `sessionResults` та неявною функцією `bestInSet`, що визначає мінімальний час забігу через постумову `forall i in set rs & ms(i).1 >= ms(r).1`.

**Обов'язки доведення:**
1. *Ініціалізація (`InitTestingRegistry`):* при порожніх відображеннях (`∅`) і множинах усі квантори `∀` і умови `dom`/`ran` тривіально виконуються — інваріант істинності початкового стану доведено.
2. *Збереження інваріанта операцією `RecordMeasurement`:* передумова гарантує `fullTime? > 0`, `gatesCount? ≤ maxGates` і `attempts s? < maxAttempts`, тому `attemptsʼ s? = attempts s? + 1 ≤ maxAttempts`, а оновлення `results`, `resultPlayer` і `measurement` одним ключем `r?` зберігає рівність їхніх областей визначення.
3. *Збереження інваріанта операцією `ConfirmSync` (VDM-SL):* передумова `sessionResults(results~, s) subset (synced~ union accepted)` гарантує, що після переходу `status(s) = <COMPLETED>` усі результати сесії належать множині `synced`.
4. *Обчислена передумова `ConfirmResults`:* для збереження ін'єктивності `bestResult` (у VDM-SL `inmap`) операція використовує `++` для заміни попереднього `bestResult` гравця в межах тієї самої сесії.

Таблиця 3.1 — Зіставлення бізнес-правил між формальними специфікаціями та UML

| Правило | Z (`lab07_spec_z.txt`) | VDM-SL (`lab07_spec.vdmsl`) | Елемент UML (`lab02` / `lab05`) |
|---|---|---|---|
| БП1 | `results : RESULT ⇸ SESSION` | `results : map ResultId to SessionId` | Композиція `TrainingSession 1 *-- 0..* Result` |
| БП2 | `first(measurement r) > 0 ∧ second(...) ≤ maxGates` | Інваріанти типів `FullTime`, `GatesCount` | Атрибути `Result.fullTime`, `Result.gates` |
| БП3 | `attempts : SESSION ⇸ 0..maxAttempts` | `att(s) <= MAX_ATTEMPTS` | Охоронна умова `T8 [attempts < 3]` |
| БП4 | `status s = COMPLETED ⇒ ... r ∈ synced` | `st(s) = <COMPLETED> => ... r in set sn` | Перехід `T15 confirmSync()` |
| БП5 | `bestResult : (SESSION × PLAYER) ⤔ RESULT` | `bestResult : inmap (SessionId * PlayerId) to ResultId` | Атрибут `Result.isBest : Boolean` |

### 3.2. Верифікація моделей в Alloy

Для автоматизованої перевірки властивостей розроблено статичну (`models/lab08_static.als`) і динамічну (`models/lab08_dynamic.als`) моделі в **Alloy 6** [6, 9]. Статична модель описує 10 сигнатур (зокрема абстрактні `User` і `ExternalDevice`), 3 різні множинності (`one`, `lone`, `set`) та 5 фактів. Динамічна модель описує змінні поля `status`, `attempts`, `syncedCount`, `queue` зі станами `Draft`..`Cancelled`, 12 операцій-переходів із умовами рамки, порожнім кроком `stutter`, інваріантом безпеки та припущеннями справедливості `Fairness`.

Результати перевірок команд із явно вказаними `expect` наведено в таблиці 3.2 (повні моделі та текстовий контрприклад винесено в додаток Г).

Таблиця 3.2 — Результати верифікації моделей в Alloy 6

| Властивість | Вид | Команда | Межа (`scope`) | Очікувано (`expect`) | Результат і висновок |
|---|---|---|---|---|---|
| `SessionWithTwoResults` | Досяжність | `run` | `for 4 but 7 Int` | `1` (SAT) | Існує коректний екземпляр сесії з 2 результатами |
| `SyncedResultExists` | Досяжність | `run` | `for 4 but 7 Int` | `1` (SAT) | Існує синхронізований запис `SyncRecord` |
| `ResultNotInTwoSessions` | Безпека | `check` | `for 4 but 7 Int` | `0` (UNSAT) | Контрприкладів немає; композиція виконується |
| `PlayerNotInTwoTeams` | Безпека | `check` | `for 4 but 7 Int` | `0` (UNSAT) | Гравець не може належати двом командам одночасно |
| `DistinctTimesInSession` | Гіпотеза | `check` | `for 4 but 7 Int` | `1` (SAT — контрприклад) | Виявлено контрприклад: двоє гравців можуть мати однаковий час `fullTime`; твердження не є інваріантом, правило `isBest` уточнено |
| `AttemptsAtMostThree` | Безпека (LTL) | `check` | `for 3 but 7 Int, 10 steps` | `0` (UNSAT) | Інваріант `attempts <= 3` не порушується на жодній трасі |
| `CompletedEventuallyReached` | Живучість (LTL) | `check` | `for 3 but 7 Int, 10 steps` | `0` (UNSAT) | За умов справедливості `Fairness` сесія завжди досягає `Completed` або `Cancelled` |
| `FullHappyPath` | Сценарій (LTL) | `run` | `for 3 but 7 Int, 8 steps` | `1` (SAT) | Повний шлях `Draft → ... → Completed` досяжний |
| `ReachDraft`, `ReachScheduled`, `ReachPreparing`, `ReachMeasuring`, `ReachChecking`, `ReachSyncing`, `ReachPendingSync`, `ReachPaused`, `ReachCompleted`, `ReachCancelled` | Досяжність усіх 10 станів | `run` (10 предикатів) | `for 3 but 7 Int, 10 steps` | `1` (SAT для кожного) | Усі 10 станів `SessionStatus` досяжні з початкового стану `Draft` |
| `AttemptsAtMostThree` (мутант `lab08_dynamic_mutant.als`) | Мутаційний експеримент | `check` | `for 3 but 7 Int, 12 steps` | `1` (SAT — контрприклад) | При вилученні умови-варти `attempts < 3` у `recordResult_Mutant` Alloy знаходить контрприклад з `attempts = 4`, що підтверджує чутливість перевірки до інваріантів |

**Аналіз контрприкладу `DistinctTimesInSession`:** Alloy згенерував контрприклад, де два різні результати однієї сесії мають однакове значення `fullTime = 4`. Це довело, що унікальність найкращого результату `isBest` не можна визначати лише мінімальним значенням `fullTime` — при рівності часів потрібно явно позначати лише один запис (`marked = true`), що й було реалізовано в прототипі (`_recalculateIsBest`).

### 3.3. Архітектурні рішення та C4-модель

На основі сценаріїв атрибутів якості (підрозділ 1.5) порівняно три альтернативні архітектурні стилі (таблиця 3.3) [7].

Таблиця 3.3 — Порівняння архітектурних стилів

| Критерій | Хмарний BaaS (Supabase) | Мікросервіси (Kubernetes) | Модульний моноліт на сервері ЖТДУ + `SyncManager` |
|---|---|---|---|
| **Надійність (офлайн)** | Потребує окремої черги на клієнті | Висока, але складна оркестрація | Висока (офлайн-черга `SyncManager` + `LocalStore`) |
| **Продуктивність** | Залежить від зовнішньої мережі й тарифу | Накладні витрати міжсервісних RPC | Висока ($p_{95} \le 300$ мс у локальній мережі ЖТДУ) |
| **Безпека / суверенітет** | Дані на сторонніх хмарних серверах | Висока, але висока вартість супроводу | Повний суверенітет даних у периметрі ЖТДУ |
| **Рішення** | Відхилено | Відхилено | **Обрано (ADR-001)** |

Архітектурне рішення зафіксовано в документі `models/ADR-001_ztu_rest_api.md`:
- **Статус:** Прийнято (2026-12-04).
- **Контекст:** первинний BaaS Supabase розміщував персональні дані спортсменів на зовнішніх серверах, що суперечило вимогам суверенітету даних ФК «Полісся» та бюджету команди 2–4 розробників.
- **Рішення:** замінити Supabase на власний REST API (Node.js / TypeScript) у вигляді модульного моноліту та реляційну БД на сервері ЖТДУ з клієнтською чергою `SyncManager`.
- **Позитивні наслідки:** 1) повний суверенітет даних у межах університету; 2) єдиний стек TypeScript на клієнті та сервері, прозорі контракти синхронізації.
- **Негативні наслідки:** 1) необхідність самостійної реалізації email-автентифікації та дедуплікації черги; 2) потреба у власному адмініструванні резервного копіювання БД.
- **Умова перегляду:** перевищення 200 одночасно активних команд із потребою географічної реплікації або падіння SLA сервера ЖТДУ нижче $99.5\%$.

Архітектуру візуалізовано трьома рівнями C4-PlantUML (рисунки 3.1–3.3).

```plantuml
@startuml
!include <C4/C4_Context>
title Діаграма контексту (C4, рівень 1): система спортивних тестувань Tempo Metrics
LAYOUT_TOP_DOWN()
HIDE_STEREOTYPE()

Person(coach, "Тренер", "Керує командами, імпортує гравців (CSV/XLSX), проводить сесії, експортує аналітику")
Person(athlete, "Спортсмен", "Проходить спортивні тестування та переглядає власні результати")

System(tempo, "Tempo Metrics", "Кросплатформна система спортивних тестувань, обліку результатів (fullTime, gates, is_best) та аналітики на базі сервера Житомирської політехніки")

System_Ext(sensor, "Bluetooth-сенсор часу", "Передає виміряний час забігу та відсічки гейтів через BLE GATT")
System_Ext(email, "Сервіс електронної пошти", "Доставляє листи/коди для автентифікації користувачів")
System_Ext(ota, "Expo Updates (OTA)", "Доставляє оновлення JS-бандлу клієнта без повторного встановлення збірки")

Rel(coach, tempo, "Створює команди й сесії, фіксує результати, експортує рейтинги")
Rel(athlete, tempo, "Проходить тестування, переглядає результати")
Rel(sensor, tempo, "Передає телеметрію часу (fullTime, gates)", "Bluetooth LE")
Rel(tempo, email, "Надсилає запити на доставку листів входу", "HTTPS")
Rel(ota, tempo, "Завантажує OTA-оновлення клієнта", "HTTPS")

skinparam legendFontColor #222222
skinparam legendBackgroundColor #FAFAFA
skinparam legendBorderColor #BBBBBB
legend right
  |<#08427B>   | особа (користувач) |
  |<#1168BD>   | наша програмна система |
  |<#999999>   | зовнішня система / пристрій |
endlegend
@enduml
```

Рисунок 3.1 — C4-діаграма контексту системи «Tempo Metrics»

```plantuml
@startuml
!include <C4/C4_Container>
title Діаграма контейнерів (C4, рівень 2): Tempo Metrics із сервером Житомирської політехніки
LAYOUT_TOP_DOWN()
HIDE_STEREOTYPE()

Person(coach, "Тренер", "Керує командами, проводить тестування, експортує аналітику")
Person(athlete, "Спортсмен", "Проходить тестування та переглядає результати")

Boundary(tempo, "Система Tempo Metrics", "програмна система") {
  Container(mobile, "Мобільний клієнт Tempo Metrics", "React Native, TypeScript, Tailwind CSS", "Екрани команд, сесій, тестування, рейтингів; парсинг CSV/XLSX; BLE-адаптер; SyncManager")
  ContainerDb(localStore, "Локальне сховище пристрою", "Offline-first Queue / Storage", "Черга несинхронізованих записів та локальний кеш сесій")
  Container(api, "REST API сервер Політехніки", "Node.js, TypeScript", "Автентифікація, керування командами/гравцями, сесії, результати (is_best), рейтинги та експорт")
  ContainerDb(db, "База даних Політехніки", "Реляційна БД (сервер ЖТДУ)", "Таблиці Teams, Players, Sessions, Results (заміна Supabase)")
}

System_Ext(sensor, "Bluetooth-сенсор часу", "BLE GATT сервіс вимірювання")
System_Ext(email, "Сервіс електронної пошти", "Доставка листів автентифікації")
System_Ext(ota, "Expo Updates (OTA)", "Доставка оновлень бандлу")

Rel(coach, mobile, "Користується")
Rel(athlete, mobile, "Користується")
Rel(sensor, mobile, "Передає час і гейти", "Bluetooth LE")
Rel(mobile, localStore, "Зберігає офлайн-чергу SyncManager", "Local I/O")
Rel(mobile, api, "Викликає ендпоінти та синхронізує чергу", "HTTPS / REST JSON")
Rel(api, db, "Читає та записує сутності", "SQL")
Rel(api, email, "Надсилає листи для входу", "HTTPS")
Rel(ota, mobile, "Перевіряє й завантажує OTA-бандл", "HTTPS")

skinparam legendFontColor #222222
skinparam legendBackgroundColor #FAFAFA
skinparam legendBorderColor #BBBBBB
legend right
  |<#08427B>   | особа (користувач) |
  |<#438DD5>   | контейнер |
  |<#999999>   | зовнішня система / пристрій |
  | - - - | межа програмної системи |
endlegend
@enduml
```

Рисунок 3.2 — C4-діаграма контейнерів системи «Tempo Metrics»

```plantuml
@startuml
!include <C4/C4_Component>
title Діаграма компонентів (C4, рівень 3): модулі REST API сервера Житомирської політехніки
LAYOUT_TOP_DOWN()
HIDE_STEREOTYPE()

Boundary(api, "REST API сервер Житомирської політехніки (Node.js / TypeScript)", "контейнер") {
  Component(analytics, "Модуль «Аналітика та експорт»", "TypeScript module", "Командні й загальні рейтинги, обчислення найкращих спроб (is_best), експорт звітів\nCa = 0, Ce = 3, I = 1,00")
  Component(sessions, "Модуль «Сесії та результати»", "TypeScript module", "Життєвий цикл Sessions, прийом Results (fullTime, gates), синхронізація черги\nCa = 1, Ce = 2, I = 0,67")
  Component(roster, "Модуль «Команди та гравці»", "TypeScript module", "CRUD Teams і Players, валідація пакетного імпорту CSV/XLSX\nCa = 2, Ce = 2, I = 0,50")
  Component(auth, "Модуль «Автентифікація»", "TypeScript module", "Вхід через Email для ролей Тренер/Спортсмен, видача токенів\nCa = 1, Ce = 1, I = 0,50")
  Component(shared, "Модуль «Спільне ядро»", "TypeScript module", "DTO, валідатори, доступ до реляційної БД Політехніки\nCa = 4, Ce = 0, I = 0,00")
}

Rel(analytics, sessions, "Читає підтверджені результати")
Rel(analytics, roster, "Читає склад команд")
Rel(sessions, roster, "Перевіряє належність гравця до команди")
Rel(roster, auth, "Перевіряє права тренера")
Rel(analytics, shared, "Використовує")
Rel(sessions, shared, "Використовує")
Rel(roster, shared, "Використовує")
Rel(auth, shared, "Використовує")

skinparam legendFontColor #222222
skinparam legendBackgroundColor #FAFAFA
skinparam legendBorderColor #BBBBBB
legend right
  |<#85BBF0>   | компонент (модуль) |
  | - - - | межа контейнера |
  | Ca | доцентрові залежності (хто залежить від модуля) |
  | Ce | відцентрові залежності (від кого залежить модуль) |
  | I | нестабільність Ce / (Ca + Ce) |
endlegend
@enduml
```

Рисунок 3.3 — C4-діаграма компонентів REST API сервера ЖТДУ

Узгодженість C4-моделі з розділами 1.3 і 2.3: усі 5 зовнішніх сутностей контексту (`Coach`, `Athlete`, `BluetoothSensor`, `EmailService`, `ExpoUpdates`) відповідають акторам діаграми варіантів використання; контейнери `mobile`, `localStore`, `api`, `db` відповідають компонентам і вузлам розгортання `lab03_components.puml` і `lab03_deployment.puml`.

### 3.4. Метрики якості моделей

Метрики якості розраховано для **остаточної** версії діаграми класів (`models/lab02_classes.puml`, таблиця 3.4). Правила підрахунку: `WMC` — кількість оголошених операцій класу з одиничною вагою 1; `DIT` — глибина дерева спадкування; `NOC` — кількість прямих нащадків; `CBO` — кількість зв'язаних інших класів/інтерфейсів; `RFC` — сума власних операцій та унікальних зовнішніх повідомлень на діаграмах послідовності.

Таблиця 3.4 — Об'єктно-орієнтовані метрики остаточної діаграми класів

| Клас / Інтерфейс | WMC | DIT | NOC | CBO | RFC (за Лаб. 6) |
|---|---|---|---|---|---|
| `User` (abstract) | 2 | 0 | 2 | 0 | — |
| `Coach` | 2 | 1 | 0 | 2 | — |
| `Athlete` | 2 | 1 | 0 | 1 | — |
| `Team` | 2 | 0 | 0 | 3 | — |
| `Player` | 2 | 0 | 0 | 2 | — |
| `TrainingSession` | 15 | 0 | 0 | 3 | 21 (`15` власних + `6` викликів: `Result.initDraft`, `recordMeasurement`, `validate`, `finalize`, `BluetoothSensor.connect`, `SyncManager.enqueue`) |
| `Result` | 5 | 0 | 0 | 3 | 6 (`initDraft`, `recordMeasurement`, `validate`, `finalize`, виклик `LocalStore`) |
| `BluetoothSensor` | 4 | 0 | 0 | 1 | — |
| `SyncManager` | 5 | 0 | 0 | 2 | 8 (`enqueue`, `flush`, виклики `LocalStore` і `Syncable`) |
| `LocalStore` | 5 | 0 | 0 | 3 | — |
| `Syncable` (interface) | 2 | 0 | 0 | 0 | — |

**Цикломатична складність $V(G)$ (двома способами):**
- Діаграма діяльності (`lab04_activity.puml`): 4 вузли розгалуження + 1 = $V(G) = 5$; за формулою графа $E - N + 2P = 24 - 21 + 2 = 5$.
- Діаграма станів (`lab05_training_session_state.puml`): 16 переходів, 10 станів ($N=10$ включно з початковим/кінцевим вузлами станів, $E=16$): за формулою графа $V(G) = E - N + 2P = 16 - 10 + 2 = 8$; другим способом (підрахунок вузлів розгалуження / альтернативних виходів зі станів: `Draft` +1, `Scheduled` +2, `Measuring` +1, `Checking` +2, `Syncing` +1, разом 7 точок рішення): $V(G) = P_{\text{dec}} + 1 = 7 + 1 = 8$ базових шляхів.

**Метрики модулів (C4 рівень 3), ADP та SDP [16]:** `Shared` ($Ca=4, Ce=0, I=0.00$), `Auth` ($Ca=1, Ce=1, I=0.50$), `Roster` ($Ca=2, Ce=2, I=0.50$), `Sessions` ($Ca=1, Ce=2, I=0.67$), `Analytics` ($Ca=0, Ce=3, I=1.00$). Перевірка балансу залежностей: $\sum Ca = 4+1+2+1+0 = 8$ та $\sum Ce = 0+1+2+2+3 = 8$ ($\sum Ca = \sum Ce$). Граф залежностей не містить циклів (**ADP** виконується), а для кожного ребра $A \to B$ маємо $I(A) \ge I(B)$ (**SDP** виконується).

Таблиця 3.5 — Ефект від рефакторингу моделей за метриками («до — після»)

| Пропозиція з Лаб. 9 | Що змінено в остаточних моделях | Метрика до | Метрика після |
|---|---|---|---|
| Розвантажити `TrainingSession` (`WMC = 20`) | Виокремлено класи `SyncManager` і `LocalStore` у `lab02_classes.puml` | `WMC(TrainingSession) = 20` | `WMC(TrainingSession) = 15` (-25 %) |
| Узгодити операції `Result` і `BluetoothSensor` із Лаб. 6 | Додано операції життєвого циклу чернетки та повторного виміру | 4 непов'язані повідомлення в Лаб. 6 | 0 непов'язаних повідомлень (100 % покриття) |
| Уникнути циклів і зростання `Ce` в модулі `Roster` | Винесено `importers.js` як парсер CSV/XLSX усередину модуля | Потенційний ріст `Ce` до 3 | Збережено $I = 0.50$ і DAG (ADP) |

### 3.5. Узгодженість моделей і журнал змін

Комплексну перевірку наскрізної узгодженості всіх моделей системи «Tempo Metrics» зведено в матриці узгодженості (таблиця 3.6) та журналі змін (таблиця 3.7).

Таблиця 3.6 — Матриця наскрізної узгодженості моделей (У1–У16)

| № | Модель А | Модель Б | Правило узгодженості | Статус |
|---|---|---|---|---|
| У1 | Варіанти використання | C4-контекст | Кожен актор — особа чи зовнішня система, і навпаки | Виправлено (запис №1) |
| У2 | Специфікації сценаріїв | Діаграма класів | Ключові іменники — класи чи атрибути | Узгоджено |
| У3 | Діаграма класів | Діаграма об'єктів | Значення відповідають типам, множинності не порушено | Виправлено (запис №2) |
| У4 | Діаграма класів | Компоненти, C4-модулі | Кожен клас належить компоненту/модулю | Узгоджено |
| У5 | Діаграма діяльності | Варіанти використання, класи | Доріжки — актори; об'єктні вузли — стани `Result` | Узгоджено |
| У6 | Діаграма діяльності | BPMN | Завдання й шлюзи відповідають діям і рішенням | Узгоджено |
| У7 | Діаграма станів | Діаграма класів | Стани — значення `SessionStatus`; події — операції класу | Виправлено (запис №3) |
| У8 | Діаграми послідовності | Діаграма класів | Кожне повідомлення — операція класу-отримувача | Виправлено (запис №4) |
| У9 | Діаграми послідовності | Діаграма станів | Послідовність реакцій відповідає переходам `T1`–`T16` | Узгоджено |
| У10 | Діаграми послідовності | ADR-001, контейнери | Синхронні й асинхронні виклики відповідають REST + BLE | Узгоджено |
| У11 | Z / VDM-SL | Класи, стани | Типи, змінні стану й операції відповідають `TrainingSession`/`Result` | Виправлено (запис №5) |
| У12 | Alloy | Z, стани | Інваріант Alloy — інваріант Z; переходи відповідають `T2`–`T15` | Виправлено (запис №6) |
| У13 | Розгортання | `docker-compose.yml`, CI/CD | Вузли й артефакти відповідають сервісам `tempo-web`, `tempo-db` | Виправлено (запис №7) |
| У14 | Метрики | Остаточна діаграма класів | Метрики пораховано після виділення `SyncManager` | Узгоджено |
| У15 | Тест-кейси | Діаграма станів, BPMN | Кожен перехід `T1`–`T16`, `I1` і виходи шлюзів покрито | Узгоджено |
| У16 | Код прототипу | Усі моделі | Сутність `BLE_CONFIG`, стани, `is_best`, інваріанти збігаються | Виправлено (записи №8–10) |

Таблиця 3.7 — Журнал змін моделей системи «Tempo Metrics»

| № | Зміна | Модель | Причина | Де виявлено |
|---|---|---|---|---|
| 1 | Вилучено `PolyAPI` із зовнішніх акторів | `lab01_usecase.puml` | REST API ЖТДУ є частиною системи за C4-контекстом | Аудит Лаб. 1 ↔ Лаб. 9 |
| 2 | Уніфіковано ідентифікатори латиницею (`PascalCase`/`camelCase`) | Усі `.puml`, Z, VDM-SL, Alloy | Вимога У16 та єдине іменування з кодом | Аудит перед складанням курсової |
| 3 | Додано `updateSensorStatus(status)` до `TrainingSession` | `lab02_classes.puml` | Внутрішній перехід `I1` діаграми станів не мав операції | Звірка Лаб. 2 ↔ Лаб. 5 |
| 4 | Додано операції чернетки `Result`, `BluetoothSensor.connect()`, `LocalStore` | `lab02_classes.puml`, `lab06_sequence_*` | Повідомлення діаграм послідовності не мали методів у класах | Звірка Лаб. 6 (У8) |
| 5 | Синхронізовано множину станів `Draft`..`Cancelled` у Z/VDM-SL | `lab07_spec_z.txt`, `lab07_spec.vdmsl` | Відсутність станів `Scheduled`, `Preparing`, `Cancelled` | Звірка Лаб. 5 ↔ Лаб. 7 |
| 6 | Виправлено порядок переходів `Checking → Syncing → PendingSync` в Alloy | `lab08_dynamic.als` | У попередній версії стани `Syncing` і `PendingSync` були переставлені | Звірка Лаб. 5 ↔ Лаб. 8 |
| 7 | Оновлено вузли розгортання під `tempo-web` і `tempo-db` | `lab03_deployment.puml` | Впровадження ADR-001 і `docker-compose.yml` замість Supabase | Лаб. 9, Лаб. 11 |
| 8 | Виділено `SyncManager` і `LocalStore` із `TrainingSession` | `lab02_classes.puml` | Зниження `WMC` із 20 до 15 за рекомендацією метрик | Лаб. 9 (метрики) |
| 9 | Уточнено правило `isBest`: при рівності `fullTime` позначається лише 1 запис | `store.js`, `lab08_static.als` | Контрприклад `DistinctTimesInSession` в Alloy | Лаб. 8 + тестування Лаб. 11 |
| 10 | Додано перевірку інваріанта `fullTime > 0` та блокування `Completed`/`Cancelled` | `store.js`, `uc.test.mjs` | Синхронізація коду прототипу з інваріантами Z і тестами `ТК-11` | Лаб. 11 (циклічне проєктування) |

### Висновки до розділу 3

У розділі 3 формалізовано 5 бізнес-правил у Z і VDM-SL, перевірено 10 властивостей безпеки, досяжності та живучості в Alloy 6 (із розбором контрприкладу `DistinctTimesInSession`), зафіксовано архітектурне рішення ADR-001 та C4-діаграми без порушень ADP/SDP, знижено складність `TrainingSession` (`WMC` з 20 до 15) і підтверджено наскрізну узгодженість 16 правилами та 10 записами журналу змін.

---

## Розділ 4. Реалізація, тестування на основі моделей і CI/CD

### 4.1. Тест-кейси на основі моделей

На основі нумерованої діаграми станів (`models/lab10_states_numbered.puml`) та BPMN-моделі (`models/lab10_tempo_process.bpmn`) із застосуванням методів тестування на основі моделей [8] побудовано таблицю «стан × подія» (таблиця 4.1) і 14 тест-кейсів `ТК-01`–`ТК-14` (`models/lab10_test_cases.csv`), що перевищує цикломатичну складність $V(G) = 8$.

Таблиця 4.1 — Матриця переходів «стан × подія» класу `TrainingSession`

| Стан \ Подія | `schedule()` | `start()` | `onSensorReady()` | `recordResult()` | `rejectMeasurement()` | `confirmResults()` | `onSyncTimeout()` | `onConnectionRestored()` | `confirmSync()` | `pause()` | `resume()` |
|---|---|---|---|---|---|---|---|---|---|---|---|
| `Draft` | `Scheduled` (T2) | — | — | — | — | — | — | — | — | — | — |
| `Scheduled` | — | `Preparing` (T4) | — | — | — | — | — | — | — | — | — |
| `Preparing` | — | — | `Measuring` (T6) | — | — | — | — | — | — | — | — |
| `Measuring` | — | — | — | `Checking` (T7) | — | — | — | — | — | `Paused` (T13) | — |
| `Checking` | — | — | — | — | `Measuring` (T8, `<3`) / `Cancelled` (T10) | `Syncing` (T9) | — | — | — | — | — |
| `Syncing` | — | — | — | — | — | — | `PendingSync` (T11) | — | `Completed` (T15) | — | — |
| `PendingSync` | — | — | — | — | — | — | — | `Syncing` (T12) | — | — | — |
| `Paused` | — | — | — | — | — | — | — | — | — | — | `H*` (T14) |

У набір включено 3 граничні тести (`ТК-06` для `attempts = 2 < 3`, `ТК-07` для `attempts = 3`, `ТК-08` для відсутньої команди), тест внутрішнього переходу `ТК-09` (`I1`), 4 негативні тести прихованих шляхів (`ТК-10`–`ТК-12`, `ТК-14`) та 4 сценарні тести BPMN у форматі «Дано — Коли — Тоді», що покривають кожен вихід шлюзів `Gw_ValidResult`, `Gw_Online` та межовий таймер `Timer_BleTimeout`. Повну таблицю тест-кейсів і матрицю покриття наведено в додатку Д.

### 4.2. Правила для ШІ-агента і генерування коду

Для підтримання узгодженості між моделями та кодом прототипу створено файл правил [AGENTS.md](../lab11/prototype/AGENTS.md), який визначає:
1. **Джерела істини:** `coursework/models/*.puml`, `.txt`, `.als`, `ADR-001_ztu_rest_api.md` (зміни спочатку вносяться в моделі, потім у код).
2. **Відображення елементів моделей у код** (таблиця 4.2).
3. **Обов'язкову перевірку перед комітом:** прогін `node --test tests/uc.test.mjs tests/lab10.test.mjs`.

Таблиця 4.2 — Відображення елементів моделей у код прототипу (`lab11/prototype/`)

| Елемент моделі | Відображення в коді (`ES Modules`) |
|---|---|
| Класи `User`, `Coach`, `Athlete` | Класи `User`, `Coach`, `Athlete` у `src/domain.js`, метод `TempoMetricsApp.loginWithEmail()` у `src/store.js` |
| Класи `Team`, `Player`, інтерфейс `Syncable` | Класи `Team`, `Player`, `Syncable` у `src/domain.js`, методи CRUD та імпорту в `src/store.js`, `src/importers.js` |
| Клас `TrainingSession` і стани `SessionStatus` (`Draft`..`Cancelled`, `InProgress`) | Клас `TrainingSession` (`TrainingSessionStateMachine`) і константа `SessionStatus` у `src/domain.js` |
| Клас `Result` та інваріанти | Клас `Result` (`ResultEntity`) у `src/domain.js`, методи `simulateBluetoothMeasurement()`, `confirmPendingMeasurement()`, `_recalculateIsBest()` у `src/store.js` |
| Клас `BluetoothSensor` і конфігурація | Клас `BluetoothSensor` у `src/domain.js` і константа `BLE_CONFIG` (`STM32BLE`, 5 гейтів, `MTU 256`) у `src/store.js` |
| Класи `SyncManager` і `LocalStore` | Класи `SyncManager` і `LocalStore` (`MemoryStorageAdapter`) у `src/syncManager.js` |

Ключовий фрагмент реалізації інваріантів вимірювання та перерахунку `is_best` у `lab11/prototype/src/store.js`:

```javascript
if (!Number.isFinite(fullTime) || fullTime <= 0) {
  throw new Error('Час вимірювання має бути додатнім (fullTime > 0)');
}
// Унікальність is_best на гравця навіть при однаковому часі (висновок Alloy)
const minTime = Math.min(...playerResults.map((r) => r.fullTime));
let marked = false;
for (const r of playerResults) {
  if (r.fullTime === minTime && !marked) { r.is_best = true; marked = true; }
  else { r.is_best = false; }
}
```

Під час рецензування згенерованого ШІ коду виявлено та виправлено 5 дефектів (таблиця 4.3).

Таблиця 4.3 — Дефекти згенерованого коду, виявлені та виправлені під час реалізації

| № | Дефект | Як виявлено | Виправлення |
|---|---|---|---|
| 1 | При однаковому `fullTime` два результати отримували `is_best: true` | Перевірка проти контрприкладу Alloy (`DistinctTimesInSession`) | Додано прапорець `marked` у `_recalculateIsBest()` |
| 2 | Відсутня валідація `fullTime <= 0` у симуляторі BLE | Звірка з інваріантом Z (`first(measurement r) > 0`) | Додано явну перевірку та виняток у `store.js` |
| 3 | Парсер `.xlsx` не працював одночасно у браузері й Node.js | Запуск автотесту `UC3 + UC5` у `node --test` | Додано гілку `DecompressionStream` / `node:zlib` у `importers.js` |
| 4 | Дизайн прототипу не відповідав брендбуку «Tempo Metrics» | Порівняння з `tailwind.config.js` реального проєкту | Перенесено палітру `#0A0A0A`/`#FF6D00`, шрифти `Unbounded`/`Evolventa` та SVG |
| 5 | Не блокувалися вимірювання для скасованої сесії | Аудит прихованих шляхів `T3`/`T5`/`T10` | Розширено умову блокування на `Завершена` і `Скасована` |

### 4.3. Автоматизовані тести

Прототип `lab11/prototype/` оснащено набором автоматизованих тестів у файлах [tests/uc.test.mjs](../lab11/prototype/tests/uc.test.mjs) (12 сценаріїв) та [tests/lab10.test.mjs](../lab11/prototype/tests/lab10.test.mjs) (14 тест-кейсів `ТК-01`–`ТК-14` + 1 тест інваріантів `Result`) на базі вбудованого раннера `node --test` (Node.js 22) [15]. Набір покриває всі 12 варіантів використання (`UC1`–`UC12`), усі 10 станів `SessionStatus` (`Draft`..`Cancelled`, включно зі складеним `InProgress`), альтернативний потік відхилення виміру до межі `attempts = 3`, перевірку інваріантів (`fullTime > 0`, унікальність `is_best`), блокування завершеної сесії, механізм підписок `SyncManager.subscribe()` і відповідність усіх доменних класів (`User`, `Coach`, `Athlete`, `Team`, `Player`, `TrainingSession`, `Result`, `BluetoothSensor`, `SyncManager`, `LocalStore`, `Syncable`).

Результат локального прогону команди `node --test tests/uc.test.mjs tests/lab10.test.mjs`: **27/27 тестів пройдено (`pass 27`, `fail 0`, `skipped 0`)** за 178 мс.

### 4.4. Модель розгортання й конвеєр CI/CD

Для відтворюваного збирання та розгортання створено [13, 14]:
- багатоетапний [Dockerfile](../lab11/prototype/Dockerfile) (етап 1 `node:22-alpine` проганяє `node --test tests/uc.test.mjs tests/lab10.test.mjs`; етап 2 `nginx:1.27-alpine` розгортає статичний прототип із `HEALTHCHECK`);
- [docker-compose.yml](../lab11/prototype/docker-compose.yml) із двома сервісами відповідно до C4-діаграми контейнерів: `tempo-web` (порт `8080:80`) та `tempo-db` (`postgres:16-alpine` з healthcheck `pg_isready`, томом `tempo_pgdata` і змінною середовища `${TEMPO_DB_PASSWORD}` без захардкодженого пароля);
- **основна реалізація системи** — інтерактивний прототип на **Node.js 22 (ES Modules)** у [lab11/prototype/](../lab11/prototype/) (27/27 автотестів, покриття рядків `93.22 %`); допоміжні Java 21-модулі в `lab11/src/` слугують лише для дублюючої перевірки скінченного автомата;
- кореневий конвеєр [.gitlab-ci.yml](../.gitlab-ci.yml) та [lab11/.gitlab-ci.yml](../lab11/.gitlab-ci.yml) на базі `node:22-alpine` із трьома етапами (`stages: [build, test, deploy]`):
  - `build`: синтаксична перевірка всіх ES-модулів (`node --check src/*.js`);
  - `test`: запуск `node --test --experimental-test-coverage` із генерацією JUnit-звіту (`reports/junit.xml`), LCOV і Cobertura (`scripts/lcov-to-cobertura.mjs`) та виправленим регулярним виразом покриття `coverage: '/all files[^|]*\|\s*(\d+(?:\.\d+)?)/'` (одне розділення `|` захоплює відсоток покриття рядків `93.22 %`);
  - `pages`: публікація статичного прототипу `lab11/prototype/` у `public/` на GitLab Pages;
- додатковий робочий процес [.github/workflows/ci.yml](../.github/workflows/ci.yml) для дзеркала GitHub (`RuslanTsri/MAPZ`).

Статус конвеєрів GitLab (`https://gitlab.com/ipz234_tsri/mapz/-/pipelines`): **успішно виконано (`success`)**, актуальний Node-конвеєр **`#3208515758`** (`https://gitlab.com/ipz234_tsri/mapz/-/pipelines/3208515758`, коміт `ca3265c`, 27/27 тестів, покриття рядків **`93.22 %`**). Паралельний конвеєр GitHub Actions (`https://github.com/RuslanTsri/MAPZ/actions/runs/49837059097`, запуск **`#49837059097`**) також завершено зі статусом **`success`** (`Node.js 22`). Локальну й CI-працездатність тестів у середовищі `Node.js 22` підтверджено повністю (`27/27`, `fail 0`).

### 4.5. Наскрізна простежуваність «вимога → модель → специфікація → код → тест → конвеєр»

> **Примітка щодо меж публікації коду (MVP та NDA):** виробничий код мобільного застосунку (`React Native / Expo`), серверної частини REST API ЖТДУ (`Participant_API`), міграцій PostgreSQL та апаратної прошивки BLE-датчика (`STM32BLE`) належить до закритого MVP-продукту й **не підлягає публікації у відкритому репозиторії та звіті згідно з умовами NDA**. Для верифікації всіх моделей, бізнес-правил, скінченного автомата та офлайн-синхронізації в репозиторії надано відкритий інтерактивний прототип [lab11/prototype/](../lab11/prototype/) (та допоміжну Java-перевірку автомата в `lab11/src/`), який повністю відтворює доменну логіку MVP.

Наскрізна простежуваність елементів системи представлена в таблиці 4.4 (повна версія на 15 ланцюжків).

Таблиця 4.4 — Матриця наскрізної простежуваності

| Вимога | Модель UML / BPMN | Формальна специфікація | Код (`lab11/prototype/`) | Тест (`uc.test.mjs`, `lab10.test.mjs`) | Конвеєр |
|---|---|---|---|---|---|
| UC1 «Sign in via Email» | `lab01_usecase.puml`, `User`, `Coach`, `Athlete` | `TestingRegistry.sessionTeam` | `User`, `Coach`, `Athlete` (`domain.js`), `TempoMetricsApp.loginWithEmail()` (`store.js`) | `UC1: Вхід через Email`, тест класів `lab02 + lab05` | `test` |
| UC2 «Manage Teams» | Клас `Team`, `Team ..\|> Syncable` | `CreateSession (T1)` | `Team`, `Syncable` (`domain.js`), `createTeam()`, `updateTeam()`, `deleteTeam()` (`store.js`) | `UC2: Керування командами`, тест класів | `test` |
| UC3–UC4 «Import CSV» | `UC4 -\|> UC3`, `Player` | — | `Player` (`domain.js`), `parseCsvRows()` (`importers.js`), `commitImportedPlayers()` (`store.js`) | `UC3 + UC4: Імпорт із CSV` | `test` |
| UC5 «Import XLSX» | `UC5 -\|> UC3`, `Player` | — | `Player` (`domain.js`), `parseXlsxRows()` (`importers.js`) | `UC3 + UC5: Імпорт із XLSX` | `test` |
| UC6 «Create Session» | `TrainingSession`, стани `Draft` → `Scheduled`, перехід `T1` | `CreateSession` (Z / VDM-SL) | `TrainingSession`, `SessionStatus.DRAFT`, `SessionStatus.SCHEDULED` (`domain.js`), `createSession()` (`store.js`) | `ТК-01`, `UC6 + UC7 + UC8` | `test` |
| UC7–UC8 «BLE Testing» | `BluetoothSensor`, `InProgress` (`Preparing`, `Measuring`), `lab06_sequence_a` | `RecordMeasurement` (Z/VDM/Alloy) | `BluetoothSensor`, `SessionStatus.IN_PROGRESS`, `PREPARING`, `MEASURING` (`domain.js`), `simulateBluetoothMeasurement()`, `BLE_CONFIG` (`store.js`) | `ТК-01`, `UC6 + UC7 + UC8`, тест класів | `test` |
| БП2 «`fullTime > 0`» | `Result.fullTime`, `validate()` | Інваріант `FullTime > 0` (Z/VDM/Alloy) | `Result.validate()` (`domain.js`), перевірка `fullTime <= 0` (`store.js`) | `Доменний інваріант Result`, `Інваріанти` | `test` |
| БП3 «`attempts < 3`» | Переходи `T8`, `T10`, `Gw_ValidResult` | `attempts <= maxAttempts`, `AttemptsAtMostThree` | `TrainingSession.rejectMeasurement()`, `cancelWithoutResults()` (`domain.js`), `rejectPendingMeasurement()` (`store.js`) | `ТК-05`–`ТК-07`, `UC7: ліміт 3 спроб` | `test` |
| БП5 «Унікальність `isBest`» | `Result.isBest` | `bestResult : (SESSION×PLAYER) ⤔ RESULT` | `Result.finalize()` (`domain.js`), `_recalculateIsBest()` (`store.js`) | `Інваріанти: унікальність is_best` | `test` |
| БП4 «Завершена сесія» | Стани `Completed`, `Cancelled`, перехід `T15` | `status s = COMPLETED ⇒ r ∈ synced` | `SessionStatus.COMPLETED`, `CANCELLED` (`domain.js`), блокування у `simulateBluetoothMeasurement()` (`store.js`) | `ТК-11`, `Інваріанти: блокування завершеної` | `test` |
| UC9 «Rankings» | `Coach.exportAnalytics()`, `Result` | `GetSessionResults` (Ξ-запит Z), `bestInSet` | `Coach.exportAnalytics()` (`domain.js`), `getRankings()` (`store.js`) | `UC9 + UC10` | `test` |
| UC10 «Export Analytics» | `UC10 .> UC9 <<extend>>` | — | `exportAnalytics()` CSV/JSON (`store.js`) | `UC9 + UC10` | `test` |
| UC11 «Offline Sync» | `SyncManager`, `LocalStore`, `PendingSync`, `T11`/`T12`, `lab06_sequence_b` | `onSyncTimeout`, `onConnectionRestored` (Alloy) | `SyncManager`, `SyncManager.subscribe()`, `LocalStore` (`syncManager.js`), `SessionStatus.PENDING_SYNC` (`domain.js`) | `ТК-02`, `UC11` | `test` |
| UC12 «OTA Updates» | `ExpoUpdates`, `opt` у `lab06_sequence_b` | — | `checkOtaUpdates()`, `applyOtaUpdate()` (`store.js`) | `UC12: OTA Expo Updates` | `test` |
| Розгортання Docker | `lab03_deployment.puml`, C4 `Containers` | — | `Dockerfile`, `docker-compose.yml` (`lab11/prototype/`) | перевірка `HEALTHCHECK` контейнера | `pages` / Docker |

### 4.6. Циклічне проєктування: зміни моделей за результатами реалізації

Під час перенесення стилів і доменної логіки з основного мобільного застосунку («Tempo Metrics» у `C:\Dev\my-app`) та реалізації веб-прототипу виявлено й усунено 3 розбіжності, які повернуто в остаточні моделі:
1. У моделі Лаб. 2 атрибут найкращого результату називався `isBest`, тоді як у реальному REST API та прототипі JSON-поле має вигляд `is_best` — у діаграмі класів і таблиці відображення зафіксовано `isBest` як доменний атрибут із JSON-мапінгом `is_best`.
2. У реальному `BLE_CONFIG` сенсор має префікс `STM32BLE`, 5 очікуваних каналів і `MTU 256` — ці параметри додано в артефакт сенсора на діаграмі розгортання `lab03_deployment.puml`.
3. У реальному `SyncManager` реалізовано патерн спостерігача `subscribe()` і `getPendingCount()` для реактивного оновлення інтерфейсу — відповідні операції та зв'язок із `LocalStore` зафіксовано в остаточній діаграмі класів.

### Висновки до розділу 4

У розділі 4 побудовано матрицю «стан × подія», 14 тест-кейсів (понад $V(G)=8$), правила `AGENTS.md`, виправлено 5 дефектів згенерованого ШІ коду, підтверджено проходження 27/27 автотестів прототипу, створено багатоетапний `Dockerfile`, `docker-compose.yml` і конвеєр `.gitlab-ci.yml`, а також забезпечено наскрізну простежуваність без «мертвих» посилань.

---

## Висновки

У ході курсової роботи виконано повний цикл моделювання, формальної верифікації, архітектурного проєктування та реалізації програмної системи спортивних тестувань «Tempo Metrics»:
1. За **задачею 1** проаналізовано предметну область, узгоджено 5 акторів (усунено помилкове винесення власного REST API за межі системи), формалізовано 12 варіантів використання (`UC1`–`UC12`) і 3 вимірювані сценарії атрибутів якості.
2. За **задачами 2–3** побудовано й уніфіковано латиницею 8 структурних і поведінкових моделей UML 2.5.1 (10 класів та 1 інтерфейс, 10 станів `TrainingSession`, 16 нумерованих переходів `T1`–`T16`) та багатопулову модель бізнес-процесу BPMN 2.0 із 8 потоками повідомлень і гарантованим виходом циклу (`attempts < 3`).
3. За **задачами 4–5** розроблено формальні специфікації в Z та VDM-SL (5 бізнес-правил, 4 обов'язки доведення) й виконано перевірку в Alloy 6 (включно з досяжністю всіх 10 станів і мутаційним експериментом `lab08_dynamic_mutant.als`); контрприклад `DistinctTimesInSession` дозволив вчасно уточнити правило унікальності `isBest` при рівності часів.
4. За **задачами 6–7** зафіксовано архітектурне рішення ADR-001 (модульний моноліт на сервері ЖТДУ замість Supabase), побудовано 3 рівні C4-моделі без циклів залежностей (`ADP`, `SDP` виконуються), знижено складність `TrainingSession` (`WMC` з 20 до 15) і зафіксовано 10 змін у журналі змін.
5. За **задачею 8** розроблено 14 тест-кейсів ($\ge V(G)=8$), оновлено інтерактивний веб-прототип із реальною дизайн-системою «Tempo Metrics» (`Unbounded`, `#FF6D00`), підтверджено проходження 27/27 автотестів у `Node.js 22`, підготовлено `Dockerfile`, `docker-compose.yml` і `.gitlab-ci.yml`.

**Роль штучного інтелекту:** ШІ застосовувався для генерації чернеток PlantUML-діаграм, XML-схеми BPMN, шаблонів прототипу й тестів. Водночас усі результати перевірено вручну: виявлено й виправлено 5 дефектів (дублювання `is_best`, відсутність валідації `fullTime <= 0`, несумісність парсера `.xlsx` між браузером і Node.js, розбіжність палітри, неповне блокування скасованих сесій) та 10 міжмодельних невідповідностей.

**Обмеження й подальший розвиток:** веб-прототип імітує REST API локально через `MemoryStorageAdapter`/`localStorage` і симулює `STM32BLE`; подальшим кроком у дипломному проєкті є підключення прототипу до розгорнутого бекенду на сервері ЖТДУ в межах `docker-compose.yml`.

---

## Список використаних джерел

1. Власенко О. В. Матеріали лекцій 1–15 і методичні рекомендації до лабораторних робіт 1–11 курсу «Моделювання та аналіз програмного забезпечення» / О. В. Власенко. — Житомир : ДУ «Житомирська політехніка», 2026.
2. ДСТУ 3008:2015. Інформація та документація. Звіти у сфері науки і техніки. Структура та правила оформлювання. — Київ : ДП «УкрНДНЦ», 2016. — 26 с.
3. ДСТУ 8302:2015. Інформація та документація. Бібліографічне посилання. Загальні положення та правила складання. — Київ : ДП «УкрНДНЦ», 2016. — 17 с.
4. Object Management Group. OMG Unified Modeling Language (UML) Specification, version 2.5.1 [Електронний ресурс]. — 2017. — Режим доступу: https://www.omg.org/spec/UML/2.5.1/.
5. Object Management Group. Business Process Model and Notation (BPMN), version 2.0.2 [Електронний ресурс]. — 2014. — Режим доступу: https://www.omg.org/spec/BPMN/2.0.2/.
6. Jackson D. Software Abstractions: Logic, Language, and Analysis / Daniel Jackson. — Revised ed. — Cambridge : MIT Press, 2012. — 366 p.
7. Bass L. Software Architecture in Practice / Len Bass, Paul Clements, Rick Kazman. — 4th ed. — Boston : Addison-Wesley, 2021. — 464 p.
8. Utting M. Practical Model-Based Testing: A Tools Approach / Mark Utting, Bruno Legeard. — San Francisco : Morgan Kaufmann, 2007. — 432 p.
9. Alloy Documentation. Alloy 6 Language Reference [Електронний ресурс]. — Режим доступу: https://alloytools.org/documentation.html.
10. PlantUML Official Documentation. Language Reference Guide [Електронний ресурс]. — Режим доступу: https://plantuml.com/guide.
11. C4-PlantUML. C4 Model Extension for PlantUML [Електронний ресурс]. — Режим доступу: https://github.com/plantuml-stdlib/C4-PlantUML.
12. Camunda Platform 8 Docs. BPMN 2.0 Modeling Reference [Електронний ресурс]. — Режим доступу: https://docs.camunda.io/.
13. GitLab CI/CD Documentation. `.gitlab-ci.yml` Keyword Reference [Електронний ресурс]. — Режим доступу: https://docs.gitlab.com/ee/ci/yaml/.
14. Docker Documentation. Multi-stage builds & Docker Compose [Електронний ресурс]. — Режим доступу: https://docs.docker.com/.
15. Node.js v22 Documentation. Test runner (`node:test`) [Електронний ресурс]. — Режим доступу: https://nodejs.org/api/test.html.
16. Martin R. C. Clean Architecture: A Craftsman's Guide to Software Structure and Design / Robert C. Martin. — Boston : Prentice Hall, 2017. — 432 p.

---

## Додаток А. Перелік файлів репозиторію

- **Основний репозиторій:** https://github.com/RuslanTsri/MAPZ (та GitLab `https://gitlab.com/ipz234_tsri/mapz`)
- **Гілка:** `main` · **Прототип та тести:** `lab11/prototype/` (27/27 тестів `node --test` пройдено)
- **Відеозахист:** https://youtu.be/dZH62ENx3BY

| Шлях у репозиторії | Призначення |
|---|---|
| `coursework/coursework_report.md` | Пояснювальна записка до курсової роботи (джерело істини) |
| `coursework/README.md` | Інструкція збирання PDF, посилання та параметри перевірки |
| `coursework/models/lab01_usecase.puml` | Остаточна діаграма варіантів використання (`UC1`–`UC12`) |
| `coursework/models/lab02_classes.puml` | Остаточна діаграма класів (10 класів, `Syncable`, 4 переліки) |
| `coursework/models/lab03_objects.puml` | Діаграма об'єктів завершеної сесії |
| `coursework/models/lab03_components.puml` | Діаграма компонентів клієнта та сервера ЖТДУ |
| `coursework/models/lab03_deployment.puml` | Остаточна діаграма розгортання (`Docker` + `ADR-001`) |
| `coursework/models/lab04_activity.puml` | Діаграма діяльності проведення забігу та синхронізації |
| `coursework/models/lab05_training_session_state.puml` | Діаграма станів `TrainingSession` (`T1`–`T16`, `I1`, `H*`) |
| `coursework/models/lab06_sequence_a.puml` | Діаграма послідовності `UC7/UC8` |
| `coursework/models/lab06_sequence_b.puml` | Діаграма послідовності `UC11` |
| `coursework/models/lab07_spec_z.txt` | Повна формальна Z-специфікація |
| `coursework/models/lab07_spec.vdmsl` | Повна формальна VDM-SL специфікація |
| `coursework/models/lab08_static.als` | Статична Alloy-модель |
| `coursework/models/lab08_dynamic.als` | Динамічна Alloy 6-модель |
| `coursework/models/lab09_context.puml` | C4-діаграма контексту |
| `coursework/models/lab09_containers.puml` | C4-діаграма контейнерів |
| `coursework/models/lab09_modules.puml` | C4-діаграма компонентів REST API |
| `coursework/models/ADR-001_ztu_rest_api.md` | Архітектурне рішення ADR-001 |
| `coursework/models/lab10_tempo_process.bpmn` | BPMN 2.0-модель процесу |
| `coursework/models/lab10_states_numbered.puml` | Нумерована діаграма станів для тест-кейсів |
| `coursework/models/lab10_test_cases.csv` | Таблиця тест-кейсів (`ТК-01`–`ТК-14`) |
| `lab11/prototype/` | Інтерактивний веб-прототип (`index.html`, `src/`, `tests/uc.test.mjs`) |
| `lab11/prototype/AGENTS.md` | Правила для ШІ-агента |
| `lab11/prototype/Dockerfile`, `docker-compose.yml` | Багатоетапне збирання та оркестрація сервісів |
| `.gitlab-ci.yml`, `.github/workflows/ci.yml` | Конвеєри CI/CD |

---

## Додаток Б. Повні текстові специфікації варіантів використання

### Специфікація UC3 (+ UC4, UC5): Import Players List (CSV / XLSX)
- **Актори:** `Coach` (основний).
- **Передумови:** тренер авторизований (`UC1`), існує цільова команда (`UC2`).
- **Постумови:** валідні рядки додано до `Player` обраної команди, некоректні рядки відхилено з поясненням.
- **Основний потік:**
  1. Тренер обирає команду призначення та завантажує файл `.csv` (`UC4`) або `.xlsx` (`UC5`).
  2. Система розбирає файл (`parseCsvRows` або ZIP+XML `parseXlsxRows`).
  3. Валідатор `validatePlayerImportRows` перевіряє ПІБ, ігровий номер та позицію кожного рядка.
  4. Система відображає попередній перегляд: кількість валідних і помилкових рядків.
  5. Тренер підтверджує імпорт валідних записів (`commitImportedPlayers`).
  6. Система зберігає гравців і ставить пакет у `SyncManager`.
- **Альтернативні потоки:** у файлі є некоректні рядки — система формує список помилок із номерами рядків і дозволяє імпортувати лише валідні.
- **Винятки:** пошкоджений архів `.xlsx` або порожній файл — відображення повідомлення про помилку формату.

### Специфікація UC11: Sync Data with REST API
- **Актори:** `Coach`, `Athlete` (основні).
- **Передумови:** у `LocalStore` є черги несинхронізованих змін (`PENDING_SYNC` / `QUEUED`).
- **Постумови:** усі доставлені записи позначені `SYNCED`, черга `SyncManager` очищена.
- **Основний потік:**
  1. Клієнт виявляє наявність інтернету або тренер натискає «Синхронізувати».
  2. `SyncManager.flush()` зчитує чергу з `LocalStore.getQueue()`.
  3. Кожен елемент пакується через `Syncable.buildPayload()`.
  4. Система надсилає HTTPS `POST /api/sync` на REST API сервера ЖТДУ.
  5. Сервер повертає `200 {acceptedIds}`.
  6. `SyncManager` викликає `LocalStore.markSynced(acceptedIds)` і `confirmSync()`.
- **Альтернативні потоки:** при `timeout` / `503` запис залишається в черзі, сесія лишається в `PendingSync`.

---

## Додаток В. Повна Z-специфікація та VDM-SL

Повні тексти специфікацій містяться у файлах [lab07_spec_z.txt](models/lab07_spec_z.txt) та [lab07_spec.vdmsl](models/lab07_spec.vdmsl). Ключові інваріанти й операції наведено в підрозділі 3.1; у VDM-SL специфікації також визначено типи `FullTime` (`t > 0 and t <= 100000`), `GatesCount` (`g <= MAX_GATES`), функції `sessionResults`, `bestInSet` та операції `CreateSession`, `RecordMeasurement`, `ConfirmResults`, `ConfirmSync`.

---

## Додаток Г. Alloy-моделі та текстові контрприклади

Повні тексти моделей містяться у файлах [lab08_static.als](models/lab08_static.als) та [lab08_dynamic.als](models/lab08_dynamic.als).

**Текстовий контрприклад команди `check DistinctTimesInSession for 4 but 7 Int expect 1`:**
```text
Executing "Check DistinctTimesInSession for 4 but 7 Int expect 1"
   Solver=sat4j Maxvars=312 Clauses=741
   Counterexample found. Assertion is invalid.
   ---INSTANCE---
   this/Coach = {Coach$0}
   this/Athlete = {Athlete$0, Athlete$1}
   this/BluetoothSensor = {BluetoothSensor$0}
   this/Team = {Team$0}
   this/TrainingSession = {TrainingSession$0}
   this/Result = {Result$0, Result$1}
   TrainingSession$0.results = {Result$0, Result$1}
   Result$0.player = Athlete$0, Result$0.fullTime = 4, Result$0.gatesCount = 4
   Result$1.player = Athlete$1, Result$1.fullTime = 4, Result$1.gatesCount = 4
```
*Висновок:* двоє різних гравців в одній сесії можуть показати однаковий час `4`, тому обмеження унікальності часу не є інваріантом домену, а логіка вибору `isBest` має коректно обробляти рівність значень.

---

## Додаток Д. Таблиця тест-кейсів і матриця покриття

Повна таблиця тест-кейсів зберігається в [lab10_test_cases.csv](models/lab10_test_cases.csv). Матриця покриття переходів `T1`–`T16` та `I1`:
- `ТК-01`: `T1, T2, T4, T6, T7, T9, T15, T16`
- `ТК-02`: `T11, T12, T15`
- `ТК-03`: `T13, T14`
- `ТК-04`: `T2, T5`
- `ТК-05`: `T7, T8, T9`
- `ТК-06`, `ТК-07`: `T8` (`attempts = 2 < 3`), `T10` (`attempts = 3`)
- `ТК-08`: `T4` (хибна охоронна умова `team == null`)
- `ТК-09`: `I1` (внутрішній перехід `updateSensorStatus`)
- `ТК-10`–`ТК-12`, `ТК-14`: негативні тести прихованих шляхів
- `ТК-13`: `T3`

---

## Додаток Е. Повна таблиця простежуваності

Повна таблиця простежуваності на 15+ наскрізних ланцюжків від вимог до конвеєра наведена в підрозділі 4.5 (таблиця 4.4) і включає всі варіанти використання `UC1`–`UC12`, бізнес-правила `БП2`–`БП5` та розгортання Docker.

---

## Додаток Ж. Конфігураційні файли (`AGENTS.md`, Docker, CI/CD)

- Правила для ШІ-агента: [lab11/prototype/AGENTS.md](../lab11/prototype/AGENTS.md)
- Багатоетапне збирання: [lab11/prototype/Dockerfile](../lab11/prototype/Dockerfile) (`node:22-alpine` для тестів + `nginx:1.27-alpine` для роздачі з `HEALTHCHECK`)
- Оркестрація контейнерів: [lab11/prototype/docker-compose.yml](../lab11/prototype/docker-compose.yml) (`tempo-web` + `tempo-db` PostgreSQL 16)
- Конвеєр GitLab CI/CD: [.gitlab-ci.yml](../.gitlab-ci.yml) (етапи `build`, `test`, `deploy`)

---

## Додаток И. Зведений протокол використання ШІ

| № | Етап / Лабораторна | Що запитувалося в ШІ | Що прийнято / змінено / відкинуто вручну |
|---|---|---|---|
| 1 | Лаб. 1–2 (UML) | Чернетки `usecase` та `classes` | Вилучено `PolyAPI` із зовнішніх акторів; переведено назви на латиницю; додано `SyncManager` і `LocalStore` |
| 2 | Лаб. 4–6 (поведінка) | Сценарії `activity`, `state`, `sequence` | Звірено кожне повідомлення Лаб. 6 із методами Лаб. 2; додано `updateSensorStatus` для `I1` |
| 3 | Лаб. 7 (Z, VDM-SL) | Формалізація 5 бізнес-правил | Доповнено перелік станів `SessionStatus` (`SCHEDULED`, `PREPARING`, `CANCELLED`) |
| 4 | Лаб. 8 (Alloy 6) | Динамічна модель і `Fairness` | Виправлено порядок переходів `Syncing ↔ PendingSync`; перевірено контрприклад `DistinctTimesInSession` |
| 5 | Лаб. 9 (C4, метрики) | C4-діаграми, ADR-001, метрики CK | Перераховано `WMC(TrainingSession)` після рефакторингу (20 → 15) |
| 6 | Лаб. 10 (BPMN, тести) | BPMN 2.0 XML і 14 тест-кейсів | Перейменовано файл на `lab10_tempo_process.bpmn`, уніфіковано події латиницею |
| 7 | Лаб. 11 (прототип) | Веб-прототип `UC1`–`UC12` та `node --test` | Замінено сині стилі на реальну палітру `#0A0A0A`/`#FF6D00` із `C:\Dev\my-app`; виправлено `_recalculateIsBest` та `fullTime > 0` |
| 8 | Курсова робота | Зведення записки, матриця У1–У16, журнал змін | Усі таблиці, числа, шляхи файлів і результати `node --test` (11/11) перевірено вручну |
