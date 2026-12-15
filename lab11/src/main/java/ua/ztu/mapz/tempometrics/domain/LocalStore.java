package ua.ztu.mapz.tempometrics.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Локальне сховище офлайн-даних (models/lab02_classes.puml). */
public class LocalStore {
    private final String storageKey = "tempo_metrics_db_v1";
    private final String queueKey = "tempo_metrics_sync_queue_v1";
    private final Map<UUID, TrainingSession> sessions = new ConcurrentHashMap<>();
    private final Map<UUID, Player> players = new ConcurrentHashMap<>();
    private final Map<UUID, Result> results = new ConcurrentHashMap<>();
    private final List<String> queue = new ArrayList<>();

    public TrainingSession getSession(UUID sessionId) {
        return sessions.get(sessionId);
    }

    public void saveSession(TrainingSession session) {
        if (session != null) {
            sessions.put(session.getId(), session);
        }
    }

    public Player getPlayer(UUID playerId) {
        return players.get(playerId);
    }

    public void savePlayer(Player player) {
        if (player != null) {
            players.put(player.getId(), player);
        }
    }

    public void saveResult(Result result) {
        if (result != null) {
            results.put(result.getId(), result);
        }
    }

    public void enqueuePayload(String payload) {
        queue.add(payload);
    }

    public List<String> getQueue() {
        return Collections.unmodifiableList(queue);
    }

    public void clearQueue() {
        queue.clear();
    }

    public void markSynced(List<UUID> ids) {
        for (UUID id : ids) {
            Result r = results.get(id);
            if (r != null) {
                r.markSynced();
            }
        }
    }

    public int getCachedCount() {
        return sessions.size() + players.size() + results.size();
    }

    public String getStorageKey() { return storageKey; }
    public String getQueueKey() { return queueKey; }
}
