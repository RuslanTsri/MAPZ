# Лабораторна робота №11. Генерування коду з моделей за допомогою ШІ-агента та конвеєр CI/CD

**Студент:** Цимблаюк Руслан Іванович · **Предметна область:** Онлайн-магазин книг

## 1. Мета
Згенерувати код із моделей попередніх лабораторних робіт за допомогою ШІ-агента та налаштувати конвеєр CI/CD.

## 2. Файли
- [lab11_deployment.puml](lab11_deployment.puml) — діаграма розгортання конвеєра
- [delivery/](delivery/) — згенерований Java-проєкт (src, pom.xml, Dockerfile, docker-compose.yml, .gitlab-ci.yml)

## 3. Виконання
За моделями Лаб. №2–№10 згенеровано Java-проєкт `delivery` з доменними класами, станом кур'єра, логом подій, тестами (JUnit) і конфігурацією Docker. Налаштовано конвеєр GitLab CI/CD (build → test → deploy) та розгортання через Docker Compose.

## 4. Діаграма розгортання
Файл: [lab11_deployment.puml](lab11_deployment.puml)

```plantuml
@startuml
' Діаграма розгортання конвеєра «модель → код → розгортання» (Лаб. 11)
title Розгортання: робоче місце, GitLab CI/CD і середовище запуску сервісу доставки
skinparam defaultFontName "DejaVu Sans"
skinparam nodeBackgroundColor #F5F9FF
skinparam nodeBorderColor #2F6DB5
skinparam artifactBackgroundColor #FFFDF4
skinparam databaseBackgroundColor #E9F6E9

node "Компʼютер студента" as ПК <<device>> {
  node "VS Code / Google Antigravity" as IDE <<executionEnvironment>> {
    artifact "репозиторій: models/, src/,\nAGENTS.md, Dockerfile,\ndocker-compose.yml, .gitlab-ci.yml" as Репо
  }
}

cloud "Gemini (Google)" as Gemini

node "git.ztu.edu.ua" as GitLab <<server>> {
  artifact "Git-репозиторій проєкту" as Origin
  artifact "Конвеєр CI/CD\n(build → test → deploy)" as Конвеєр
  database "Container Registry\n(якщо увімкнено)" as Реєстр
}

node "GitLab Runner" as Runner <<device>> {
  node "Docker (executor)" as Executor <<executionEnvironment>> {
    artifact "maven:3.9-eclipse-temurin-21\n(збирання, JUnit, JaCoCo)" as Maven
    artifact "docker:27 + dind\n(образ, тестове розгортання)" as Dind
  }
}

node "Середовище запуску (review / staging)" as Стенд <<device>> {
  node "Docker Engine" as Engine <<executionEnvironment>> {
    node "контейнер app" as App <<container>> {
      artifact "delivery.jar\n(Java 21)" as Jar
    }
    node "контейнер db" as Db <<container>> {
      database "PostgreSQL 16\nсхема delivery" as PG
    }
  }
}

IDE ..> Gemini : запити агента / чату\n(HTTPS)
Репо --> Origin : git push\n(HTTPS / SSH)
Origin --> Конвеєр : запуск за комітом
Конвеєр --> Runner : завдання (jobs)
Dind ..> Реєстр : docker push (за наявності реєстру)
Dind --> App : docker compose up --build\n(тестове розгортання)
Реєстр ..> App : docker pull
Jar --> PG : JDBC, порт 5432
@enduml
```

## 5. Узгодженість з попередніми лабами
Код згенеровано з моделей Лаб. №2–№10; розгортання відповідає Лаб. №3 і №9.

## 6. Протокол використання ШІ
ШІ-агент використано для генерації коду з моделей; перевірено відповідність класам і тестами.

## 7. Висновки
Код, тести та конвеєр CI/CD згенеровано й готові до запуску.
