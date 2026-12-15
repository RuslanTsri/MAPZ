import test from 'node:test';
import assert from 'node:assert/strict';
import { TrainingSessionStateMachine, SessionStatus, ResultEntity } from '../src/domain.js';

function driveTo(state) {
  const sm = new TrainingSessionStateMachine();
  if (state === SessionStatus.DRAFT) return sm;
  sm.transition('createSession'); // T1
  if (state === SessionStatus.SCHEDULED) return sm;
  if (state === SessionStatus.CANCELLED) { sm.transition('cancel'); return sm; }
  sm.transition('start'); // T4
  if (state === SessionStatus.PREPARING) return sm;
  sm.transition('onSensorReady'); // T6
  if (state === SessionStatus.MEASURING) return sm;
  sm.transition('recordResult'); // T7
  if (state === SessionStatus.CHECKING) return sm;
  throw new Error('use direct transitions for later states');
}

test('ТК-01 Успішний шлях до завершення (T1,T4,T6,T7,T9,T15,T16)', () => {
  const sm = new TrainingSessionStateMachine();
  assert.equal(sm.transition('createSession').id, 'T1');
  assert.equal(sm.transition('start').id, 'T4');
  assert.equal(sm.transition('onSensorReady').id, 'T6');
  assert.equal(sm.transition('recordResult').id, 'T7');
  assert.equal(sm.transition('confirmResults', { hasValidResult: true }).id, 'T9');
  assert.equal(sm.status, SessionStatus.SYNCING);
  assert.equal(sm.transition('confirmSync').id, 'T15');
  assert.equal(sm.status, SessionStatus.COMPLETED);
  assert.equal(sm.transition('archive').id, 'T16');
});

test('ТК-02 Офлайн таймаут і відновлення (T11,T12,T15)', () => {
  const sm = driveTo(SessionStatus.CHECKING);
  sm.transition('confirmResults', { hasValidResult: true }); // to SYNCING
  assert.equal(sm.transition('onSyncTimeout').id, 'T11');
  assert.equal(sm.status, SessionStatus.PENDING_SYNC);
  assert.equal(sm.transition('onConnectionRestored').id, 'T12');
  assert.equal(sm.status, SessionStatus.SYNCING);
  assert.equal(sm.transition('confirmSync').id, 'T15');
});

test('ТК-03 Пауза та відновлення через H* (T13,T14)', () => {
  const sm = driveTo(SessionStatus.MEASURING);
  sm.attempts = 1;
  assert.equal(sm.transition('pause').id, 'T13');
  assert.equal(sm.status, SessionStatus.PAUSED);
  assert.equal(sm.historyState, SessionStatus.MEASURING);
  const r = sm.transition('resume');
  assert.equal(r.id, 'T14');
  assert.equal(sm.status, SessionStatus.MEASURING);
});

test('ТК-04 Скасування до старту (T2,T5)', () => {
  const sm = new TrainingSessionStateMachine();
  sm.transition('createSession');
  assert.equal(sm.transition('cancel').id, 'T5');
  assert.equal(sm.status, SessionStatus.CANCELLED);
});

test('ТК-05 Повторний вимір після відхилення (T7,T8,T7,T9)', () => {
  const sm = driveTo(SessionStatus.CHECKING);
  sm.attempts = 0;
  assert.equal(sm.transition('rejectMeasurement').id, 'T8');
  sm.attempts = 1;
  assert.equal(sm.status, SessionStatus.MEASURING);
  assert.equal(sm.transition('recordResult').id, 'T7');
  sm.attempts = 1;
  assert.equal(sm.transition('confirmResults', { hasValidResult: true }).id, 'T9');
});

test('ТК-06 Guard attempts < 3: межа 2 < 3 дозволено', () => {
  const sm = driveTo(SessionStatus.CHECKING);
  sm.attempts = 2;
  const check = sm.canTransition('rejectMeasurement');
  assert.equal(check.ok, true);
});

test('ТК-07 Guard attempts < 3: межа 3 < 3 заборонено', () => {
  const sm = driveTo(SessionStatus.CHECKING);
  sm.attempts = 3;
  const check = sm.canTransition('rejectMeasurement');
  assert.equal(check.ok, false);
  assert.match(check.reason, /attempts < 3/);
});

test('ТК-08 Помилковий перехід: start із Draft без createSession', () => {
  const sm = new TrainingSessionStateMachine();
  assert.throws(() => sm.transition('start'), /Недопустимий перехід/);
});

test('ТК-09 Внутрішня дія updateSensorStatus не змінює стан', () => {
  const sm = driveTo(SessionStatus.MEASURING);
  // I1 не є переходом у таблиці; стан не має змінюватися
  assert.throws(() => sm.transition('updateSensorStatus'), /Недопустимий перехід/);
  assert.equal(sm.status, SessionStatus.MEASURING);
});

test('ТК-10 Негативний: recordResult у Підготовці', () => {
  const sm = driveTo(SessionStatus.PREPARING);
  assert.throws(() => sm.transition('recordResult'), /Недопустимий перехід/);
});

test('ТК-11 Негативний: pause у Завершена', () => {
  const sm = driveTo(SessionStatus.CHECKING);
  sm.transition('confirmResults', { hasValidResult: true });
  sm.transition('confirmSync');
  assert.equal(sm.status, SessionStatus.COMPLETED);
  assert.throws(() => sm.transition('pause'), /Недопустимий перехід/);
});

test('ТК-12 Негативний: confirmSync у ОчікуєСинхронізації', () => {
  const sm = driveTo(SessionStatus.CHECKING);
  sm.transition('confirmResults', { hasValidResult: true });
  sm.transition('onSyncTimeout');
  assert.equal(sm.status, SessionStatus.PENDING_SYNC);
  assert.throws(() => sm.transition('confirmSync'), /Недопустимий перехід/);
});

test('ТК-13 Скасування з Чернетки (T3 scenario alt -> T2)', () => {
  const sm = new TrainingSessionStateMachine();
  assert.equal(sm.transition('cancel').id, 'T2');
  assert.equal(sm.status, SessionStatus.CANCELLED);
});

test('ТК-14 Негативний: confirmResults без валідного результату / cancelWithoutResults з результатом', () => {
  const sm = driveTo(SessionStatus.CHECKING);
  assert.throws(() => sm.transition('confirmResults', { hasValidResult: false }), /Немає валідного результату/);
  assert.throws(() => sm.transition('cancelWithoutResults', { hasValidResult: true }), /Є валідний результат/);
});

test('Доменний інваріант Result: fullTime>0 та gates>=0', () => {
  assert.throws(() => new ResultEntity({ id: 'r', sessionId: 's', playerId: 'p', fullTime: 0, gates: [1] }), /fullTime/);
  assert.throws(() => new ResultEntity({ id: 'r', sessionId: 's', playerId: 'p', fullTime: 1, gates: [-1] }), /gates/);
  const r = new ResultEntity({ id: 'r', sessionId: 's', playerId: 'p', fullTime: 4.2, gates: [1, 2, 3, 4.2] });
  assert.equal(r.averageGateSplit(), 1.0667);
});
