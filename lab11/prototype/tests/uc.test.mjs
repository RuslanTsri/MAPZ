import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { TempoMetricsApp } from '../src/store.js';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const samplesDir = path.resolve(__dirname, '../samples');

test('UC1: Вхід через Email (Тренер та Спортсмен)', () => {
  const app = new TempoMetricsApp({ online: true });
  const coach = app.loginWithEmail('coach@polissya.ztu.edu.ua', 'Тренер');
  assert.equal(coach.role, 'Тренер');
  assert.equal(app.currentUser.email, 'coach@polissya.ztu.edu.ua');

  const athlete = app.loginWithEmail('tsymbalyuk@ztu.edu.ua', 'Спортсмен');
  assert.equal(athlete.role, 'Спортсмен');
  assert.throws(() => app.loginWithEmail('invalid-email'), /коректну адресу/);
});

test('UC2: Керування командами (CRUD)', () => {
  const app = new TempoMetricsApp({ online: true });
  const initialCount = app.state.teams.length;
  const team = app.createTeam({ name: 'Полісся U-21', category: 'Футбол' });
  assert.equal(app.state.teams.length, initialCount + 1);

  const updated = app.updateTeam(team.id, { name: 'Полісся U-21 (основна)' });
  assert.equal(updated.name, 'Полісся U-21 (основна)');

  app.deleteTeam(team.id);
  assert.equal(app.state.teams.length, initialCount);
});

test('UC3 + UC4: Імпорт списку гравців із CSV з валідацією рядків', () => {
  const app = new TempoMetricsApp({ online: true });
  const csvText = fs.readFileSync(path.join(samplesDir, 'players_polissya.csv'), 'utf8');
  const preview = app.previewImportCsv(csvText);

  assert.equal(preview.valid.length, 3);
  assert.equal(preview.invalid.length, 1);

  const before = app.state.players.length;
  const added = app.commitImportedPlayers('t-1', preview.valid);
  assert.equal(added.length, 3);
  assert.equal(app.state.players.length, before + 3);
});

test('UC3 + UC5: Імпорт списку гравців із XLSX', async () => {
  const app = new TempoMetricsApp({ online: true });
  const xlsxBuf = fs.readFileSync(path.join(samplesDir, 'players_polissya.xlsx'));
  const ab = xlsxBuf.buffer.slice(xlsxBuf.byteOffset, xlsxBuf.byteOffset + xlsxBuf.byteLength);
  const preview = await app.previewImportXlsx(ab);

  assert.equal(preview.valid.length, 2);
  assert.equal(preview.invalid.length, 0);
  const added = app.commitImportedPlayers('t-2', preview.valid);
  assert.equal(added[0].fullName, 'Владислав Петренко');
});

test('UC6 + UC7 + UC8: Створення сесії, симуляція Bluetooth-сенсора, підтвердження та is_best', () => {
  const app = new TempoMetricsApp({ online: true });
  const session = app.createSession({
    teamId: 't-1',
    title: 'Спринт-тест грудень',
    testType: 'Спринт 30м',
    date: '2026-12-04'
  });
  assert.equal(session.status, 'Вимірювання');

  const m = app.simulateBluetoothMeasurement({
    sessionId: session.id,
    playerId: 'p-1',
    customFullTime: 3.79
  });
  assert.equal(m.gates.length, 4);
  assert.equal(m.fullTime, 3.79);

  const saved = app.confirmPendingMeasurement();
  assert.equal(saved.is_best, true);
  assert.equal(saved.synced, true);
});

test('UC7 (альтернативний потік): Відхилення некоректного виміру та ліміт 3 спроб', () => {
  const app = new TempoMetricsApp({ online: true });
  const session = app.createSession({ teamId: 't-1', title: 'Тест відхилення' });
  for (let i = 0; i < 3; i += 1) {
    app.simulateBluetoothMeasurement({ sessionId: session.id, playerId: 'p-2', customFullTime: 4.5 });
    app.rejectPendingMeasurement();
  }
  assert.equal(session.attempts, 3);
  assert.equal(session.status, 'Призупинена');
});

test('UC9 + UC10: Командні та загальні рейтинги + експорт аналітики (CSV/JSON)', () => {
  const app = new TempoMetricsApp({ online: true });
  const rankings = app.getRankings({ teamId: 't-1' });
  assert.ok(rankings.length >= 3);
  assert.ok(rankings[0].bestTime <= rankings[1].bestTime);

  const csvExport = app.exportAnalytics({ teamId: 't-1', format: 'csv' });
  assert.match(csvExport.content, /Rank;Player;Number;Team;BestTime_s;Gates;Attempts/);

  const jsonExport = app.exportAnalytics({ teamId: 'ALL', format: 'json' });
  const parsed = JSON.parse(jsonExport.content);
  assert.ok(parsed.rankings.length >= 3);
});

test('UC11: Офлайн-черга SyncManager та синхронізація з REST API Політехніки', () => {
  const app = new TempoMetricsApp({ online: false });
  app.simulateBluetoothMeasurement({ sessionId: 's-2', playerId: 'p-2', customFullTime: 3.99 });
  const offlineResult = app.confirmPendingMeasurement();

  assert.equal(offlineResult.synced, false);
  assert.equal(app.sync.queue.length, 1);

  app.sync.setOnline(true);
  const flushRes = app.syncWithServer();
  assert.equal(flushRes.flushed, 1);
  assert.equal(app.sync.queue.length, 0);
  assert.equal(offlineResult.synced, true);
});

test('UC12: Перевірка та застосування OTA-оновлень Expo Updates', () => {
  const app = new TempoMetricsApp({ online: true });
  const check = app.checkOtaUpdates();
  assert.equal(check.updateAvailable, true);
  assert.equal(check.availableVersion, '1.2.1');

  const applied = app.applyOtaUpdate();
  assert.equal(applied.currentVersion, '1.2.1');
  assert.equal(applied.updateAvailable, false);
});

test('Інваріанти (Z/VDM-SL/Alloy): fullTime > 0, унікальність is_best та блокування завершеної сесії', () => {
  const app = new TempoMetricsApp({ online: true });
  const session = app.createSession({ teamId: 't-1', title: 'Перевірка інваріантів' });

  // Інваріант fullTime > 0
  assert.throws(
    () => app.simulateBluetoothMeasurement({ sessionId: session.id, playerId: 'p-1', customFullTime: 0 }),
    /fullTime > 0/
  );
  assert.throws(
    () => app.simulateBluetoothMeasurement({ sessionId: session.id, playerId: 'p-1', customFullTime: -1.5 }),
    /fullTime > 0/
  );

  // Інваріант унікальності is_best при однаковому найкращому часі
  app.simulateBluetoothMeasurement({ sessionId: session.id, playerId: 'p-1', customFullTime: 3.5 });
  app.confirmPendingMeasurement();
  app.simulateBluetoothMeasurement({ sessionId: session.id, playerId: 'p-1', customFullTime: 3.5 });
  app.confirmPendingMeasurement();
  const bestCount = app.state.results.filter((r) => r.playerId === 'p-1' && r.is_best).length;
  assert.equal(bestCount, 1);

  // Прихований шлях: вимірювання в завершеній сесії заборонено
  session.status = 'Завершена';
  assert.throws(
    () => app.simulateBluetoothMeasurement({ sessionId: session.id, playerId: 'p-1', customFullTime: 3.9 }),
    /завершено/
  );
});

test('SyncManager: підписка subscribe() та getPendingCount()', () => {
  const app = new TempoMetricsApp({ online: false });
  let notifications = 0;
  const unsub = app.sync.subscribe(() => {
    notifications += 1;
  });

  app.simulateBluetoothMeasurement({ sessionId: 's-2', playerId: 'p-2', customFullTime: 4.12 });
  app.confirmPendingMeasurement();
  assert.equal(app.sync.getPendingCount(), 1);
  assert.ok(notifications >= 1);

  unsub();
});
