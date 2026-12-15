package ua.ztu.mapz.tempometrics.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Локальне сховище пристрою для сесій, гравців, результатів та черги синхронізації. */
public class LocalStore {
    private final Map<UUID, TrainingSession> sessions = new ConcurrentHashMap<>();
    private final Map<UUID, Player> players = new ConcurrentHashMap<>();
    private final Map<UUID, Result> results = new ConcurrentHashMap<>();
    private final List<String> queue = new ArrayList<>();

    public void saveSession(TrainingSession session) {
        if (session != null) sessions.put(session.getId(), session);
    }

    public TrainingSession getSession(UUID sessionId) {
        return sessions.get(sessionId);
    }

    public void savePlayer(Player player) {
        if (player != null) players.put(player.getId(), player);
    }

    public Player getPlayer(UUID playerId) {
        return players.get(playerId);
    }

    public void saveResult(Result result) {
        if (result == null || !result.validate()) {
            throw new IllegalArgumentException("Результат не пройшов валідацію");
        }
        results.put(result.getId(), result);
    }

    public void enqueuePayload(String payload) {
        if (payload != null) queue.add(payload);
    }

    public List<String> getQueue() {
        return Collections.unmodifiableList(queue);
    }

    public List<String> drainQueue() {
        List<String> drained = new ArrayList<>(queue);
        queue.clear();
        return drained;
    }

    public void markSynced(List<UUID> ids) {
        if (ids == null) return;
        for (UUID id : ids) {
            Result r = results.get(id);
            if (r != null) r.markSynced();
        }
    }

    public int getCachedCount() {
        return results.size();
    }
}
