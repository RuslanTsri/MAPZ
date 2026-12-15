package ua.ztu.mapz.tempometrics.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Команда (models/lab02_classes.puml). */
public class Team implements Syncable {
    private final UUID id;
    private String name;
    private final UUID coachId;
    private final LocalDateTime createdAt;
    private final List<Player> players = new ArrayList<>();
    private SyncStatus syncStatus = SyncStatus.LOCAL_ONLY;

    public Team(UUID id, String name, UUID coachId) {
        this.id = id != null ? id : UUID.randomUUID();
        rename(name);
        this.coachId = coachId;
        this.createdAt = LocalDateTime.now();
    }

    public void rename(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Team name is required");
        }
        this.name = name.trim();
    }

    public void addPlayer(Player player) {
        if (player != null && !players.contains(player)) {
            players.add(player);
            player.changeTeam(this);
        }
    }

    @Override
    public String buildPayload() {
        return "{\"id\":\"" + id + "\",\"name\":\"" + name + "\",\"coachId\":\"" + coachId + "\"}";
    }

    @Override
    public void markSynced() {
        this.syncStatus = SyncStatus.SYNCED;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public UUID getCoachId() { return coachId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<Player> getPlayers() { return Collections.unmodifiableList(players); }
    public SyncStatus getSyncStatus() { return syncStatus; }
}
