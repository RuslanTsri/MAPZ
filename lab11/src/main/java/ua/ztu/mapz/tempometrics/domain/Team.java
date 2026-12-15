package ua.ztu.mapz.tempometrics.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Team implements Syncable {
    private final UUID id;
    private String name;
    private final UUID coachId;
    private final Instant createdAt;
    private final List<Player> players = new ArrayList<>();
    private SyncStatus syncStatus = SyncStatus.LOCAL_ONLY;

    public Team(UUID id, String name, UUID coachId) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Назва команди обов'язкова");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.name = name.trim();
        this.coachId = coachId;
        this.createdAt = Instant.now();
    }

    public void rename(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Назва команди обов'язкова");
        }
        this.name = name.trim();
    }

    public void addPlayer(Player player) {
        if (player == null) throw new IllegalArgumentException("Гравець не може бути null");
        if (!players.contains(player)) {
            players.add(player);
            player.changeTeam(this);
        }
    }

    @Override
    public String buildPayload() {
        return "{\"type\":\"Team\",\"id\":\"" + id + "\",\"name\":\"" + name + "\"}";
    }

    @Override
    public void markSynced() {
        this.syncStatus = SyncStatus.SYNCED;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public UUID getCoachId() { return coachId; }
    public Instant getCreatedAt() { return createdAt; }
    public List<Player> getPlayers() { return Collections.unmodifiableList(players); }
    public SyncStatus getSyncStatus() { return syncStatus; }
}
