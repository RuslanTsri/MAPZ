import { createSeedData } from './seed.js';
import { parseCsvRows, parseXlsxRows, validatePlayerImportRows } from './importers.js';
import { MemoryStorageAdapter, SyncManager } from './syncManager.js';
import { ResultEntity, SessionStatus, SyncStatus, DomainInvariantError } from './domain.js';

export const BLE_CONFIG = {
  SERVICE_UUID: '55535343-fe7d-4ae5-8fa9-9fafd205e455',
  DEVICE_NAME_PREFIX: ['STM32BLE'],
  RETRY_CONNECT_COUNT: 3,
  CONNECT_TIMEOUT: 15000,
  EXPECTED_SENSORS: 5,
  MTU_SIZE: 256
};

export class TempoMetricsApp {
  constructor({ storage, online = true } = {}) {
    this.storage = storage || new MemoryStorageAdapter();
    this.dataKey = 'tempo_metrics_db_v1';
    this.sync = new SyncManager({ storage: this.storage, online });
    this.state = this._loadState();
    this.currentUser = null;
    this.pendingMeasurement = null;
  }

  _loadState() {
    try {
      const raw = this.storage.getItem(this.dataKey);
      if (raw) return JSON.parse(raw);
    } catch {
      // ignore corrupted storage and fall back to seed
    }
    const seed = createSeedData();
    this.storage.setItem(this.dataKey, JSON.stringify(seed));
    return seed;
  }

  _saveState() {
    this.storage.setItem(this.dataKey, JSON.stringify(this.state));
  }

  resetSeed() {
    this.state = createSeedData();
    this.sync.queue = [];
    this.sync.apiLog = [];
    this.sync._persist();
    this._saveState();
    return this.state;
  }

  // UC1: Вхід через Email (Тренер / Спортсмен)
  loginWithEmail(email, role = 'Тренер') {
    const cleanEmail = String(email || '').trim().toLowerCase();
    if (!cleanEmail || !cleanEmail.includes('@')) {
      throw new Error('Вкажіть коректну адресу електронної пошти (email)');
    }
    let user = this.state.users.find((u) => u.email.toLowerCase() === cleanEmail);
    if (!user) {
      user = {
        id: `u-${Date.now()}`,
        email: cleanEmail,
        name: cleanEmail.split('@')[0],
        role: role === 'Спортсмен' ? 'Спортсмен' : 'Тренер'
      };
      this.state.users.push(user);
      this._saveState();
    }
    this.currentUser = user;
    this.sync.enqueue('POST', '/api/auth/email', { email: cleanEmail, role: user.role });
    return user;
  }

  logout() {
    this.currentUser = null;
  }

  // UC2: Керування командами (CRUD)
  createTeam({ name, category }) {
    const cleanName = String(name || '').trim();
    if (!cleanName) throw new Error('Назва команди обовʼязкова');
    const team = {
      id: `t-${Date.now()}-${Math.random().toString(36).slice(2, 5)}`,
      name: cleanName,
      category: String(category || 'Загальна підготовка').trim(),
      coachEmail: this.currentUser?.email || 'coach@polissya.ztu.edu.ua'
    };
    this.state.teams.push(team);
    this._saveState();
    this.sync.enqueue('POST', '/api/teams', team);
    return team;
  }

  updateTeam(teamId, { name, category }) {
    const team = this.state.teams.find((t) => t.id === teamId);
    if (!team) throw new Error('Команду не знайдено');
    if (name !== undefined && String(name).trim()) team.name = String(name).trim();
    if (category !== undefined) team.category = String(category).trim();
    this._saveState();
    this.sync.enqueue('PUT', `/api/teams/${teamId}`, team);
    return team;
  }

  deleteTeam(teamId) {
    const idx = this.state.teams.findIndex((t) => t.id === teamId);
    if (idx === -1) throw new Error('Команду не знайдено');
    this.state.teams.splice(idx, 1);
    this.state.players = this.state.players.filter((p) => p.teamId !== teamId);
    this._saveState();
    this.sync.enqueue('DELETE', `/api/teams/${teamId}`, { teamId });
    return true;
  }

  // UC3, UC4, UC5: Імпорт гравців із CSV та XLSX
  previewImportCsv(csvText) {
    return validatePlayerImportRows(parseCsvRows(csvText));
  }

  async previewImportXlsx(arrayBuffer) {
    const rows = await parseXlsxRows(arrayBuffer);
    return validatePlayerImportRows(rows);
  }

  commitImportedPlayers(teamId, validRows) {
    const team = this.state.teams.find((t) => t.id === teamId);
    if (!team) throw new Error('Оберіть існуючу команду для імпорту');
    const added = [];
    for (const row of validRows) {
      const player = {
        id: `p-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
        teamId,
        fullName: row.fullName,
        number: row.number,
        position: row.position
      };
      this.state.players.push(player);
      added.push(player);
    }
    this._saveState();
    this.sync.enqueue('POST', '/api/players/import', { teamId, count: added.length });
    return added;
  }

  // UC6: Створення тренувальної сесії
  createSession({ teamId, title, testType, date }) {
    const team = this.state.teams.find((t) => t.id === teamId);
    if (!team) throw new Error('Команду не знайдено');
    const cleanTitle = String(title || '').trim();
    if (!cleanTitle) throw new Error('Назва сесії обовʼязкова');

    const session = {
      id: `s-${Date.now()}-${Math.random().toString(36).slice(2, 5)}`,
      teamId,
      title: cleanTitle,
      testType: String(testType || 'Спринт 30м (4 гейти)').trim(),
      date: date || new Date().toISOString().slice(0, 10),
      status: SessionStatus.SCHEDULED, // T1+T2: Draft -> Scheduled (schedule())
      attempts: 0,
      historyState: null
    };
    this.state.sessions.push(session);
    this._saveState();
    this.sync.enqueue('POST', '/api/sessions', session);
    return session;
  }

  // UC7 & UC8: Симуляція Bluetooth-сенсора часу + підтвердження/відхилення результату
  simulateBluetoothMeasurement({ sessionId, playerId, customFullTime } = {}) {
    const session = this.state.sessions.find((s) => s.id === sessionId);
    if (!session) throw new Error('Сесію не знайдено');
    const player = this.state.players.find((p) => p.id === playerId);
    if (!player) throw new Error('Спортсмена не знайдено');
    if (session.status === SessionStatus.COMPLETED || session.status === SessionStatus.CANCELLED) {
      throw new Error('Сесія не активна для вимірювання');
    }

    const fullTime = Number(
      customFullTime !== undefined
        ? customFullTime
        : (3.85 + Math.random() * 0.65).toFixed(2)
    );
    if (!Number.isFinite(fullTime) || fullTime <= 0) {
      throw new DomainInvariantError('Час вимірювання має бути додатнім (fullTime > 0)');
    }
    const gates = [
      Number((fullTime * 0.28).toFixed(2)),
      Number((fullTime * 0.52).toFixed(2)),
      Number((fullTime * 0.76).toFixed(2)),
      fullTime
    ];

    this.pendingMeasurement = {
      sessionId,
      playerId,
      fullTime,
      gates,
      sensorId: `${BLE_CONFIG.DEVICE_NAME_PREFIX[0]}-01`,
      measuredAt: new Date().toISOString()
    };
    return this.pendingMeasurement;
  }

  confirmPendingMeasurement() {
    if (!this.pendingMeasurement) {
      throw new Error('Немає активного вимірювання для підтвердження');
    }
    const { sessionId, playerId, fullTime, gates } = this.pendingMeasurement;
    const session = this.state.sessions.find((s) => s.id === sessionId);
    if (!session) throw new Error('Сесію не знайдено');

    const candidate = new ResultEntity({
      id: `r-${Date.now()}-${Math.random().toString(36).slice(2, 5)}`,
      sessionId,
      playerId,
      fullTime,
      gates,
      isBest: false,
      syncStatus: SyncStatus.LOCAL_ONLY,
      createdAt: new Date().toISOString()
    });
    const result = {
      id: candidate.id,
      sessionId: candidate.sessionId,
      playerId: candidate.playerId,
      fullTime: candidate.fullTime,
      gates: candidate.gates,
      is_best: candidate.isBest,
      synced: false,
      createdAt: candidate.createdAt
    };
    this.state.results.push(result);
    this._recalculateIsBest(playerId);

    const syncRes = this.sync.enqueue('POST', '/api/results', result, { type: 'result', id: result.id });
    result.synced = syncRes.synced;
    session.attempts = (session.attempts || 0) + 1;
    this.pendingMeasurement = null;
    this._saveState();
    return result;
  }

  rejectPendingMeasurement() {
    if (!this.pendingMeasurement) return null;
    const session = this.state.sessions.find((s) => s.id === this.pendingMeasurement.sessionId);
    if (session) {
      session.attempts = (session.attempts || 0) + 1;
      if (session.attempts >= 3) {
        session.status = SessionStatus.CANCELLED;
      }
      this._saveState();
    }
    this.pendingMeasurement = null;
    return session;
  }

  _recalculateIsBest(playerId) {
    const playerResults = this.state.results.filter((r) => r.playerId === playerId);
    if (playerResults.length === 0) return;
    const minTime = Math.min(...playerResults.map((r) => r.fullTime));
    let marked = false;
    for (const r of playerResults) {
      if (r.fullTime === minTime && !marked) {
        r.is_best = true;
        marked = true;
      } else {
        r.is_best = false;
      }
    }
  }

  // UC9: Командні та загальні рейтинги
  getRankings({ teamId = 'ALL' } = {}) {
    const players = teamId === 'ALL'
      ? this.state.players
      : this.state.players.filter((p) => p.teamId === teamId);

    const rows = [];
    for (const player of players) {
      const pResults = this.state.results.filter((r) => r.playerId === player.id);
      if (pResults.length === 0) continue;
      const best = pResults.find((r) => r.is_best) || pResults.reduce((a, b) => (a.fullTime <= b.fullTime ? a : b));
      const team = this.state.teams.find((t) => t.id === player.teamId);
      rows.push({
        playerId: player.id,
        fullName: player.fullName,
        number: player.number,
        teamName: team ? team.name : '—',
        bestTime: best.fullTime,
        gates: best.gates,
        attemptsCount: pResults.length,
        is_best: best.is_best
      });
    }
    rows.sort((a, b) => a.bestTime - b.bestTime);
    return rows.map((r, i) => ({ rank: i + 1, ...r }));
  }

  // UC10: Експорт аналітики для тренерського штабу
  exportAnalytics({ teamId = 'ALL', format = 'csv' } = {}) {
    const rankings = this.getRankings({ teamId });
    if (rankings.length === 0) {
      throw new Error('Для обраного фільтра немає результатів для експорту');
    }
    const hasUnsynced = this.sync.queue.length > 0;
    this.sync.enqueue('GET', '/api/analytics/export', { teamId, format });

    if (format === 'json') {
      return {
        filename: `tempo-metrics-analytics-${teamId}.json`,
        mimeType: 'application/json',
        hasUnsynced,
        content: JSON.stringify({ exportedAt: new Date().toISOString(), teamId, rankings }, null, 2)
      };
    }

    const header = 'Rank;Player;Number;Team;BestTime_s;Gates;Attempts';
    const lines = rankings.map((r) =>
      `${r.rank};${r.fullName};${r.number};${r.teamName};${r.bestTime};"${r.gates.join(', ')}";${r.attemptsCount}`
    );
    return {
      filename: `tempo-metrics-analytics-${teamId}.csv`,
      mimeType: 'text/csv;charset=utf-8',
      hasUnsynced,
      content: [header, ...lines].join('\n')
    };
  }

  // UC11: Синхронізація черги SyncManager
  syncWithServer() {
    const res = this.sync.flush((item) => {
      if (item.entityRef?.type === 'result') {
        const found = this.state.results.find((r) => r.id === item.entityRef.id);
        if (found) found.synced = true;
      }
    });
    this._saveState();
    return res;
  }

  // UC12: Перевірка OTA-оновлень Expo Updates
  checkOtaUpdates() {
    const nextVersion = this.state.ota.currentVersion === '1.2.0' ? '1.2.1' : '1.2.0';
    this.state.ota.lastCheckedAt = new Date().toISOString();
    this.state.ota.updateAvailable = true;
    this.state.ota.availableVersion = nextVersion;
    this._saveState();
    this.sync.enqueue('GET', '/api/ota/expo-updates-manifest', { current: this.state.ota.currentVersion });
    return { ...this.state.ota };
  }

  applyOtaUpdate() {
    if (!this.state.ota.updateAvailable) return { ...this.state.ota };
    this.state.ota.currentVersion = this.state.ota.availableVersion;
    this.state.ota.updateAvailable = false;
    delete this.state.ota.availableVersion;
    this._saveState();
    return { ...this.state.ota };
  }
}
