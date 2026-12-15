package ua.ztu.mapz.tempometrics.domain;

/** Інтерфейс сутностей, що підлягають офлайн-синхронізації (models/lab02_classes.puml). */
public interface Syncable {
    String buildPayload();
    void markSynced();
}
