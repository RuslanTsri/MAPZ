package ua.ztu.mapz.tempometrics.domain;

import java.util.UUID;

public class Player implements Syncable {
    private final UUID id;
    private UUID teamId;
    private String fullName;
    private int jerseyNumber;
    private String externalCode;
    private SyncStatus syncStatus = SyncStatus.LOCAL_ONLY;

    public Player(UUID id, UUID teamId, String fullName, int jerseyNumber, String externalCode) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Ім'я гравця обов'язкове");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.teamId = teamId;
        this.fullName = fullName.trim();
        this.jerseyNumber = jerseyNumber;
        this.externalCode = externalCode;
    }

    public void updateData(String fullName, int jerseyNumber) {
        if (fullName != null && !fullName.isBlank()) {
            this.fullName = fullName.trim();
        }
        this.jerseyNumber = jerseyNumber;
    }

    public void changeTeam(Team team) {
        this.teamId = team != null ? team.getId() : null;
    }

    @Override
    public String buildPayload() {
        return "{\"type\":\"Player\",\"id\":\"" + id + "\",\"fullName\":\"" + fullName + "\"}";
    }

    @Override
    public void markSynced() {
        this.syncStatus = SyncStatus.SYNCED;
    }

    public UUID getId() { return id; }
    public UUID getTeamId() { return teamId; }
    public String getFullName() { return fullName; }
    public int getJerseyNumber() { return jerseyNumber; }
    public String getExternalCode() { return externalCode; }
    public SyncStatus getSyncStatus() { return syncStatus; }
}
