export const SessionStatus = Object.freeze({
  DRAFT: 'Draft',
  SCHEDULED: 'Scheduled',
  IN_PROGRESS: 'InProgress',
  PREPARING: 'Preparing',
  MEASURING: 'Measuring',
  CHECKING: 'Checking',
  SYNCING: 'Syncing',
  PENDING_SYNC: 'PendingSync',
  PAUSED: 'Paused',
  COMPLETED: 'Completed',
  CANCELLED: 'Cancelled'
});

export const IN_PROGRESS_SUBSTATES = Object.freeze([
  SessionStatus.PREPARING,
  SessionStatus.MEASURING,
  SessionStatus.CHECKING,
  SessionStatus.SYNCING,
  SessionStatus.PENDING_SYNC
]);

export const SyncStatus = Object.freeze({
  LOCAL_ONLY: 'LOCAL_ONLY',
  QUEUED: 'QUEUED',
  SYNCED: 'SYNCED'
});

export const SensorStatus = Object.freeze({
  DISCONNECTED: 'DISCONNECTED',
  CONNECTING: 'CONNECTING',
  READY: 'READY',
  TIMEOUT: 'TIMEOUT'
});

export const AthleteStatus = Object.freeze({
  ACTIVE: 'ACTIVE',
  INJURED: 'INJURED',
  INACTIVE: 'INACTIVE'
});

// Lab02/Lab05 transitions for TrainingSession (T1-T16, aligned with state diagram)
export const TRANSITIONS = Object.freeze([
  { id: 'T1', from: null, event: 'create', to: SessionStatus.DRAFT, note: 'initial creation [*] -> Draft' },
  { id: 'T2', from: SessionStatus.DRAFT, event: 'schedule', to: SessionStatus.SCHEDULED },
  { id: 'T3', from: SessionStatus.DRAFT, event: 'cancel', to: SessionStatus.CANCELLED },
  { id: 'T4', from: SessionStatus.SCHEDULED, event: 'start', to: SessionStatus.PREPARING, guard: "team != null && testType != ''" },
  { id: 'T5', from: SessionStatus.SCHEDULED, event: 'cancel', to: SessionStatus.CANCELLED },
  { id: 'T6', from: SessionStatus.PREPARING, event: 'onSensorReady', to: SessionStatus.MEASURING },
  { id: 'T7', from: SessionStatus.MEASURING, event: 'recordResult', to: SessionStatus.CHECKING },
  { id: 'T8', from: SessionStatus.CHECKING, event: 'rejectMeasurement', to: SessionStatus.MEASURING, guard: 'attempts < 3' },
  { id: 'T9', from: SessionStatus.CHECKING, event: 'confirmResults', to: SessionStatus.SYNCING, guard: 'hasValidResult == true' },
  { id: 'T10', from: SessionStatus.CHECKING, event: 'cancelWithoutResults', to: SessionStatus.CANCELLED, guard: 'attempts >= 3 && !hasValidResult' },
  { id: 'T11', from: SessionStatus.SYNCING, event: 'onSyncTimeout', to: SessionStatus.PENDING_SYNC },
  { id: 'T12', from: SessionStatus.PENDING_SYNC, event: 'onConnectionRestored', to: SessionStatus.SYNCING },
  { id: 'T13', from: SessionStatus.MEASURING, event: 'pause', to: SessionStatus.PAUSED },
  { id: 'T14', from: SessionStatus.PAUSED, event: 'resume', to: 'H*' },
  { id: 'T15', from: SessionStatus.SYNCING, event: 'confirmSync', to: SessionStatus.COMPLETED },
  { id: 'T16', from: SessionStatus.COMPLETED, event: 'archive', to: SessionStatus.COMPLETED }
]);

export class DomainInvariantError extends Error {}

export class Syncable {
  buildPayload() {
    return { ...this };
  }
  markSynced() {
    this.syncStatus = SyncStatus.SYNCED;
  }
}

export class User {
  constructor({ id, email, fullName } = {}) {
    if (new.target === User) {
      throw new TypeError('User is an abstract class');
    }
    this.id = id;
    this.email = email;
    this.fullName = fullName;
  }

  authenticate(email) {
    return { email: email || this.email, token: `tok-${this.id || 'user'}` };
  }

  updateEmail(email) {
    this.email = String(email || '').trim().toLowerCase();
  }
}

export class Coach extends User {
  constructor({ id, email, fullName, coachCode = 'C-01', active = true, teamsCreated = 0 } = {}) {
    super({ id, email, fullName });
    this.coachCode = coachCode;
    this.active = active;
    this.teamsCreated = teamsCreated;
  }

  createTeam(name) {
    this.teamsCreated += 1;
    return new Team({ id: `t-${Date.now()}`, name, coachId: this.id });
  }

  exportAnalytics(team) {
    return { teamId: team?.id || null, exportedAt: new Date().toISOString() };
  }
}

export class Athlete extends User {
  constructor({ id, email, fullName, athleteCode = 'A-01', birthDate = null, participationStatus = AthleteStatus.ACTIVE } = {}) {
    super({ id, email, fullName });
    this.athleteCode = athleteCode;
    this.birthDate = birthDate;
    this.participationStatus = participationStatus;
  }

  viewResults(results = [], playerId = this.id) {
    return results.filter((r) => r.playerId === playerId || r.athleteId === this.id);
  }

  updateProfile(fullName) {
    this.fullName = String(fullName || '').trim();
  }
}

export class Team extends Syncable {
  constructor({ id, name, coachId = null, createdAt = new Date().toISOString(), players = [] } = {}) {
    super();
    this.id = id;
    this.name = name;
    this.coachId = coachId;
    this.createdAt = createdAt;
    this.players = players;
    this.syncStatus = SyncStatus.LOCAL_ONLY;
  }

  rename(name) {
    this.name = String(name || '').trim();
  }

  addPlayer(player) {
    this.players.push(player);
  }
}

export class Player extends Syncable {
  constructor({ id, teamId, fullName, jerseyNumber = 0, externalCode = '' } = {}) {
    super();
    this.id = id;
    this.teamId = teamId;
    this.fullName = fullName;
    this.jerseyNumber = jerseyNumber;
    this.externalCode = externalCode;
    this.syncStatus = SyncStatus.LOCAL_ONLY;
  }

  updateData(data = {}) {
    Object.assign(this, data);
  }

  changeTeam(team) {
    this.teamId = team?.id || null;
  }
}

export class BluetoothSensor {
  constructor({ id = 'ble-1', deviceName = 'STM32BLE-01', connectionStatus = SensorStatus.DISCONNECTED } = {}) {
    this.id = id;
    this.deviceName = deviceName;
    this.connectionStatus = connectionStatus;
  }

  connect() {
    this.connectionStatus = SensorStatus.READY;
    return true;
  }

  readMeasurement(fullTime = 3.85) {
    return fullTime;
  }

  retryMeasurement(fullTime = 3.82) {
    return fullTime;
  }

  disconnect() {
    this.connectionStatus = SensorStatus.DISCONNECTED;
  }
}

export class Result extends Syncable {
  constructor({ id, sessionId, playerId, fullTime, gates = [], isBest = false, syncStatus = SyncStatus.LOCAL_ONLY, createdAt = new Date().toISOString() }) {
    super();
    this.id = id;
    this.sessionId = sessionId;
    this.playerId = playerId;
    this.fullTime = fullTime;
    this.gates = gates;
    this.isBest = isBest;
    this.syncStatus = syncStatus;
    this.createdAt = createdAt;
    this.validate();
  }

  static initDraft(sessionId, playerId) {
    return { sessionId, playerId, status: 'Draft' };
  }

  recordMeasurement(fullTime, gates = []) {
    this.fullTime = fullTime;
    this.gates = gates;
    this.validate();
  }

  finalize(isBest = false) {
    this.isBest = Boolean(isBest);
  }

  validate() {
    if (!Number.isFinite(this.fullTime) || this.fullTime <= 0) throw new DomainInvariantError('fullTime має бути > 0');
    if (!Array.isArray(this.gates) || this.gates.some((g) => !Number.isFinite(g) || g < 0)) {
      throw new DomainInvariantError('gates мають бути невідʼємними числами');
    }
    return true;
  }

  averageGateSplit() {
    if (this.gates.length < 2) return this.fullTime;
    const splits = [];
    for (let i = 1; i < this.gates.length; i += 1) splits.push(this.gates[i] - this.gates[i - 1]);
    return Number((splits.reduce((a, b) => a + b, 0) / splits.length).toFixed(4));
  }
}

export const ResultEntity = Result;

export class TrainingSession extends Syncable {
  constructor({ id = null, teamId = null, testType = '', startedAt = null, status = SessionStatus.DRAFT, attempts = 0, historyState = null } = {}) {
    super();
    this.id = id;
    this.teamId = teamId;
    this.testType = testType;
    this.startedAt = startedAt;
    this.status = status;
    this.attempts = attempts;
    this.historyState = historyState;
    this.sensorStatus = SensorStatus.DISCONNECTED;
    this.syncStatus = SyncStatus.LOCAL_ONLY;
  }

  isInProgress() {
    return IN_PROGRESS_SUBSTATES.includes(this.status);
  }

  getCompositeState() {
    return this.isInProgress() ? SessionStatus.IN_PROGRESS : this.status;
  }

  canTransition(event, context = {}) {
    const t = TRANSITIONS.find((x) => x.event === event && (Array.isArray(x.from) ? x.from.includes(this.status) : x.from === this.status));
    if (!t) return { ok: false, reason: `Недопустимий перехід: ${event} зі стану ${this.status}` };
    if (event === 'rejectMeasurement' && !(this.attempts < 3)) return { ok: false, reason: 'Guard attempts < 3 не виконано', transition: t };
    if (event === 'confirmResults' && !context.hasValidResult) return { ok: false, reason: 'Немає валідного результату', transition: t };
    if (event === 'cancelWithoutResults' && context.hasValidResult) return { ok: false, reason: 'Є валідний результат', transition: t };
    return { ok: true, transition: t };
  }

  transition(event, context = {}) {
    const check = this.canTransition(event, context);
    if (!check.ok) throw new DomainInvariantError(check.reason);
    const t = check.transition;
    if (event === 'pause') this.historyState = this.status;
    if (event === 'resume') {
      this.status = this.historyState || SessionStatus.MEASURING;
      this.historyState = null;
      return { id: t.id, to: this.status };
    }
    this.status = t.to;
    return { id: t.id, to: this.status };
  }

  schedule() { return this.transition('schedule'); }
  start(startedAt = new Date().toISOString()) { this.startedAt = startedAt; return this.transition('start'); }
  prepareSensor() { this.sensorStatus = SensorStatus.CONNECTING; }
  onSensorReady() { this.sensorStatus = SensorStatus.READY; return this.transition('onSensorReady'); }
  startMeasurement() { this.sensorStatus = SensorStatus.READY; }
  stopMeasurement() {}
  updateSensorStatus(status) { this.sensorStatus = status; }
  recordResult() { this.attempts += 1; return this.transition('recordResult'); }
  rejectMeasurement() { return this.transition('rejectMeasurement'); }
  confirmResults(context = { hasValidResult: true }) { return this.transition('confirmResults', context); }
  pause() { return this.transition('pause'); }
  resume() { return this.transition('resume'); }
  cancel() { return this.transition('cancel'); }
  cancelWithoutResults(context = { hasValidResult: false }) { return this.transition('cancelWithoutResults', context); }
  archive() { return this.transition('archive'); }
}

export const TrainingSessionStateMachine = TrainingSession;
