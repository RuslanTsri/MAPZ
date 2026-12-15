package ua.ztu.mapz.tempometrics.domain;

import java.util.List;

/** Менеджер офлайн-черги синхронізації (models/lab02_classes.puml, lab06_sequence_b.puml). */
public class SyncManager {
    private final LocalStore localStore;
    private boolean online;
    private boolean syncing;

    public SyncManager(LocalStore localStore, boolean online) {
        this.localStore = localStore != null ? localStore : new LocalStore();
        this.online = online;
    }

    public void enqueue(String payload) {
        localStore.enqueuePayload(payload);
    }

    public int flush() {
        if (!online) {
            return 0;
        }
        syncing = true;
        try {
            List<String> drained = localStore.drainQueue();
            return drained.size();
        } finally {
            syncing = false;
        }
    }

    public void onSyncTimeout() {
        this.online = false;
    }

    public void onConnectionRestored() {
        this.online = true;
    }

    public void confirmSync() {
        this.syncing = false;
    }

    public int getQueueSize() {
        return localStore.getQueue().size();
    }

    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }
    public boolean isSyncing() { return syncing; }
    public LocalStore getLocalStore() { return localStore; }
}
