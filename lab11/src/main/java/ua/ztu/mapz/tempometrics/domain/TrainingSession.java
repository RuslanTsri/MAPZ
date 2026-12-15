package ua.ztu.mapz.tempometrics.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Ключовий клас доменної моделі: реалізує машину станів TrainingSession
 * (T1–T16, I1, глибока історія H*) з models/lab05_training_session_state.puml.
 */
public class TrainingSession implements Syncable {
    public static final int MAX_ATTEMPTS = 3;

    private final UUID id;
    private UUID teamId;
    private String testType;
    private Instant startedAt;
    private SessionStatus status;
    private SessionStatus historyState;
    private int attempts;
    private SensorStatus sensorStatus = SensorStatus.DISCONNECTED;
    private SyncStatus syncStatus = SyncStatus.LOCAL_ONLY;

    private final List<Result> results = new ArrayList<>();
    private final SyncManager syncManager;

    private int preparingEntryCount = 0;
    private int measuringEntryCount = 0;
    private int measuringExitCount = 0;

    public TrainingSession(UUID id, UUID teamId, String testType, SyncManager syncManager) {
        this.id = id != null ? id : UUID.randomUUID();
        this.teamId = teamId;
        this.testType = testType;
        this.syncManager = syncManager != null ? syncManager : new SyncManager(new LocalStore(), true);
        this.status = SessionStatus.DRAFT; // T1
    }

    public void fire(SessionEvent event) {
        fire(event, null);
    }

    public void fire(SessionEvent event, Object payload) {
        if (event == null) {
            throw new TransitionRejectedException("Подія не може бути null");
        }
        switch (status) {
            case DRAFT -> handleDraft(event);
            case SCHEDULED -> handleScheduled(event);
            case PREPARING -> handlePreparing(event);
            case MEASURING -> handleMeasuring(event, payload);
            case CHECKING -> handleChecking(event);
            case SYNCING -> handleSyncing(event);
            case PENDING_SYNC -> handlePendingSync(event);
            case PAUSED -> handlePaused(event);
            case COMPLETED -> handleCompleted(event);
            case CANCELLED, ARCHIVED -> throw new TransitionRejectedException(
                    "Перехід " + event + " заборонено у кінцевому стані " + status);
        }
    }

    private void handleDraft(SessionEvent event) {
        switch (event) {
            case SCHEDULE -> status = SessionStatus.SCHEDULED; // T2
            case CANCEL -> status = SessionStatus.CANCELLED;   // T3
            default -> reject(event);
        }
    }

    private void handleScheduled(SessionEvent event) {
        switch (event) {
            case START -> { // T4 [team != null && testType != ""]
                if (teamId == null || testType == null || testType.isBlank()) {
                    throw new TransitionRejectedException("T4 відхилено: не визначено команду або тип тесту");
                }
                this.startedAt = Instant.now();
                this.status = SessionStatus.PREPARING;
                prepareSensor();
            }
            case CANCEL -> status = SessionStatus.CANCELLED; // T5
            default -> reject(event);
        }
    }

    private void handlePreparing(SessionEvent event) {
        if (event == SessionEvent.ON_SENSOR_READY) { // T6
            this.status = SessionStatus.MEASURING;
            startMeasurement();
        } else {
            reject(event);
        }
    }

    private void handleMeasuring(SessionEvent event, Object payload) {
        switch (event) {
            case UPDATE_SENSOR_STATUS -> { // I1 (внутрішній перехід без entry/exit)
                if (payload instanceof SensorStatus s) {
                    this.sensorStatus = s;
                }
            }
            case RECORD_RESULT -> { // T7
                if (!(payload instanceof Result res) || !res.validate()) {
                    throw new TransitionRejectedException("T7 відхилено: потрібен валідний об'єкт Result");
                }
                if (attempts >= MAX_ATTEMPTS) {
                    throw new TransitionRejectedException("T7 відхилено: перевищено ліміт спроб");
                }
                stopMeasurement();
                results.add(res);
                recalculateIsBestForPlayer(res.getPlayerId());
                attempts++;
                status = SessionStatus.CHECKING;
            }
            case PAUSE -> { // T13
                stopMeasurement();
                historyState = SessionStatus.MEASURING;
                status = SessionStatus.PAUSED;
            }
            default -> reject(event);
        }
    }

    private void handleChecking(SessionEvent event) {
        switch (event) {
            case REJECT_MEASUREMENT -> { // T8 [attempts < 3]
                if (attempts >= MAX_ATTEMPTS) {
                    throw new TransitionRejectedException("T8 відхилено: attempts >= " + MAX_ATTEMPTS);
                }
                status = SessionStatus.MEASURING;
                startMeasurement();
            }
            case CONFIRM_RESULTS -> { // T9 [hasValidResult == true]
                boolean hasValid = results.stream().anyMatch(Result::validate);
                if (!hasValid) {
                    throw new TransitionRejectedException("T9 відхилено: немає валідного результату");
                }
                status = SessionStatus.SYNCING;
            }
            case CANCEL_WITHOUT_RESULTS -> { // T10 [attempts >= 3 && !hasValidResult]
                if (attempts < MAX_ATTEMPTS) {
                    throw new TransitionRejectedException("T10 відхилено: ще є спроби (" + attempts + " < 3)");
                }
                status = SessionStatus.CANCELLED;
            }
            default -> reject(event);
        }
    }

    private void handleSyncing(SessionEvent event) {
        switch (event) {
            case ON_SYNC_TIMEOUT -> { // T11
                syncManager.onSyncTimeout();
                for (Result r : results) {
                    r.markQueued();
                    syncManager.enqueue(r.buildPayload());
                }
                status = SessionStatus.PENDING_SYNC;
            }
            case CONFIRM_SYNC -> { // T15
                for (Result r : results) {
                    r.markSynced();
                }
                syncManager.confirmSync();
                markSynced();
                status = SessionStatus.COMPLETED;
            }
            default -> reject(event);
        }
    }

    private void handlePendingSync(SessionEvent event) {
        if (event == SessionEvent.ON_CONNECTION_RESTORED) { // T12
            syncManager.onConnectionRestored();
            syncManager.flush();
            status = SessionStatus.SYNCING;
        } else {
            reject(event);
        }
    }

    private void handlePaused(SessionEvent event) {
        if (event == SessionEvent.RESUME) { // T14 -> H*
            SessionStatus target = historyState != null ? historyState : SessionStatus.MEASURING;
            status = target;
            if (target == SessionStatus.MEASURING) {
                startMeasurement();
            }
        } else {
            reject(event);
        }
    }

    private void handleCompleted(SessionEvent event) {
        if (event == SessionEvent.ARCHIVE) { // T16
            status = SessionStatus.ARCHIVED;
        } else {
            reject(event);
        }
    }

    private void prepareSensor() {
        preparingEntryCount++;
        this.sensorStatus = SensorStatus.CONNECTING;
    }

    private void startMeasurement() {
        measuringEntryCount++;
        this.sensorStatus = SensorStatus.READY;
    }

    private void stopMeasurement() {
        measuringExitCount++;
    }

    private void recalculateIsBestForPlayer(UUID playerId) {
        List<Result> playerResults = results.stream()
                .filter(r -> playerId.equals(r.getPlayerId()))
                .toList();
        if (playerResults.isEmpty()) return;
        Result best = playerResults.stream()
                .min(Comparator.comparing(Result::getFullTime))
                .orElse(null);
        boolean marked = false;
        for (Result r : playerResults) {
            if (!marked && best != null && r.getFullTime().compareTo(best.getFullTime()) == 0) {
                r.setBest(true);
                marked = true;
            } else {
                r.setBest(false);
            }
        }
    }

    private void reject(SessionEvent event) {
        throw new TransitionRejectedException(
                "Перехід " + event + " не дозволено зі стану " + status);
    }

    @Override
    public String buildPayload() {
        return "{\"type\":\"TrainingSession\",\"id\":\"" + id + "\",\"status\":\"" + status + "\"}";
    }

    @Override
    public void markSynced() {
        this.syncStatus = SyncStatus.SYNCED;
    }

    public UUID getId() { return id; }
    public UUID getTeamId() { return teamId; }
    public void setTeamId(UUID teamId) { this.teamId = teamId; }
    public String getTestType() { return testType; }
    public Instant getStartedAt() { return startedAt; }
    public SessionStatus getStatus() { return status; }
    public int getAttempts() { return attempts; }
    public SensorStatus getSensorStatus() { return sensorStatus; }
    public SyncStatus getSyncStatus() { return syncStatus; }
    public List<Result> getResults() { return Collections.unmodifiableList(results); }
    public SyncManager getSyncManager() { return syncManager; }
    public int getPreparingEntryCount() { return preparingEntryCount; }
    public int getMeasuringEntryCount() { return measuringEntryCount; }
    public int getMeasuringExitCount() { return measuringExitCount; }
}
