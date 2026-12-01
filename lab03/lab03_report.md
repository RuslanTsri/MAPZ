# Лабораторна робота №3. Діаграми об'єктів, компонентів та розгортання

**Студент:** Цимблаюк Руслан Іванович · **Предметна область:** Онлайн-магазин книг

## 1. Мета
Опанувати діаграми об'єктів, компонентів та розгортання UML і побудувати їх для предметної області.

## 2. Вихідні дані
Використано діаграму класів Лабораторної роботи №2.

## 3. Виконання

### 3.1. Діаграма об'єктів
Файл: [lab03_objects.puml](lab03_objects.puml)

```plantuml
@startuml
object "анна_іваненко : Клієнт" as o1 {
  адреса = "вул. Соборна, 15"
  бонусиРахунок = 240.0
  датаРеєстрації = "2025-03-10"
}
object "замовлення_№105 : Замовлення" as o2 {
  дата = "2026-09-21"
  статус = "Очікує підтвердження"
  адресаДоставки = "вул. Соборна, 15"
}
object "позиція_1 : ПозиціяЗамовлення" as o3 {
  кількість = 2
  цінаНаМомент = 189.0
  коментар = "твердий переплет"
}
object "позиція_2 : ПозиціяЗамовлення" as o4 {
  кількість = 1
  цінаНаМомент = 95.0
  коментар = ""
}
object "чистий_код : Книга" as o5 {
  назва = "Чистий код"
  ціна = 189.0
  категорія = "Програмування"
}

o1 -- o2
o2 -- o3
o2 -- o4
o3 -- o5
@enduml
```

Об'єкти відповідають асоціаціям діаграми класів: Клієнт—Замовлення, Замовлення◆ПозиціяЗамовлення, ПозиціяЗамовлення—Книга.

### 3.2. Діаграма компонентів
Файл: [lab03_components.puml](lab03_components.puml)

```plantuml
@startuml
component "Веб-клієнт" as Web
component "API Gateway" as Gateway
component "Сервіс замовлень" as OrderSvc
component "Сервіс оплати" as PaySvc
component "Сервіс доставки" as DeliverySvc
component "Модуль сповіщень" as NotifySvc
database "База даних замовлень" as DB

interface "IOrders" as IOrders
interface "IPayments" as IPayments
interface "IDelivery" as IDelivery

Web ..> Gateway
Gateway -- IOrders
IOrders - OrderSvc
Gateway -- IPayments
IPayments - PaySvc
OrderSvc -- IDelivery
IDelivery - DeliverySvc
OrderSvc ..> NotifySvc : <<use>>
OrderSvc --> DB
@enduml
```

Компоненти з'єднані через надані/необхідні інтерфейси (ball-and-socket) та залежність.

### 3.3. Діаграма розгортання
Файл: [lab03_deployment.puml](lab03_deployment.puml)

```plantuml
@startuml
node "Мобільний пристрій клієнта" as ClientNode {
  artifact "bookstore-app.apk" as ClientArtifact
}
node "Веб-сервер (Nginx)" as WebNode {
  artifact "frontend-bundle.js" as WebArtifact
}
node "Сервер застосунків" as AppNode {
  artifact "order-service.jar" as OrderArtifact
  artifact "payment-service.jar" as PayArtifact
  artifact "notification-service.jar" as NotifyArtifact
}
node "Сервер бази даних" as DbNode {
  artifact "orders-db (PostgreSQL)" as DbArtifact
}
node "Платіжний шлюз (зовнішня система)" as PayGatewayNode {
  artifact "payment-gateway-api" as PayGwArtifact
}

ClientNode --> WebNode : HTTPS
WebNode --> AppNode : REST/JSON
AppNode --> DbNode : TCP/IP (SQL)
AppNode --> PayGatewayNode : HTTPS (REST API)
@enduml
```

5 вузлів, артефакти на кожному, підписані протоколи комунікації.

## 4. Узгодженість з попередніми лабами
Об'єкти відповідають класам Лаб. №2; компоненти й вузли охоплюють ці класи.

## 5. Використання ШІ
ШІ використано для чернетки декомпозиції на компоненти та розгортання; перевірено відповідність класам.

## 6. Висновки
Діаграма розгортання найкраще пояснює архітектуру стороннім особам, оскільки показує фізичну інфраструктуру й протоколи; діаграма компонентів допомагає зрозуміти модульність.
