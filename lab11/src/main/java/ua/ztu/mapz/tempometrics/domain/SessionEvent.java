package ua.ztu.mapz.tempometrics.domain;

/** Події машини станів TrainingSession (T2–T16, I1). */
public enum SessionEvent {
    SCHEDULE,
    START,
    ON_SENSOR_READY,
    UPDATE_SENSOR_STATUS,
    RECORD_RESULT,
    REJECT_MEASUREMENT,
    CONFIRM_RESULTS,
    CANCEL_WITHOUT_RESULTS,
    ON_SYNC_TIMEOUT,
    ON_CONNECTION_RESTORED,
    PAUSE,
    RESUME,
    CONFIRM_SYNC,
    CANCEL,
    ARCHIVE
}
