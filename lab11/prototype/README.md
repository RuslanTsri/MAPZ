# Tempo Metrics — Web Prototype (Lab 11)

Статичний інтерактивний веб-прототип системи **Tempo Metrics** (спортивні тестування, облік результатів з Bluetooth-сенсора часу та аналітика спортсменів для **Innovation HUB Житомирської політехніки** та **ФК «Полісся»**).

Інтерфейс оформлено за дизайн-системою мобільного застосунку (`#0A0A0A`, `#1C1C1E`, `#FF6D00`, шрифти `Unbounded` та `Evolventa`, логотипи Tempo Metrics і ФК «Полісся»), а бізнес-логіку узгоджено з параметрами BLE (`STM32BLE`, 5 гейтів, `MTU 256`) та офлайн-чергою `SyncManager`.

## Структура каталогу

```text
lab11/prototype/
├── index.html          # Головна сторінка прототипу (UC1–UC12)
├── styles.css          # Стилі та палітра Tempo Metrics
├── package.json        # Скрипт запуску тестів (node --test)
├── assets/             # Шрифти (Unbounded, Evolventa) та SVG-логотипи
├── samples/            # Зразки для імпорту: players_polissya.csv, players_polissya.xlsx
├── src/
│   ├── app.js          # Прив'язка UI до TempoMetricsApp
│   ├── store.js        # Доменна логіка, BLE_CONFIG, розрахунок is_best, інваріанти
│   ├── syncManager.js  # Офлайн-черга SyncManager та журнал REST API ЖТДУ
│   ├── importers.js    # Парсери CSV та XLSX (ZIP + XML) з валідацією
│   └── seed.js         # Початкові демонстраційні дані
└── tests/
    └── uc.test.mjs     # Автотести UC1–UC12, інваріантів та SyncManager (11 тестів)
```

## Запуск у браузері

Оскільки прототип використовує ES-модулі (`type="module"`), його потрібно запускати через локальний HTTP-сервер:

```powershell
cd lab11/prototype
npx serve .
```

Або через Python:

```powershell
cd lab11/prototype
python -m http.server 8080
```

Після запуску відкрийте запропоновану адресу в браузері (наприклад, `http://localhost:3000` або `http://localhost:8080`).

## Запуск автотестів

```powershell
cd lab11/prototype
npm test
```

Або напряму:

```powershell
node --test tests/uc.test.mjs
```

Усі 11 тестів перевіряють `UC1`–`UC12`, ліміт 3 спроб при відхиленні виміру, інваріант `fullTime > 0`, унікальність `is_best`, блокування завершених сесій та роботу `SyncManager.subscribe()`.

## Демо-дані для швидкої перевірки

- **Тренер:** `coach@polissya.ztu.edu.ua`
- **Спортсмен:** `tsymbalyuk@ztu.edu.ua`
- **Імпорт гравців:** кнопка **«Приклад CSV»** або файли з `samples/`.
- **Офлайн-режим:** перемкніть чекбокс `REST API ЖТДУ: Онлайн`, зафіксуйте результат BLE і натисніть **«Синхронізувати»** після повернення в онлайн.
