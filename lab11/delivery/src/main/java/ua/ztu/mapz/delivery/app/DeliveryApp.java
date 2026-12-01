package ua.ztu.mapz.delivery.app;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import ua.ztu.mapz.delivery.domain.Courier;
import ua.ztu.mapz.delivery.domain.CourierEvent;
import ua.ztu.mapz.delivery.domain.Customer;
import ua.ztu.mapz.delivery.domain.TransitionRejectedException;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Мінімальний серверний застосунок (контейнер «Серверний застосунок», Лаб. 9).
 * GET  /health                     — перевірка працездатності (для Docker і CI)
 * POST /couriers/{id}/{подія}      — застосувати подію діаграми станів до курʼєра
 * GET  /couriers/{id}              — поточний стан та історія переходів
 */
public class DeliveryApp {
    private final Map<String, Courier> couriers = new ConcurrentHashMap<>();
    private final CourierEventLog log;
    private final Customer demoCustomer = new Customer("Демо-клієнт", "+380000000000", null, "Житомир");

    public DeliveryApp(CourierEventLog log) {
        this.log = log;
    }

    public static void main(String[] args) throws IOException {
        String dbUrl = System.getenv("DB_URL");
        CourierEventLog log = (dbUrl == null || dbUrl.isBlank())
                ? new InMemoryCourierEventLog()
                : new JdbcCourierEventLog(dbUrl, System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        new DeliveryApp(log).start(port);
        System.out.println("Сервіс доставки запущено на порту " + port + (dbUrl == null ? " (журнал у памʼяті)" : " (PostgreSQL)"));
    }

    public HttpServer start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/health", ex -> send(ex, 200, "OK"));
        server.createContext("/couriers/", this::handleCourier);
        server.start();
        return server;
    }

    private void handleCourier(HttpExchange ex) throws IOException {
        String[] parts = ex.getRequestURI().getPath().split("/");   // ["", "couriers", id, подія?]
        if (parts.length < 3) { send(ex, 404, "Не знайдено"); return; }
        String id = parts[2];
        Courier courier = couriers.computeIfAbsent(id, k -> new Courier("Курʼєр " + k, "+380000000000", null, "велосипед", 45));
        if ("POST".equals(ex.getRequestMethod()) && parts.length == 4) {
            try {
                CourierEvent event = CourierEvent.valueOf(parts[3]);
                courier.fire(event, event == CourierEvent.OFFER_ARRIVED ? demoOrder() : null);
                log.append(id, event.name(), courier.getState().name());
            } catch (IllegalArgumentException e) {
                send(ex, 400, "Невідома подія: " + parts[3]); return;
            } catch (TransitionRejectedException e) {
                send(ex, 409, e.getMessage()); return;
            }
        }
        send(ex, 200, "{\"state\":\"" + courier.getState() + "\",\"history\":\"" + String.join("; ", log.history(id)) + "\"}");
    }

    /** Демонстраційне оплачене замовлення для пропозиції. */
    private ua.ztu.mapz.delivery.domain.Order demoOrder() {
        var restaurant = new ua.ztu.mapz.delivery.domain.Restaurant("Демо-заклад", "Житомир");
        var dish = restaurant.addDish("Піца", new java.math.BigDecimal("200"), "основні");
        var order = demoCustomer.placeOrder();
        order.addItem(dish, 1);
        order.submitForPayment();
        order.pay(new ua.ztu.mapz.delivery.domain.Payment(new java.math.BigDecimal("200"), "картка"));
        return order;
    }

    private static void send(HttpExchange ex, int code, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }
}
