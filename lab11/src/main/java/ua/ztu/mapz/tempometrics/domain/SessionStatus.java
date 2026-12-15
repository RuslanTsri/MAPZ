package ua.ztu.mapz.tempometrics.domain;

/** Стани життєвого циклу TrainingSession (models/lab05_training_session_state.puml). */
public enum SessionStatus {
    DRAFT,
    SCHEDULED,
    PREPARING,
    MEASURING,
    CHECKING,
    SYNCING,
    PENDING_SYNC,
    PAUSED,
    COMPLETED,
    CANCELLED,
    ARCHIVED
}
