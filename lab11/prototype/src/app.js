import { TempoMetricsApp } from './store.js';

const app = new TempoMetricsApp({
  storage: typeof localStorage !== 'undefined' ? localStorage : undefined,
  online: true
});

let pendingImport = null;

const $ = (id) => document.getElementById(id);

function showToast(msg) {
  const el = $('toast');
  el.textContent = msg;
  el.classList.remove('hidden');
  clearTimeout(showToast._t);
  showToast._t = setTimeout(() => el.classList.add('hidden'), 3500);
}

function renderAll() {
  // User badge
  const badge = $('userBadge');
  if (app.currentUser) {
    badge.textContent = `${app.currentUser.name} (${app.currentUser.role})`;
    badge.className = 'badge badge-ok';
  } else {
    badge.textContent = 'Гість (не авторизовано)';
    badge.className = 'badge badge-muted';
  }

  // Sync status
  $('syncQueueCount').textContent = String(app.sync.queue.length);
  $('onlineLabel').textContent = app.sync.online ? 'REST API ЖТДУ: Онлайн' : 'REST API ЖТДУ: Офлайн';

  // Teams list & selects
  const teamsList = $('teamsList');
  teamsList.innerHTML = '';
  for (const t of app.state.teams) {
    const count = app.state.players.filter((p) => p.teamId === t.id).length;
    const li = document.createElement('li');
    li.innerHTML = `<span><strong>${t.name}</strong> · ${t.category} (${count} гравців)</span>`;
    const delBtn = document.createElement('button');
    delBtn.className = 'btn btn-danger-outline';
    delBtn.textContent = 'Видалити';
    delBtn.onclick = () => {
      app.deleteTeam(t.id);
      renderAll();
      showToast(`Команду "${t.name}" видалено`);
    };
    li.appendChild(delBtn);
    teamsList.appendChild(li);
  }

  const teamOptionsHtml = app.state.teams.map((t) => `<option value="${t.id}">${t.name}</option>`).join('');
  $('importTeamSelect').innerHTML = teamOptionsHtml;
  $('sessionTeamSelect').innerHTML = teamOptionsHtml;
  $('rankingTeamFilter').innerHTML = `<option value="ALL">Усі команди</option>${teamOptionsHtml}`;

  // Sessions list & select
  const sessionsList = $('sessionsList');
  sessionsList.innerHTML = '';
  for (const s of app.state.sessions) {
    const team = app.state.teams.find((t) => t.id === s.teamId);
    const li = document.createElement('li');
    li.innerHTML = `<span><strong>${s.title}</strong> (${team?.name || '—'}) · ${s.date} · <em>${s.status}</em></span>`;
    sessionsList.appendChild(li);
  }
  $('testSessionSelect').innerHTML = app.state.sessions
    .map((s) => `<option value="${s.id}">${s.title} [${s.status}]</option>`)
    .join('');

  $('testPlayerSelect').innerHTML = app.state.players
    .map((p) => `<option value="${p.id}">#${p.number} ${p.fullName}</option>`)
    .join('');

  // Rankings
  const teamFilter = $('rankingTeamFilter').value || 'ALL';
  const rankings = app.getRankings({ teamId: teamFilter });
  $('rankingsBody').innerHTML = rankings.map((r) => `
    <tr>
      <td>${r.rank}</td>
      <td><strong>${r.fullName}</strong> (#${r.number}) ${r.is_best ? '⭐' : ''}</td>
      <td>${r.teamName}</td>
      <td><strong>${r.bestTime.toFixed(2)} с</strong></td>
      <td>${r.gates.map((g) => g.toFixed(2)).join(' → ')}</td>
      <td>${r.attemptsCount}</td>
    </tr>
  `).join('');

  // OTA status
  const ota = app.state.ota;
  $('otaStatus').innerHTML = `
    Версія бандлу: <strong>${ota.currentVersion}</strong> (канал <code>${ota.channel}</code>)<br/>
    Остання перевірка: ${ota.lastCheckedAt}<br/>
    Статус: ${ota.updateAvailable ? `<strong style="color:#6ee7b7">Доступне оновлення ${ota.availableVersion}</strong>` : 'Актуальна версія'}
  `;
  $('applyOtaBtn').classList.toggle('hidden', !ota.updateAvailable);

  // API Log
  $('apiLogList').innerHTML = [...app.sync.apiLog].reverse().map((entry) =>
    `<div>[${entry.status}] <strong>${entry.method}</strong> ${entry.endpoint} — ${entry.note}</div>`
  ).join('') || 'Журнал порожній';
}

$('loginForm').onsubmit = (e) => {
  e.preventDefault();
  try {
    const user = app.loginWithEmail($('loginEmail').value, $('loginRole').value);
    renderAll();
    showToast(`Успішний вхід: ${user.email} (${user.role})`);
  } catch (err) {
    showToast(err.message);
  }
};

$('teamForm').onsubmit = (e) => {
  e.preventDefault();
  try {
    const team = app.createTeam({ name: $('teamName').value, category: $('teamCategory').value });
    $('teamName').value = '';
    $('teamCategory').value = '';
    renderAll();
    showToast(`Створено команду "${team.name}"`);
  } catch (err) {
    showToast(err.message);
  }
};

$('importFileInput').onchange = async (e) => {
  const file = e.target.files?.[0];
  if (!file) return;
  try {
    if (file.name.toLowerCase().endsWith('.xlsx')) {
      const buf = await file.arrayBuffer();
      pendingImport = await app.previewImportXlsx(buf);
    } else {
      const text = await file.text();
      pendingImport = app.previewImportCsv(text);
    }
    showImportPreview(pendingImport);
  } catch (err) {
    showToast(err.message);
  }
};

$('loadSampleCsvBtn').onclick = () => {
  const sample = `fullName;number;position\nІгор Ткаченко;11;Нападник\nБогдан Лисенко;8;Півзахисник\n;99;Помилковий рядок`;
  pendingImport = app.previewImportCsv(sample);
  showImportPreview(pendingImport);
};

function showImportPreview(preview) {
  $('importPreview').classList.remove('hidden');
  $('importSummary').textContent = `Валідних рядків: ${preview.valid.length}, з помилками: ${preview.invalid.length}`;
  $('importErrors').innerHTML = preview.invalid.map((e) => `<li>Рядок ${e.lineNumber}: ${e.reason}</li>`).join('');
}

$('commitImportBtn').onclick = () => {
  if (!pendingImport || pendingImport.valid.length === 0) return;
  const added = app.commitImportedPlayers($('importTeamSelect').value, pendingImport.valid);
  pendingImport = null;
  $('importPreview').classList.add('hidden');
  renderAll();
  showToast(`Імпортовано гравців: ${added.length}`);
};

$('sessionForm').onsubmit = (e) => {
  e.preventDefault();
  try {
    const s = app.createSession({
      teamId: $('sessionTeamSelect').value,
      title: $('sessionTitle').value,
      date: $('sessionDate').value
    });
    $('sessionTitle').value = '';
    renderAll();
    showToast(`Створено сесію "${s.title}"`);
  } catch (err) {
    showToast(err.message);
  }
};

$('bleSimulateBtn').onclick = () => {
  try {
    const m = app.simulateBluetoothMeasurement({
      sessionId: $('testSessionSelect').value,
      playerId: $('testPlayerSelect').value
    });
    const box = $('bleMeasurementBox');
    box.classList.remove('hidden');
    box.innerHTML = `
      <div><strong>BLE-сенсор ${m.sensorId}</strong>: зафіксовано <strong>${m.fullTime.toFixed(2)} с</strong></div>
      <div>Гейти: ${m.gates.map((g, i) => `G${i + 1}: ${g.toFixed(2)}с`).join(' | ')}</div>
      <div class="actions">
        <button id="confirmBleBtn" class="btn btn-primary">Підтвердити результат</button>
        <button id="rejectBleBtn" class="btn btn-danger-outline">Відхилити</button>
      </div>
    `;
    $('confirmBleBtn').onclick = () => {
      const res = app.confirmPendingMeasurement();
      box.classList.add('hidden');
      renderAll();
      showToast(`Результат ${res.fullTime.toFixed(2)} с збережено (${res.synced ? 'синхронізовано' : 'у черзі SyncManager'})`);
    };
    $('rejectBleBtn').onclick = () => {
      app.rejectPendingMeasurement();
      box.classList.add('hidden');
      renderAll();
      showToast('Вимірювання відхилено');
    };
  } catch (err) {
    showToast(err.message);
  }
};

$('rankingTeamFilter').onchange = renderAll;

function downloadFile(filename, mimeType, content) {
  const blob = new Blob([content], { type: mimeType });
  const a = document.createElement('a');
  a.href = URL.createObjectURL(blob);
  a.download = filename;
  a.click();
  URL.revokeObjectURL(a.href);
}

$('exportCsvBtn').onclick = () => {
  try {
    const file = app.exportAnalytics({ teamId: $('rankingTeamFilter').value, format: 'csv' });
    downloadFile(file.filename, file.mimeType, file.content);
    renderAll();
    showToast(`Експортовано ${file.filename}`);
  } catch (err) {
    showToast(err.message);
  }
};

$('exportJsonBtn').onclick = () => {
  try {
    const file = app.exportAnalytics({ teamId: $('rankingTeamFilter').value, format: 'json' });
    downloadFile(file.filename, file.mimeType, file.content);
    renderAll();
    showToast(`Експортовано ${file.filename}`);
  } catch (err) {
    showToast(err.message);
  }
};

$('onlineToggle').onchange = (e) => {
  app.sync.setOnline(e.target.checked);
  renderAll();
  showToast(e.target.checked ? 'Зʼєднання з сервером ЖТДУ відновлено' : 'Увімкнено офлайн-режим (SyncManager)');
};

$('syncNowBtn').onclick = () => {
  const res = app.syncWithServer();
  renderAll();
  showToast(res.error ? res.error : `Синхронізовано елементів: ${res.flushed}`);
};

$('otaCheckBtn').onclick = () => {
  const ota = app.checkOtaUpdates();
  renderAll();
  showToast(`Expo Updates: знайдено OTA-версію ${ota.availableVersion}`);
};

$('applyOtaBtn').onclick = () => {
  const ota = app.applyOtaUpdate();
  renderAll();
  showToast(`Застосовано OTA-версію ${ota.currentVersion}`);
};

$('resetSeedBtn').onclick = () => {
  app.resetSeed();
  renderAll();
  showToast('Відновлено початкові seed-дані');
};

renderAll();
