package ua.ztu.mapz.tempometrics.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Тренувальна сесія з машиною станів (models/lab05_training_session_state.puml, T1–T16, I1, H*).
 */
public class TrainingSession implements Syncable {
    public static final int MAX_ATTEMPTS = 3;

    private final UUID id;
    private UUID teamId;
    private String testType;
    private LocalDateTime startedAt;
    private SessionStatus status;
    private SessionStatus historyState; // Глибока історія H* усередині InProgress
    private int attempts;
    private SyncStatus syncStatus = SyncStatus.LOCAL_ONLY;

    private final List<Result> results = new ArrayList<>();
    private final SyncManager syncManager;
    private SensorStatus sensorStatus = SensorStatus.DISCONNECTED;

    // Лічильники дій entry/exit для перевірки в тестах (ТК-01, ТК-03, ТК-09)
    private int preparingEntryCount;
    private int measuringEntryCount;
    private int measuringExitCount;

    public TrainingSession(UUID id, UUID teamId, String testType, SyncManager syncManager) {
        this.id = id != null ? id : UUID.randomUUID();
        this.teamId = teamId;
        this.testType = testType;
        this.syncManager = syncManager != null ? syncManager : new SyncManager(new LocalStore());
        // T1: [*] -> Draft
        this.status = SessionStatus.DRAFT;
        this.attempts = 0;
    }

    /** Універсальний диспетчер подій для REST API та параметризованих тестів. */
    public void fire(SessionEvent event, Object payload) {
        switch (event) {
            case SCHEDULE:
                schedule();
                break;
            case START:
                start(payload instanceof LocalDateTime ? (LocalDateTime) payload : LocalDateTime.now());
                break;
            case ON_SENSOR_READY:
                onSensorReady();
                break;
            case UPDATE_SENSOR_STATUS:
                updateSensorStatus(payload instanceof SensorStatus ? (SensorStatus) payload : SensorStatus.READY);
                break;
            case RECORD_RESULT:
                recordResult(payload instanceof Result ? (Result) payload : null);
                break;
            case REJECT_MEASUREMENT:
                rejectMeasurement();
                break;
            case CONFIRM_RESULTS:
                confirmResults();
                break;
            case CANCEL_WITHOUT_RESULTS:
                cancelWithoutResults();
                break;
            case ON_SYNC_TIMEOUT:
                onSyncTimeout();
                break;
            case ON_CONNECTION_RESTORED:
                onConnectionRestored();
                break;
            case PAUSE:
                pause();
                break;
            case RESUME:
                resume();
                break;
            case CONFIRM_SYNC:
                confirmSync();
                break;
            case CANCEL:
                cancel();
                break;
            case ARCHIVE:
                archive();
                break;
            default:
                throw new TransitionRejectedException("Unknown event: " + event);
        }
    }

    /** T2: Draft -> Scheduled */
    public void schedule() {
        requireState(SessionStatus.DRAFT, "schedule()");
        this.status = SessionStatus.SCHEDULED;
    }

    /** T3 (Draft -> Cancelled) та T5 (Scheduled -> Cancelled) */
    public void cancel() {
        if (status != SessionStatus.DRAFT && status != SessionStatus.SCHEDULED) {
            throw new TransitionRejectedException("cancel() allowed only from DRAFT or SCHEDULED, current: " + status);
        }
        this.status = SessionStatus.CANCELLED;
    }

    /** T4: Scheduled -> InProgress (Preparing) [team != null && testType != ""] */
    public void start(LocalDateTime startedAt) {
        requireState(SessionStatus.SCHEDULED, "start()");
        if (teamId == null || testType == null || testType.isBlank()) {
            throw new TransitionRejectedException("Guard failed: teamId and testType must be defined");
        }
        this.startedAt = startedAt != null ? startedAt : LocalDateTime.now();
        enterPreparing();
    }

    private void enterPreparing() {
        this.status = SessionStatus.PREPARING;
        prepareSensor();
    }

    public void prepareSensor() {
        this.preparingEntryCount++;
        this.sensorStatus = SensorStatus.CONNECTING;
    }

    /** T6: Preparing -> Measuring */
    public void onSensorReady() {
        requireState(SessionStatus.PREPARING, "onSensorReady()");
        this.sensorStatus = SensorStatus.READY;
        enterMeasuring();
    }

    private void enterMeasuring() {
        this.status = SessionStatus.MEASURING;
        startMeasurement();
    }

    public void startMeasurement() {
        this.measuringEntryCount++;
    }

    public void stopMeasurement() {
        this.measuringExitCount++;
    }

    /** I1: Внутрішній перехід у Measuring (без виклику entry/exit) */
    public void updateSensorStatus(SensorStatus newStatus) {
        requireState(SessionStatus.MEASURING, "updateSensorStatus()");
        if (newStatus != null) {
            this.sensorStatus = newStatus;
        }
    }

    /** T7: Measuring -> Checking */
    public void recordResult(Result result) {
        requireState(SessionStatus.MEASURING, "recordResult()");
        if (result == null || !result.validate()) {
            throw new TransitionRejectedException("Invalid measurement result");
        }
        if (attempts >= MAX_ATTEMPTS) {
            throw new TransitionRejectedException("Max attempts (" + MAX_ATTEMPTS + ") exceeded");
        }
        stopMeasurement();
        this.results.add(result);
        this.attempts++;
        recalculateIsBest(result.getPlayerId());
        this.status = SessionStatus.CHECKING;
    }

    /** T8: Checking -> Measuring [attempts < 3] */
    public void rejectMeasurement() {
        requireState(SessionStatus.CHECKING, "rejectMeasurement()");
        if (attempts >= MAX_ATTEMPTS) {
            throw new TransitionRejectedException("Guard failed: attempts (" + attempts + ") >= " + MAX_ATTEMPTS);
        }
        // Відхилений останній запис видаляємо як невалідний
        if (!results.isEmpty()) {
            Result removed = results.remove(results.size() - 1);
            recalculateIsBest(removed.getPlayerId());
        }
        enterMeasuring();
    }

    /** T9: Checking -> Syncing [hasValidResult == true] */
    public void confirmResults() {
        requireState(SessionStatus.CHECKING, "confirmResults()");
        if (results.isEmpty()) {
            throw new TransitionRejectedException("Guard failed: no valid results to confirm");
        }
        this.status = SessionStatus.SYNCING;
    }

    /** T10: Checking -> Cancelled [attempts >= 3 && !hasValidResult] */
    public void cancelWithoutResults() {
        requireState(SessionStatus.CHECKING, "cancelWithoutResults()");
        if (attempts < MAX_ATTEMPTS) {
            throw new TransitionRejectedException("Guard failed: attempts (" + attempts + ") < " + MAX_ATTEMPTS);
        }
        results.clear();
        this.status = SessionStatus.CANCELLED;
    }

    /** T11: Syncing -> PendingSync / enqueue(payload) */
    public void onSyncTimeout() {
        requireState(SessionStatus.SYNCING, "onSyncTimeout()");
        syncManager.onSyncTimeout();
        for (Result r : results) {
            if (r.getSyncStatus() != SyncStatus.SYNCED) {
                r.markQueued();
                syncManager.enqueue(r.buildPayload());
            }
        }
        this.status = SessionStatus.PENDING_SYNC;
    }

    /** T12: PendingSync -> Syncing / flush() */
    public void onConnectionRestored() {
        requireState(SessionStatus.PENDING_SYNC, "onConnectionRestored()");
        syncManager.onConnectionRestored();
        this.status = SessionStatus.SYNCING;
    }

    /** T13: Measuring -> Paused */
    public void pause() {
        requireState(SessionStatus.MEASURING, "pause()");
        stopMeasurement();
        this.historyState = SessionStatus.MEASURING;
        this.status = SessionStatus.PAUSED;
    }

    /** T14: Paused -> InProgress[H*] */
    public void resume() {
        requireState(SessionStatus.PAUSED, "resume()");
        if (historyState == SessionStatus.MEASURING) {
            enterMeasuring();
        } else {
            enterPreparing();
        }
    }

    /** T15: Syncing -> Completed */
    public void confirmSync() {
        requireState(SessionStatus.SYNCING, "confirmSync()");
        for (Result r : results) {
            r.markSynced();
        }
        this.syncStatus = SyncStatus.SYNCED;
        syncManager.confirmSync();
        this.status = SessionStatus.COMPLETED;
    }

    /** T16: Completed -> Archived ([*]) */
    public void archive() {
        requireState(SessionStatus.COMPLETED, "archive()");
        this.status = SessionStatus.ARCHIVED;
    }

    /** Інваріант БП5: не більше одного isBest = true для гравця в межах сесії. */
    private void recalculateIsBest(UUID playerId) {
        if (playerId == null) return;
        BigDecimal min = null;
        for (Result r : results) {
            if (playerId.equals(r.getPlayerId())) {
                if (min == null || r.getFullTime().compareTo(min) < 0) {
                    min = r.getFullTime();
                }
            }
        }
        boolean marked = false;
        for (Result r : results) {
            if (playerId.equals(r.getPlayerId())) {
                if (!marked && min != null && r.getFullTime().compareTo(min) == 0) {
                    r.setBest(true);
                    marked = true;
                } else {
                    r.setBest(false);
                }
            }
        }
    }

    private void requireState(SessionStatus expected, String action) {
        if (this.status != expected) {
            throw new TransitionRejectedException(
                    "Action " + action + " rejected in state " + this.status + " (expected " + expected + ")");
        }
    }

    @Override
    public String buildPayload() {
        return "{\"id\":\"" + id + "\",\"teamId\":\"" + teamId + "\",\"status\":\"" + status + "\"}";
    }

    @Override
    public void markSynced() {
        this.syncStatus = SyncStatus.SYNCED;
    }

    public UUID getId() { return id; }
    public UUID getTeamId() { return teamId; }
    public String getTestType() { return testType; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public SessionStatus getStatus() { return status; }
    public int getAttempts() { return attempts; }
    public SyncStatus getSyncStatus() { return syncStatus; }
    public SensorStatus getSensorStatus() { return sensorStatus; }
    public List<Result> getResults() { return Collections.unmodifiableList(results); }
    public SyncManager getSyncManager() { return syncManager; }
    public int getPreparingEntryCount() { return preparingEntryCount; }
    public int getMeasuringEntryCount() { return measuringEntryCount; }
    public int getMeasuringExitCount() { return measuringExitCount; }
}
