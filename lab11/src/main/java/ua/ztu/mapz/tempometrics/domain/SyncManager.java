package ua.ztu.mapz.tempometrics.domain;

import java.util.ArrayList;
import java.util.List;

/** Менеджер офлайн-черги синхронізації (models/lab02_classes.puml). */
public class SyncManager {
    private final LocalStore store;
    private boolean online = true;
    private boolean isSyncing = false;
    private final List<String> pendingPayloads = new ArrayList<>();

    public SyncManager(LocalStore store) {
        this.store = store != null ? store : new LocalStore();
    }

    public void enqueue(String payload) {
        if (payload != null) {
            pendingPayloads.add(payload);
            store.enqueuePayload(payload);
        }
    }

    public int flush() {
        if (!online) {
            return 0;
        }
        isSyncing = true;
        int count = pendingPayloads.size();
        pendingPayloads.clear();
        store.clearQueue();
        isSyncing = false;
        return count;
    }

    public void onSyncTimeout() {
        this.online = false;
    }

    public void onConnectionRestored() {
        this.online = true;
        flush();
    }

    public void confirmSync() {
        this.isSyncing = false;
    }

    public int getQueueSize() { return pendingPayloads.size(); }
    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }
    public boolean isSyncing() { return isSyncing; }
}
