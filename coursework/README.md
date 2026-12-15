# Курсова робота з МАПЗ — Tempo Metrics

**Студент:** Цимбалюк Руслан Іванович · **Група:** ІПЗ-23-4  
**Керівник:** Власенко О. В.  
**Відеозахист:** https://youtu.be/dZH62ENx3BY  
**Предметна область:** **Tempo Metrics** — система спортивних тестувань (`STM32BLE`), офлайн-синхронізації (`SyncManager`) та аналітики для Innovation HUB Житомирської політехніки та ФК «Полісся».

## Структура каталогу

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
