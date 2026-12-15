package ua.ztu.mapz.tempometrics.app;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import ua.ztu.mapz.tempometrics.domain.LocalStore;
import ua.ztu.mapz.tempometrics.domain.Result;
import ua.ztu.mapz.tempometrics.domain.SessionEvent;
import ua.ztu.mapz.tempometrics.domain.SyncManager;
import ua.ztu.mapz.tempometrics.domain.TrainingSession;
import ua.ztu.mapz.tempometrics.domain.TransitionRejectedException;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Серверний REST API контейнер Tempo Metrics (C4, Лаб. 9).
 * GET  /health                   — перевірка працездатності (Docker / CI)
 * POST /sessions/{id}/{event}    — виконати перехід діаграми станів TrainingSession
 * GET  /sessions/{id}            — поточний стан та історія переходів
 */
public class TempoMetricsApp {
    private final Map<String, TrainingSession> sessions = new ConcurrentHashMap<>();
    private final SessionEventLog log;
    private final UUID demoTeamId = UUID.randomUUID();
    private final UUID demoPlayerId = UUID.randomUUID();

    public TempoMetricsApp(SessionEventLog log) {
        this.log = log;
    }

    public static void main(String[] args) throws IOException {
        String dbUrl = System.getenv("DB_URL");
        SessionEventLog log = (dbUrl == null || dbUrl.isBlank())
                ? new InMemorySessionEventLog()
                : new JdbcSessionEventLog(dbUrl, System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        new TempoMetricsApp(log).start(port);
        System.out.println("Tempo Metrics API запущено на порту " + port
                + (dbUrl == null ? " (у пам'яті)" : " (PostgreSQL)"));
    }

    public HttpServer start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/health", ex -> send(ex, 200, "OK"));
        server.createContext("/sessions/", this::handleSession);
        server.start();
        return server;
    }

    private void handleSession(HttpExchange ex) throws IOException {
        String[] parts = ex.getRequestURI().getPath().split("/");
        if (parts.length < 3) {
            send(ex, 404, "Не знайдено");
            return;
        }
        String id = parts[2];
        TrainingSession session = sessions.computeIfAbsent(id,
                k -> new TrainingSession(UUID.randomUUID(), demoTeamId, "Sprint 30m", new SyncManager(new LocalStore(), true)));

        if ("POST".equals(ex.getRequestMethod()) && parts.length == 4) {
            try {
                SessionEvent event = SessionEvent.valueOf(parts[3]);
                Object payload = event == SessionEvent.RECORD_RESULT
                        ? new Result(UUID.randomUUID(), session.getId(), demoPlayerId,
                        new BigDecimal("3.94"), List.of(new BigDecimal("1.10"), new BigDecimal("2.05"), new BigDecimal("3.94")))
                        : null;
                session.fire(event, payload);
                log.append(id, event.name(), session.getStatus().name());
            } catch (IllegalArgumentException e) {
                send(ex, 400, "Невідома подія: " + parts[3]);
                return;
            } catch (TransitionRejectedException e) {
                send(ex, 409, e.getMessage());
                return;
            }
        }
        send(ex, 200, "{\"state\":\"" + session.getStatus()
                + "\",\"history\":\"" + String.join("; ", log.history(id)) + "\"}");
    }

    private static void send(HttpExchange ex, int code, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
