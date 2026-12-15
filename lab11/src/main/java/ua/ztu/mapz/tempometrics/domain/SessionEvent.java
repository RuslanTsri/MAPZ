package ua.ztu.mapz.tempometrics.domain;

/** Події переходів T2–T16 та I1 діаграми станів TrainingSession. */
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
