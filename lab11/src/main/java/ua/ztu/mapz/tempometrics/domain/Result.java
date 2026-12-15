package ua.ztu.mapz.tempometrics.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Результат вимірювання забігу (models/lab02_classes.puml, Z/VDM-SL інваріанти).
 * Інваріант БП2: fullTime > 0, gates.size() <= 8.
 */
public class Result implements Syncable {
    public static final int MAX_GATES = 8;

    private final UUID id;
    private UUID sessionId;
    private UUID playerId;
    private BigDecimal fullTime;
    private final List<BigDecimal> gates = new ArrayList<>();
    private boolean isBest;
    private SyncStatus syncStatus = SyncStatus.LOCAL_ONLY;

    public Result(UUID id, UUID sessionId, UUID playerId, BigDecimal fullTime, List<BigDecimal> gates) {
        this.id = id != null ? id : UUID.randomUUID();
        initDraft(sessionId, playerId);
        recordMeasurement(fullTime, gates);
    }

    public void initDraft(UUID sessionId, UUID playerId) {
        this.sessionId = sessionId;
        this.playerId = playerId;
        this.isBest = false;
        this.syncStatus = SyncStatus.LOCAL_ONLY;
    }

    public void recordMeasurement(BigDecimal fullTime, List<BigDecimal> gates) {
        if (fullTime == null || fullTime.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invariant violation: fullTime must be > 0");
        }
        if (gates != null && gates.size() > MAX_GATES) {
            throw new IllegalArgumentException("Invariant violation: gates count must be <= " + MAX_GATES);
        }
        this.fullTime = fullTime;
        this.gates.clear();
        if (gates != null) {
            this.gates.addAll(gates);
        }
    }

    public void finalize(boolean isBest) {
        if (!validate()) {
            throw new IllegalStateException("Cannot finalize invalid result");
        }
        this.isBest = isBest;
    }

    public boolean validate() {
        return fullTime != null
                && fullTime.compareTo(BigDecimal.ZERO) > 0
                && gates.size() <= MAX_GATES;
    }

    public BigDecimal averageGateSplit() {
        if (gates.isEmpty()) {
            return fullTime;
        }
        return fullTime.divide(BigDecimal.valueOf(gates.size()), 3, RoundingMode.HALF_UP);
    }

    @Override
    public String buildPayload() {
        return "{\"id\":\"" + id + "\",\"sessionId\":\"" + sessionId
                + "\",\"playerId\":\"" + playerId + "\",\"full_time\":" + fullTime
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
    public void setBest(boolean best) { isBest = best; }
    public SyncStatus getSyncStatus() { return syncStatus; }
}
