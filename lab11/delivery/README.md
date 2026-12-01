# Сервіс доставки їжі — код, згенерований з моделей

[![pipeline](https://git.ztu.edu.ua/oleg.vls/mapz-lab11-delivery/badges/main/pipeline.svg)](https://git.ztu.edu.ua/oleg.vls/mapz-lab11-delivery/-/pipelines)
[![coverage](https://git.ztu.edu.ua/oleg.vls/mapz-lab11-delivery/badges/main/coverage.svg)](https://git.ztu.edu.ua/oleg.vls/mapz-lab11-delivery/-/graphs/main/charts)

**Зразок виконання лабораторної роботи №11** курсу «Моделювання та аналіз програмного забезпечення» (МАПЗ, Житомирська політехніка).
Показує, що має бути в репозиторії студента: моделі попередніх лабораторних як джерела істини, правила для ШІ-агента,
код і тести, виведені з моделей, модель розгортання, зелений конвеєр CI/CD і простежуваність.

## Як читати цей репозиторій

1. **Історія комітів** (Repository → Commits) іде в порядку виконання роботи: моделі → правила агента → доменні класи → машина станів → тести → розгортання → конвеєр → документація.
2. **Конвеєр** (Build → Pipelines): етапи `build → test → deploy`; вкладка **Tests** показує 91 тест, значення покриття — у бейджі вгорі.
3. **Документи** в `docs/`: простежуваність, протокол використання ШІ, розбіжності модель — код.

## Склад репозиторію

| Шлях | Зміст | Лаб. |
|---|---|---|
| `models/` | Моделі-джерела: діаграми класів, діяльності, станів (PlantUML), Z-специфікація, Alloy-модель, C4-діаграми, ADR, BPMN, тест-кейси | 2–10 |
| `models/diagrams/` | Ті самі діаграми у SVG для перегляду в браузері | 2–10 |
| `AGENTS.md` | Правила для ШІ-агента: джерела істини, відображення моделей у код, перевірки перед комітом | 11 |
| `src/main/java/…/domain` | Класи діаграми класів, машина станів курʼєра, інваріанти | 11 |
| `src/main/java/…/app` | HTTP-застосунок і журнал переходів (памʼять або PostgreSQL) | 11 |
| `src/test/java/…` | ТК-01–ТК-13, 72 приховані шляхи, тести інваріантів (JUnit 5) | 10–11 |
| `Dockerfile`, `docker-compose.yml` | Модель розгортання: застосунок + PostgreSQL | 9, 11 |
| `.gitlab-ci.yml` | Конвеєр CI/CD | 11 |
| `docs/traceability.md` | Простежуваність «модель → код → тест» (23 рядки) | 11 |
| `docs/ai_protocol.md` | Протокол використання ШІ: завдання агентові й знайдені дефекти | 11 |
| `docs/model_changes.md` | Розбіжності модель — код і пропозиції змін моделей | 11 |

## Моделі

**Діаграма класів (Лаб. 2)** — джерело класів пакета `domain`:

![Діаграма класів](models/diagrams/%D0%9B%D0%B0%D0%B12_%D0%B4%D1%96%D0%B0%D0%B3%D1%80%D0%B0%D0%BC%D0%B0_%D0%BA%D0%BB%D0%B0%D1%81%D1%96%D0%B2.svg)

**Діаграма станів курʼєра з нумерацією переходів (Лаб. 5, Лаб. 10)** — джерело `Courier`, `CourierState`, `CourierEvent` і тестів ТК-01–ТК-13:

![Діаграма станів курʼєра](models/diagrams/%D0%9B%D0%B0%D0%B110_%D0%B4%D1%96%D0%B0%D0%B3%D1%80%D0%B0%D0%BC%D0%B0_%D1%81%D1%82%D0%B0%D0%BD%D1%96%D0%B2_%D0%BD%D1%83%D0%BC%D0%B5%D1%80%D0%BE%D0%B2%D0%B0%D0%BD%D0%B0.svg)

**Діаграма контейнерів C4 (Лаб. 9)** — джерело `docker-compose.yml`:

![Діаграма контейнерів](models/diagrams/%D0%9B%D0%B0%D0%B19_%D0%B4%D1%96%D0%B0%D0%B3%D1%80%D0%B0%D0%BC%D0%B0_%D0%BA%D0%BE%D0%BD%D1%82%D0%B5%D0%B9%D0%BD%D0%B5%D1%80%D1%96%D0%B2.svg)

**BPMN-процес виконання замовлення (Лаб. 10):**

![BPMN-процес](models/diagrams/%D0%9B%D0%B0%D0%B110_%D0%B4%D1%96%D0%B0%D0%B3%D1%80%D0%B0%D0%BC%D0%B0_BPMN.svg)

**Діаграма розгортання (Лаб. 11):**

![Діаграма розгортання](docs/%D0%9B%D0%B0%D0%B111_%D0%B4%D1%96%D0%B0%D0%B3%D1%80%D0%B0%D0%BC%D0%B0_%D1%80%D0%BE%D0%B7%D0%B3%D0%BE%D1%80%D1%82%D0%B0%D0%BD%D0%BD%D1%8F.svg)

## Локальний запуск

Потрібні JDK 21, Maven 3.9, Docker Desktop.

```bash
mvn verify                      # збирання й тести (звіт покриття: target/site/jacoco/index.html)
java -jar target/delivery.jar   # без бази даних: журнал у памʼяті, порт 8080
docker compose up --build       # застосунок + PostgreSQL
curl -X POST http://localhost:8080/couriers/k1/START_SHIFT
curl http://localhost:8080/couriers/k1
```

## Конвеєр CI/CD

| Етап | Завдання | Що робить |
|---|---|---|
| build | `build` | `mvn compile` |
| test | `test` | `mvn verify`: JUnit-звіт, покриття JaCoCo, артефакт `delivery.jar` |
| deploy | `deploy_review` | Docker-in-Docker: `docker compose up --build`, димовий тест HTTP-запитами, журнал переходів у PostgreSQL |
| deploy | `publish_image` | Публікація образу — лише якщо на сервері ввімкнено Container Registry |

Для конвеєра потрібен GitLab Runner з виконавцем Docker і `privileged = true` (див. Лаб. 11, розд. 3.9).
