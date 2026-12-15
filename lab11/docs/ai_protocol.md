# Протокол використання ШІ (ЛР11, Tempo Metrics)

## Інструмент
- OpenCode / ChatGPT-стиль асистент (сесія у репозиторії `mapz`).

## Запити/задачі, які виконував ШІ
1. Проаналізувати зауваження викладача до ЛР11 і зіставити з методичкою/еталоном.
2. Перевірити наявні артефакти lab11 (`prototype`, `models`, `lab11_report.md`, тести).
3. Додати відсутні артефакти: `docs/traceability.md`, `docs/ai_protocol.md`, `docs/model_changes.md`, `.gitlab-ci.yml`.
4. Зробити явне трасування Lab02/Lab05/Lab10 у коді: `src/domain.js` (сутності/стани/переходи T1-T16, guard attempts<3).
5. Перетворити тест-кейси Lab10 (ТК-01..ТК-14) на автотести `tests/lab10.test.mjs`; додати JUnit/coverage запуск.
6. Оновити `lab11_report.md` під структуру методички (моделі, трасування, протокол ШІ, результати тестів/coverage, Docker/CI).

## Що перевіряв студент/виконавець вручну
- Запуск тестів: `node --test tests/uc.test.mjs tests/lab10.test.mjs` (усі passed).
- Генерація JUnit: `--test-reporter=junit --test-reporter-destination=./junit.xml`.
- Генерація coverage: `--experimental-test-coverage --test-reporter=lcov --test-reporter-destination=./lcov.info`.
- Відповідність назв UC/статусів/полів моделям Lab01-Lab10.

## Виправлення після перевірки
- Додано окремий доменний шар `domain.js`, щоб код був явно похідним від Lab02/Lab05 (а не лише “схожим”).
- Додано тест-кейси Lab10 як окремий файл `lab10.test.mjs` з ідентифікаторами ТК-01..ТК-14.
- Додано CI-конфіг під GitLab (build/test/deploy) з JUnit report і coverage.
- Зафіксовано розбіжності моделей і коду в `model_changes.md` (без приховування).

## Обмеження / що не робилось
- Не виконано реальний push/налаштування runner на `git.ztu.edu.ua` з цього середовища (потрібні доступи/репозиторій).
- Продакшн-конфігурація/API ключі/секрети не вигадувались (NDA/безпека).
