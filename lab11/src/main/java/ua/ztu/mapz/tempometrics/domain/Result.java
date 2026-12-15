package ua.ztu.mapz.tempometrics.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Результат вимірювання забігу (models/lab02_classes.puml, інваріанти Z/VDM-SL). */
public class Result implements Syncable {
    public static final int MAX_GATES = 8;

    private final UUID id;
    private UUID sessionId;
    private UUID playerId;
    private BigDecimal fullTime;
    private List<BigDecimal> gates = new ArrayList<>();
    private boolean isBest;
    private SyncStatus syncStatus = SyncStatus.LOCAL_ONLY;

    public Result(UUID id, UUID sessionId, UUID playerId, BigDecimal fullTime, List<BigDecimal> gates) {
        this.id = id != null ? id : UUID.randomUUID();
        initDraft(sessionId, playerId);
        if (fullTime != null) {
            recordMeasurement(fullTime, gates);
        }
    }

    public void initDraft(UUID sessionId, UUID playerId) {
        if (sessionId == null || playerId == null) {
            throw new IllegalArgumentException("sessionId та playerId обов'язкові");
        }
        this.sessionId = sessionId;
        this.playerId = playerId;
    }

    public void recordMeasurement(BigDecimal fullTime, List<BigDecimal> gates) {
        if (fullTime == null || fullTime.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Інваріант порушено: fullTime має бути > 0");
        }
        List<BigDecimal> safeGates = gates != null ? new ArrayList<>(gates) : new ArrayList<>();
        if (safeGates.size() > MAX_GATES) {
            throw new IllegalArgumentException("Інваріант порушено: кількість гейтів <= " + MAX_GATES);
        }
        this.fullTime = fullTime;
        this.gates = safeGates;
    }

    public void finalize(boolean isBest) {
        if (!validate()) {
            throw new IllegalStateException("Неможливо зафіксувати невалідний результат");
        }
        this.isBest = isBest;
    }

    public boolean validate() {
        return fullTime != null
                && fullTime.compareTo(BigDecimal.ZERO) > 0
                && gates != null
                && gates.size() <= MAX_GATES;
    }

    public BigDecimal averageGateSplit() {
        if (gates == null || gates.isEmpty() || fullTime == null) {
            return BigDecimal.ZERO;
        }
        return fullTime.divide(BigDecimal.valueOf(gates.size()), 3, RoundingMode.HALF_UP);
    }

    @Override
    public String buildPayload() {
        return "{\"type\":\"Result\",\"id\":\"" + id + "\",\"sessionId\":\"" + sessionId
                + "\",\"playerId\":\"" + playerId + "\",\"fullTime\":" + fullTime
                + ",\"is_best\":" + isBest + "}";
    }

    @Override
    public void markSynced() {
        this.syncStatus = SyncStatus.SYNCED;
    }

    public void markQueued() {
        this.syncStatus = SyncStatus.QUEUED;
    }

    public UUID getId() { return id; }
    public UUID getSessionId() { return sessionId; }
    public UUID getPlayerId() { return playerId; }
    public BigDecimal getFullTime() { return fullTime; }
    public List<BigDecimal> getGates() { return Collections.unmodifiableList(gates); }
    public boolean isBest() { return isBest; }
    public void setBest(boolean best) { this.isBest = best; }
    public SyncStatus getSyncStatus() { return syncStatus; }
}
