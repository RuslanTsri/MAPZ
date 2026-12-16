# Курсова робота з МАПЗ — Tempo Metrics

**Студент:** Цимбалюк Руслан Іванович · **Група:** ІПЗ-23-4  
**Керівник:** Власенко О. В.  
**Предметна область:** **Tempo Metrics** — система спортивних тестувань (`STM32BLE`), офлайн-синхронізації (`SyncManager`) та аналітики для Innovation HUB Житомирської політехніки та ФК «Полісся».  
**Конвеєри CI/CD (`Node.js 22`, коміт `9589a3f`):**  
- GitLab CI/CD: `#3208461655` (`success`, покриття `93.22 %`) — https://gitlab.com/ipz234_tsri/mapz/-/pipelines/3208461655  
- GitHub Actions: `#49834774939` (`success`) — https://github.com/RuslanTsri/MAPZ/actions/runs/49834774939  

> **Примітка (MVP та NDA):** виробничий код мобільного застосунку (`React Native / Expo`), серверного REST API ЖТДУ, міграцій PostgreSQL та прошивки `STM32BLE` належить до закритого MVP-продукту й не публікується у відкритому репозиторії згідно з NDA; у `lab11/prototype/` наведено відкритий прототип доменної моделі (`27/27` автотестів).

## Структура каталогу

- `AGENTS.md` — правила для ШІ-агента та джерела істини в `models/`
- `coursework_report.md` — пояснювальна записка (джерело істини)
- `models/` — остаточні узгоджені версії всіх моделей (`.puml`, `.txt`, `.vdmsl`, `.als`, `.bpmn`, `.csv`, `ADR-001_ztu_rest_api.md`)
- `build/` — зібраний `coursework_report.pdf`, відокремлений КЕП-підпис `coursework_report.pdf.p7s`, `presentation.pdf`
- Програмний прототип, тести, `AGENTS.md`, `Dockerfile`, `docker-compose.yml`: [../lab11/prototype/](../lab11/prototype/)
- Конвеєр CI/CD: [../.gitlab-ci.yml](../.gitlab-ci.yml) та [../.github/workflows/ci.yml](../.github/workflows/ci.yml)

## Збирання PDF із Markdown

### Варіант 1 (VS Code + Markdown Preview Enhanced)
1. Відкрийте `coursework_report.md` у VS Code.
2. Відкрийте попередній перегляд `Markdown Preview Enhanced` (має рендерити блоки `plantuml`).
3. Виконайте **Export → Chrome (Puppeteer) → PDF** та збережіть у `coursework/build/coursework_report.pdf`.

### Варіант 2 (`pandoc`)
```powershell
pandoc coursework_report.md -o build/coursework_report.docx --lua-filter=diagram.lua --toc
```
Після цього експортуйте `.docx` у `build/coursework_report.pdf` через Word або LibreOffice.

## Підписання КЕП
Готовий `coursework/build/coursework_report.pdf` підписується на `id.gov.ua` або через Дія.Підпис у форматі **відокремленого підпису `.p7s`** поруч із PDF (`coursework/build/coursework_report.pdf.p7s`).

## Перевірка автотестів прототипу
```powershell
cd ../lab11/prototype
node --test tests/uc.test.mjs tests/lab10.test.mjs
```
Очікуваний результат: `27/27` пройдено (`fail 0`).
