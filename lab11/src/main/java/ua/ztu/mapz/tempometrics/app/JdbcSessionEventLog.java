package ua.ztu.mapz.tempometrics.app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Журнал переходів TrainingSession у PostgreSQL (контейнер БД ЖТДУ, Лаб. 9). */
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

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private void initSchema() {
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS session_events ("
                    + "id SERIAL PRIMARY KEY, "
                    + "session_id TEXT NOT NULL, "
                    + "event TEXT NOT NULL, "
                    + "resulting_state TEXT NOT NULL, "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize PostgreSQL schema", e);
        }
    }

    @Override
    public void append(String sessionId, String event, String resultingState) {
        String sql = "INSERT INTO session_events (session_id, event, resulting_state) VALUES (?, ?, ?)";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sessionId);
            ps.setString(2, event);
            ps.setString(3, resultingState);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to write session event to PostgreSQL", e);
        }
    }

    @Override
    public List<String> history(String sessionId) {
        String sql = "SELECT event, resulting_state FROM session_events WHERE session_id = ? ORDER BY id";
        List<String> out = new ArrayList<>();
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(rs.getString(1) + "->" + rs.getString(2));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to read session history from PostgreSQL", e);
        }
        return out;
    }
}
