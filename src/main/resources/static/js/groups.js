// Group Management JS
const GROUP_API = '/api/groups';
const TEAMS_API = '/api/teams';

let state = { groups: [], currentGroupId: null, matches: [], groupTeams: [] };

document.addEventListener('DOMContentLoaded', () => {
  loadGroups();
});

async function loadGroups() {
  const res = await fetch(GROUP_API);
  const data = await res.json();
  if (data.success) {
    state.groups = data.data;
    renderGroupList();
  }
}

function renderGroupList() {
  const el = document.getElementById('groupList');
  const q = (document.getElementById('groupSearch')?.value || '').toLowerCase();
  const groups = !q ? state.groups : state.groups.filter(g => (g.name||'').toLowerCase().includes(q));
  el.innerHTML = groups.map(g => `
    <button class="list-group-item list-group-item-action d-flex justify-content-between align-items-center" onclick="selectGroup(${g.id})">
      <span>${escapeHtml(g.name)}</span>
      <span class="d-flex gap-2">
        <button class="btn btn-sm btn-outline-primary" onclick="event.stopPropagation(); renameGroup(${g.id}, '${escapeHtml(g.name)}')"><i class="bi bi-pencil"></i></button>
        <button class="btn btn-sm btn-outline-danger" onclick="event.stopPropagation(); deleteGroup(${g.id})"><i class="bi bi-trash"></i></button>
      </span>
    </button>
  `).join('');
}

async function createGroup() {
  const name = document.getElementById('groupNameInput').value.trim();
  if (!name) return alert('Vui lòng nhập tên bảng');
  const res = await fetch(GROUP_API, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ name }) });
  const data = await res.json();
  if (data.success) {
    bootstrap.Modal.getInstance(document.getElementById('createGroupModal')).hide();
    document.getElementById('groupNameInput').value = '';
    loadGroups();
  } else alert('Không thể tạo bảng');
}

async function renameGroup(id, currentName) {
  const name = prompt('Nhập tên mới cho bảng', currentName);
  if (!name) return;
  const res = await fetch(`${GROUP_API}/${id}`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ name }) });
  const data = await res.json();
  if (data.success) loadGroups();
}

async function deleteGroup(id) {
  if (!confirm('Xóa bảng này?')) return;
  const res = await fetch(`${GROUP_API}/${id}`, { method: 'DELETE' });
  const data = await res.json();
  if (data.success) {
    if (state.currentGroupId === id) { state.currentGroupId = null; document.getElementById('groupContent').style.display = 'none'; document.getElementById('emptyState').style.display = 'block'; }
    loadGroups();
  }
}

async function selectGroup(id) {
  state.currentGroupId = id;
  document.getElementById('emptyState').style.display = 'none';
  document.getElementById('groupContent').style.display = 'block';
  const g = state.groups.find(x => x.id === id);
  document.getElementById('groupTitle').textContent = g ? g.name : 'Bảng';
  await loadGroupTeams();
  await loadGroupMatches();
}

async function loadGroupTeams() {
  const res = await fetch(`${GROUP_API}/${state.currentGroupId}/teams`);
  const data = await res.json();
  if (data.success) {
    state.groupTeams = data.data;
    await enrichGroupTeamsStats();
    renderGroupTeams();
  }
}

async function enrichGroupTeamsStats() {
  try {
    const res = await fetch('/api/statistics/league-table', { headers: { 'Cache-Control': 'no-cache' } });
    const data = await res.json();
    if (data.success && Array.isArray(data.data)) {
      const byId = new Map(data.data.map(s => [s.teamId, s]));
      state.groupTeams = state.groupTeams.map(gt => ({ ...gt, stats: byId.get(gt.team.id) || {} }));
      return;
    }
  } catch (_) {}
  // Fallback per-team if league-table not available
  const enriched = await Promise.all(
    state.groupTeams.map(async (gt) => {
      try {
        const r = await fetch(`/api/statistics/team/${gt.team.id}`, { headers: { 'Cache-Control': 'no-cache' } });
        const dj = await r.json();
        const standing = (dj && dj.success && dj.data && dj.data.standing) ? dj.data.standing : {};
        return { ...gt, stats: standing };
      } catch (_) { return { ...gt, stats: {} }; }
    })
  );
  state.groupTeams = enriched;
}

function renderGroupTeams() {
  const q = (document.getElementById('teamSearch').value || '').toLowerCase();
  const tbody = document.getElementById('groupTeamsBody');
  const list = state.groupTeams
    .filter(gt => !q || (gt.team && gt.team.name && gt.team.name.toLowerCase().includes(q)))
    .map(gt => {
      const s = gt.stats || {};
      const played = s.matchesPlayed ?? gt.matchesPlayed ?? 0;
      const wins = s.wins ?? 0;
      const draws = s.draws ?? 0;
      const losses = s.losses ?? (played - wins - draws);
      const gf = s.goalsFor ?? gt.goalsFor ?? 0;
      const ga = s.goalsAgainst ?? gt.goalsAgainst ?? 0;
      const gd = (gf || 0) - (ga || 0);
      const points = s.points ?? gt.points ?? (wins*3 + draws);
      const row = `
        <tr>
          <td>${escapeHtml(gt.team.name)}</td>
          <td>${played}</td>
          <td>${wins}</td>
          <td>${losses}</td>
          <td>${gf}</td>
          <td>${ga}</td>
          <td>${gd}</td>
          <td><strong>${points}</strong></td>
          <td class="text-end">
            <button class="btn btn-sm btn-outline-danger" onclick="removeGroupTeam(${gt.id})"><i class="bi bi-trash"></i></button>
          </td>
        </tr>`;
      return { row, points, gd, gf, name: (gt.team && gt.team.name) || '' };
    })
    .sort((a,b) => {
      if (b.points !== a.points) return b.points - a.points;
      if (b.gd !== a.gd) return b.gd - a.gd;
      if (b.gf !== a.gf) return b.gf - a.gf;
      return a.name.localeCompare(b.name);
    });
  tbody.innerHTML = (list.length ? list.map(x => x.row).join('') : '<tr><td colspan="9" class="text-center text-muted">Chưa có đội</td></tr>');
}

function filterTeamsInGroup() { renderGroupTeams(); }

async function openAddTeamModal() {
  const res = await fetch(TEAMS_API);
  const data = await res.json();
  if (data.success) {
    const select = document.getElementById('teamSelect');
    select.innerHTML = data.data.map(t => `<option value="${t.id}">${escapeHtml(t.name)}</option>`).join('');
    new bootstrap.Modal(document.getElementById('addTeamModal')).show();
  }
}

async function addTeamToGroup() {
  const teamId = document.getElementById('teamSelect').value;
  const res = await fetch(`${GROUP_API}/${state.currentGroupId}/teams/${teamId}`, { method: 'POST' });
  const data = await res.json();
  if (data.success) {
    bootstrap.Modal.getInstance(document.getElementById('addTeamModal')).hide();
    loadGroupTeams();
  }
}

async function removeGroupTeam(groupTeamId) {
  if (!confirm('Xóa đội khỏi bảng?')) return;
  const res = await fetch(`${GROUP_API}/teams/${groupTeamId}`, { method: 'DELETE' });
  const data = await res.json();
  if (data.success) loadGroupTeams();
}

async function editGroupTeam(groupTeamId) {
  const gt = state.groupTeams.find(x => x.id === groupTeamId);
  if (!gt) return;
  const points = prompt('Điểm', gt.points);
  const gf = prompt('Bàn thắng (BT)', gt.goalsFor);
  const ga = prompt('Bàn thua (BB)', gt.goalsAgainst);
  const played = prompt('Số trận', gt.matchesPlayed);
  const res = await fetch(`${GROUP_API}/teams/${groupTeamId}`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ points: parseInt(points||0), goalsFor: parseInt(gf||0), goalsAgainst: parseInt(ga||0), matchesPlayed: parseInt(played||0) }) });
  const data = await res.json();
  if (data.success) loadGroupTeams();
}

async function loadGroupMatches() {
  // Pull all matches and filter by teams in current group
  const res = await fetch('/api/matches');
  const data = await res.json();
  if (data.success) {
    const teamIds = new Set(state.groupTeams.map(gt => gt.team.id));
    state.matches = data.data.filter(m => m.homeTeam && m.awayTeam && (teamIds.has(m.homeTeam.id) && teamIds.has(m.awayTeam.id)));
    renderGroupMatches();
  }
}

function renderGroupMatches() {
  const tbody = document.getElementById('groupMatchesBody');
  tbody.innerHTML = state.matches.map(m => `
    <tr>
      <td>${escapeHtml(m.homeTeam.name)} vs ${escapeHtml(m.awayTeam.name)}</td>
      <td>${new Date(m.matchDateTime).toLocaleString('vi-VN')}</td>
      <td>${m.homeTeamScore ?? 0} - ${m.awayTeamScore ?? 0}</td>
      <td>${m.status}</td>
      <td class="text-end"></td>
    </tr>
  `).join('');
}

// No schedule generation here; matches come from MatchController

// Update result controls removed; results are managed in Matches module

function deleteCurrentGroup() {
  if (state.currentGroupId) deleteGroup(state.currentGroupId);
}

function escapeHtml(text) {
  if (!text) return '';
  const div = document.createElement('div');
  div.textContent = text; return div.innerHTML;
}


