/**
 * SyncManager (UC11): офлайн-черга та імітація REST API сервера Житомирської політехніки.
 */

export class MemoryStorageAdapter {
  constructor() {
    this.map = new Map();
  }
  getItem(key) {
    return this.map.has(key) ? this.map.get(key) : null;
  }
  setItem(key, value) {
    this.map.set(key, String(value));
  }
  removeItem(key) {
    this.map.delete(key);
  }
}

export class LocalStore {
  constructor({ storage, storageKey = 'tempo_metrics_db_v1', queueKey = 'tempo_metrics_sync_queue_v1' } = {}) {
    this.storage = storage || new MemoryStorageAdapter();
    this.storageKey = storageKey;
    this.queueKey = queueKey;
  }

  _readDb() {
    try {
      const raw = this.storage.getItem(this.storageKey);
      return raw ? JSON.parse(raw) : { sessions: [], players: [], results: [] };
    } catch {
      return { sessions: [], players: [], results: [] };
    }
  }

  getSession(sessionId) {
    return this._readDb().sessions.find((s) => s.id === sessionId) || null;
  }

  getPlayer(playerId) {
    return this._readDb().players.find((p) => p.id === playerId) || null;
  }

  saveResult(result) {
    const db = this._readDb();
    db.results.push(result);
    this.storage.setItem(this.storageKey, JSON.stringify(db));
  }

  getQueue() {
    try {
      const raw = this.storage.getItem(this.queueKey);
      return raw ? JSON.parse(raw) : [];
    } catch {
      return [];
    }
  }

  markSynced(ids = []) {
    const idSet = new Set(ids);
    const db = this._readDb();
    db.results = db.results.map((r) => (idSet.has(r.id) ? { ...r, syncStatus: 'SYNCED' } : r));
    this.storage.setItem(this.storageKey, JSON.stringify(db));
  }
}

export class SyncManager {
  constructor({ storage, online = true } = {}) {
    this.storage = storage || new MemoryStorageAdapter();
    this.online = online;
    this.queueKey = 'tempo_metrics_sync_queue_v1';
    this.logKey = 'tempo_metrics_api_log_v1';
    this.queue = this._loadJson(this.queueKey, []);
    this.apiLog = this._loadJson(this.logKey, []);
    this.isSyncing = false;
    this.listeners = [];
  }

  subscribe(listener) {
    this.listeners.push(listener);
    return () => {
      this.listeners = this.listeners.filter((l) => l !== listener);
    };
  }

  _notifyListeners() {
    for (const listener of this.listeners) {
      listener();
    }
  }

  getPendingCount() {
    return this.queue.length;
  }

  getIsSyncing() {
    return this.isSyncing;
  }

  _loadJson(key, fallback) {
    try {
      const raw = this.storage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch {
      return fallback;
    }
  }

  _persist() {
    this.storage.setItem(this.queueKey, JSON.stringify(this.queue));
    this.storage.setItem(this.logKey, JSON.stringify(this.apiLog.slice(-30)));
    this._notifyListeners();
  }

  setOnline(isOnline) {
    this.online = Boolean(isOnline);
  }

  enqueue(method, endpoint, payload, entityRef = null) {
    const item = {
      id: `sync-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
      method,
      endpoint,
      payload,
      entityRef,
      createdAt: new Date().toISOString(),
      status: 'pending'
    };

    if (this.online) {
      this._recordApiCall(method, endpoint, 200, 'Synced immediately with ZTU REST API');
      return { synced: true, item };
    }

    this.queue.push(item);
    this._recordApiCall(method, endpoint, 503, 'Offline: enqueued in SyncManager');
    this._persist();
    return { synced: false, item };
  }

  flush(onItemSynced) {
    if (!this.online) {
      return { flushed: 0, remaining: this.queue.length, error: 'Сервер Політехніки недоступний (офлайн-режим)' };
    }
    const processed = [];
    while (this.queue.length > 0) {
      const item = this.queue.shift();
      this._recordApiCall(item.method, item.endpoint, 200, 'Flushed from SyncManager queue');
      if (typeof onItemSynced === 'function') {
        onItemSynced(item);
      }
      processed.push(item);
    }
    this._persist();
    return { flushed: processed.length, remaining: 0, processed };
  }

  _recordApiCall(method, endpoint, status, note) {
    this.apiLog.push({
      timestamp: new Date().toISOString(),
      method,
      endpoint: `https://api.tempo.ztu.edu.ua${endpoint}`,
      status,
      note
    });
    this._persist();
  }
}
