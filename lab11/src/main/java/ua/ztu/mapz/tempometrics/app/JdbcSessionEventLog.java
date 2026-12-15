package ua.ztu.mapz.tempometrics.app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcSessionEventLog implements SessionEventLog {
    private final String url;
    private final String user;
    private final String password;

    public JdbcSessionEventLog(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        initSchema();
    }

    private void initSchema() {
        try (Connection c = DriverManager.getConnection(url, user, password);
             Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS session_events ("
                    + "id SERIAL PRIMARY KEY, "
                    + "session_id VARCHAR(64) NOT NULL, "
                    + "event_name VARCHAR(64) NOT NULL, "
                    + "resulting_state VARCHAR(64) NOT NULL, "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        } catch (SQLException e) {
            throw new IllegalStateException("Помилка ініціалізації схеми PostgreSQL", e);
        }
    }

    @Override
    public void append(String sessionId, String event, String resultingState) {
        try (Connection c = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO session_events (session_id, event_name, resulting_state) VALUES (?, ?, ?)")) {
            ps.setString(1, sessionId);
            ps.setString(2, event);
            ps.setString(3, resultingState);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Помилка запису події в PostgreSQL", e);
        }
    }

    @Override
    public List<String> history(String sessionId) {
        List<String> out = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = c.prepareStatement(
                     "SELECT event_name, resulting_state FROM session_events WHERE session_id = ? ORDER BY id")) {
            ps.setString(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(rs.getString(1) + " -> " + rs.getString(2));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Помилка читання журналу з PostgreSQL", e);
        }
        return out;
    }
}
