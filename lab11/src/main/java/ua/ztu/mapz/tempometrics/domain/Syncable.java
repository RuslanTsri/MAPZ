package ua.ztu.mapz.tempometrics.domain;

/** Контракт сутностей, що синхронізуються з REST API ЖТДУ (models/lab02_classes.puml). */
public interface Syncable {
    String buildPayload();
    void markSynced();
}
