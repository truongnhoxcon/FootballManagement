// Teams Management JavaScript
const API_BASE_URL = '/api/teams';

// Load teams when page loads
document.addEventListener('DOMContentLoaded', function() {
    loadTeams();
    loadStadiums();
    loadCoaches();
    setupSearchListener();
    loadStandings();
});

// Load all teams
async function loadTeams() {
    showLoading();
    try {
        const response = await fetch(API_BASE_URL);
        const data = await response.json();
        
        if (data.success) {
            // Load player count for each team
            const teamsWithPlayerCount = await Promise.all(
                data.data.map(async (team) => {
                    try {
                        const playerCountResponse = await fetch(`${API_BASE_URL}/${team.id}/player-count`);
                        const playerCountData = await playerCountResponse.json();
                        return {
                            ...team,
                            playerCount: playerCountData.success ? playerCountData.data : 0
                        };
                    } catch (error) {
                        console.error(`Error loading player count for team ${team.id}:`, error);
                        return {
                            ...team,
                            playerCount: 0
                        };
                    }
                })
            );
            displayTeams(teamsWithPlayerCount);
        } else {
            showError('Không thể tải danh sách đội bóng');
        }
    } catch (error) {
        console.error('Error loading teams:', error);
        showError('Lỗi kết nối đến server');
    } finally {
        hideLoading();
    }
}

// Display teams in grid
function displayTeams(teams) {
    const container = document.getElementById('teamsContainer');
    const emptyState = document.getElementById('emptyState');
    
    if (!teams || teams.length === 0) {
        container.innerHTML = '';
        emptyState.style.display = 'block';
        return;
    }
    
    emptyState.style.display = 'none';
    
    container.innerHTML = teams.map(team => `
        <div class="col-lg-4 col-md-6">
            <div class="team-card">
                <div class="team-card-header">
                    <div class="team-logo">
                        <i class="bi bi-shield-fill-check"></i>
                    </div>
                    <h3 class="team-name">${escapeHtml(team.name)}</h3>
                    ${team.homeStadium ? `<p class="team-city mb-0">
                        <i class="bi bi-geo-alt-fill me-1"></i>${escapeHtml(team.homeStadium.city || 'N/A')}
                    </p>` : ''}
                </div>
                <div class="team-card-body">
                    ${team.foundedDate ? `
                        <div class="team-info-item">
                            <i class="bi bi-calendar3 me-2"></i>
                            <div class="flex-grow-1">
                                <div class="team-info-label">Năm thành lập</div>
                                <div class="team-info-value">${String(team.foundedDate).substring(0,4)}</div>
                            </div>
                        </div>
                    ` : ''}
                    ${team.homeStadium ? `
                        <div class="team-info-item">
                            <i class="bi bi-building me-2"></i>
                            <div class="flex-grow-1">
                                <div class="team-info-label">Sân nhà</div>
                                <div class="team-info-value">${escapeHtml(team.homeStadium.name)}</div>
                            </div>
                        </div>
                    ` : ''}
                    ${team.coach ? `
                        <div class="team-info-item">
                            <i class="bi bi-person-badge me-2"></i>
                            <div class="flex-grow-1">
                                <div class="team-info-label">Huấn luyện viên</div>
                                <div class="team-info-value">${escapeHtml(team.coach.name)}</div>
                            </div>
                        </div>
                    ` : ''}
                    <div class="team-info-item">
                        <i class="bi bi-people me-2"></i>
                        <div class="flex-grow-1">
                            <div class="team-info-label">Số cầu thủ</div>
                            <div class="team-info-value">
                                <span class="badge bg-success">${team.playerCount || 0} cầu thủ</span>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="team-card-footer">
                    <button class="btn btn-primary btn-team-action" onclick="viewTeamDetails(${team.id})">
                        <i class="bi bi-eye me-1"></i>Chi tiết
                    </button>
                    <button class="btn btn-warning btn-team-action" onclick="editTeam(${team.id})">
                        <i class="bi bi-pencil me-1"></i>Sửa
                    </button>
                    <button class="btn btn-danger btn-team-action" onclick="deleteTeam(${team.id}, '${escapeHtml(team.name)}')">
                        <i class="bi bi-trash me-1"></i>Xóa
                    </button>
                </div>
            </div>
        </div>
    `).join('');
}

// Add new team
async function addTeam() {
    const name = document.getElementById('teamName').value.trim();
    const city = document.getElementById('teamCity').value.trim();
    const foundedYear = document.getElementById('teamFoundedYear').value;
    const stadiumId = document.getElementById('teamStadiumId').value;
    const coachId = document.getElementById('teamCoachId').value;
    
    if (!name) {
        showError('Vui lòng nhập tên đội');
        return;
    }
    if (!stadiumId) {
        showError('Vui lòng chọn sân nhà');
        return;
    }
    
    const teamData = {
        name: name,
        foundedDate: foundedYear ? `${parseInt(foundedYear)}-01-01` : null,
        homeStadium: { id: parseInt(stadiumId) },
        coach: coachId ? { id: parseInt(coachId) } : null
    };
    
    try {
        const response = await fetch(API_BASE_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(teamData)
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Thêm đội bóng thành công!');
            bootstrap.Modal.getInstance(document.getElementById('addTeamModal')).hide();
            document.getElementById('addTeamForm').reset();
            loadTeams();
        } else {
            showError(data.message || 'Không thể thêm đội bóng');
        }
    } catch (error) {
        console.error('Error adding team:', error);
        showError('Lỗi khi thêm đội bóng');
    }
}

// Edit team
async function editTeam(teamId) {
    try {
        const response = await fetch(`${API_BASE_URL}/${teamId}`);
        const data = await response.json();
        
        if (data.success) {
            const team = data.data;
            document.getElementById('editTeamId').value = team.id;
            document.getElementById('editTeamName').value = team.name;
            document.getElementById('editTeamCity').value = team.city || '';
            document.getElementById('editTeamFoundedYear').value = team.foundedDate ? String(team.foundedDate).substring(0,4) : '';
            document.getElementById('editTeamStadiumId').value = team.homeStadium ? team.homeStadium.id : '';
            document.getElementById('editTeamCoachId').value = team.coach ? team.coach.id : '';
            
            new bootstrap.Modal(document.getElementById('editTeamModal')).show();
        }
    } catch (error) {
        console.error('Error loading team details:', error);
        showError('Không thể tải thông tin đội bóng');
    }
}

// Update team
async function updateTeam() {
    const teamId = document.getElementById('editTeamId').value;
    const name = document.getElementById('editTeamName').value.trim();
    const city = document.getElementById('editTeamCity').value.trim();
    const foundedYear = document.getElementById('editTeamFoundedYear').value;
    const stadiumId = document.getElementById('editTeamStadiumId').value;
    const coachId = document.getElementById('editTeamCoachId').value;
    
    if (!name) {
        showError('Vui lòng nhập tên đội');
        return;
    }
    if (!stadiumId) {
        showError('Vui lòng chọn sân nhà');
        return;
    }
    
    const teamData = {
        name: name,
        foundedDate: foundedYear ? `${parseInt(foundedYear)}-01-01` : null,
        homeStadium: { id: parseInt(stadiumId) },
        coach: coachId ? { id: parseInt(coachId) } : null
    };
    
    try {
        const response = await fetch(`${API_BASE_URL}/${teamId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(teamData)
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Cập nhật đội bóng thành công!');
            bootstrap.Modal.getInstance(document.getElementById('editTeamModal')).hide();
            loadTeams();
        } else {
            showError(data.message || 'Không thể cập nhật đội bóng');
        }
    } catch (error) {
        console.error('Error updating team:', error);
        showError('Lỗi khi cập nhật đội bóng');
    }
}

// Delete team
async function deleteTeam(teamId, teamName) {
    if (!confirm(`Bạn có chắc chắn muốn xóa đội bóng "${teamName}"?`)) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/${teamId}`, {
            method: 'DELETE'
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Xóa đội bóng thành công!');
            loadTeams();
        } else {
            showError(data.message || 'Không thể xóa đội bóng');
        }
    } catch (error) {
        console.error('Error deleting team:', error);
        showError('Lỗi khi xóa đội bóng');
    }
}

// View team details
function viewTeamDetails(teamId) {
    window.location.href = `/team-details.html?id=${teamId}`;
}

// View standings
function viewStandings() {
    window.location.href = `/standings.html`;
}

// Open standings modal and load data from StatisticsController
async function showStandings() {
    const body = document.getElementById('standingsBody');
    if (body) {
        body.innerHTML = '<tr><td colspan="10" class="text-center text-muted">Đang tải...</td></tr>';
    }
    try {
        const res = await fetch('/api/statistics/league-table', { headers: { 'Cache-Control': 'no-cache' } });
        const data = await res.json();
        if (data.success && Array.isArray(data.data) && body) {
            if (data.data.length === 0) {
                body.innerHTML = '<tr><td colspan="10" class="text-center text-muted">Chưa có dữ liệu</td></tr>';
            } else {
                const sorted = data.data
                    .map(r => ({
                        ...r,
                        points: (r.points != null) ? r.points : ((r.wins||0)*3 + (r.draws||0)),
                        gd: (r.goalDifference != null) ? r.goalDifference : ((r.goalsFor||0) - (r.goalsAgainst||0))
                    }))
                    .sort((a,b) => {
                        if (b.points !== a.points) return b.points - a.points;
                        if ((b.gd||0) !== (a.gd||0)) return (b.gd||0) - (a.gd||0);
                        if ((b.goalsFor||0) !== (a.goalsFor||0)) return (b.goalsFor||0) - (a.goalsFor||0);
                        // final tie-breaker: teamName asc to keep deterministic order
                        return (a.teamName||'').localeCompare(b.teamName||'');
                    })
                const rows = sorted
                    .map((r, idx) => `
                        <tr>
                            <td>${idx+1}</td>
                            <td>${escapeHtml(r.teamName || '')}</td>
                            <td>${r.matchesPlayed ?? 0}</td>
                            <td>${r.wins ?? 0}</td>
                            <td>${r.draws ?? 0}</td>
                            <td>${r.losses ?? 0}</td>
                            <td>${r.goalsFor ?? 0}</td>
                            <td>${r.goalsAgainst ?? 0}</td>
                            <td>${r.gd}</td>
                            <td><strong>${r.points}</strong></td>
                        </tr>
                    `).join('');
                body.innerHTML = rows;
            }
        } else if (body) {
            body.innerHTML = '<tr><td colspan="10" class="text-center text-danger">Không tải được BXH</td></tr>';
        }
    } catch (e) {
        if (body) body.innerHTML = '<tr><td colspan="10" class="text-center text-danger">Lỗi tải BXH</td></tr>';
    }

    const modalEl = document.getElementById('standingsModal');
    if (modalEl) new bootstrap.Modal(modalEl).show();
}
// Load standings from StatisticsController
async function loadStandings() {
    const body = document.getElementById('standingsBody');
    if (!body) return;
    body.innerHTML = '<tr><td colspan="10" class="text-center text-muted">Đang tải...</td></tr>';
    try {
        const res = await fetch('/api/statistics/league-table', { headers: { 'Cache-Control': 'no-cache' } });
        const data = await res.json();
        if (data.success && Array.isArray(data.data)) {
            if (data.data.length === 0) {
                body.innerHTML = '<tr><td colspan="10" class="text-center text-muted">Chưa có dữ liệu</td></tr>';
                return;
            }
            const rows = data.data.map(r => {
                const points = (r.points != null) ? r.points : ((r.wins||0)*3 + (r.draws||0));
                const gd = (r.goalDifference != null) ? r.goalDifference : ((r.goalsFor||0) - (r.goalsAgainst||0));
                return { ...r, points, gd };
            })
            .sort((a,b) => {
                if (b.points !== a.points) return b.points - a.points;
                if ((b.gd||0) !== (a.gd||0)) return (b.gd||0) - (a.gd||0);
                if ((b.goalsFor||0) !== (a.goalsFor||0)) return (b.goalsFor||0) - (a.goalsFor||0);
                return (a.position||999) - (b.position||999);
            })
            .map((r, idx) => `
                <tr>
                    <td>${r.position ?? (idx+1)}</td>
                    <td>${escapeHtml(r.teamName || '')}</td>
                    <td>${r.matchesPlayed ?? 0}</td>
                    <td>${r.wins ?? 0}</td>
                    <td>${r.draws ?? 0}</td>
                    <td>${r.losses ?? 0}</td>
                    <td>${r.goalsFor ?? 0}</td>
                    <td>${r.goalsAgainst ?? 0}</td>
                    <td>${r.gd}</td>
                    <td><strong>${r.points}</strong></td>
                </tr>
            `).join('');
            body.innerHTML = rows;
        } else {
            body.innerHTML = '<tr><td colspan="10" class="text-center text-danger">Không tải được BXH</td></tr>';
        }
    } catch (e) {
        console.error('Error loading standings:', e);
        body.innerHTML = '<tr><td colspan="10" class="text-center text-danger">Lỗi tải BXH</td></tr>';
    }
}

// Load stadiums for select dropdown
async function loadStadiums() {
    try {
        const response = await fetch('/api/stadiums');
        const data = await response.json();
        
        if (data.success && data.data) {
            const stadiumSelects = ['teamStadiumId', 'editTeamStadiumId'];
            stadiumSelects.forEach(selectId => {
                const select = document.getElementById(selectId);
                select.innerHTML = '<option value="">-- Chọn sân vận động --</option>' +
                    data.data.map(stadium => 
                        `<option value="${stadium.id}">${stadium.name} (${stadium.city})</option>`
                    ).join('');
            });
        }
    } catch (error) {
        console.error('Error loading stadiums:', error);
    }
}

// Load coaches for select dropdown
async function loadCoaches() {
    try {
        const response = await fetch('/api/coaches');
        const data = await response.json();
        
        if (data.success && data.data) {
            const coachSelects = ['teamCoachId', 'editTeamCoachId'];
            coachSelects.forEach(selectId => {
                const select = document.getElementById(selectId);
                select.innerHTML = '<option value="">-- Chọn HLV --</option>' +
                    data.data.map(coach => 
                        `<option value="${coach.id}">${coach.name}</option>`
                    ).join('');
            });
        }
    } catch (error) {
        console.error('Error loading coaches:', error);
    }
}

// Search functionality
function setupSearchListener() {
    const searchInput = document.getElementById('searchInput');
    searchInput.addEventListener('input', debounce(async function(e) {
        const searchTerm = e.target.value.trim();
        
        if (searchTerm.length === 0) {
            loadTeams();
            return;
        }
        
        if (searchTerm.length < 2) {
            return;
        }
        
        try {
            const response = await fetch(`${API_BASE_URL}/search?name=${encodeURIComponent(searchTerm)}`);
            const data = await response.json();
            
            if (data.success) {
                // Load player count for each team in search results
                const teamsWithPlayerCount = await Promise.all(
                    data.data.map(async (team) => {
                        try {
                            const playerCountResponse = await fetch(`${API_BASE_URL}/${team.id}/player-count`);
                            const playerCountData = await playerCountResponse.json();
                            return {
                                ...team,
                                playerCount: playerCountData.success ? playerCountData.data : 0
                            };
                        } catch (error) {
                            console.error(`Error loading player count for team ${team.id}:`, error);
                            return {
                                ...team,
                                playerCount: 0
                            };
                        }
                    })
                );
                displayTeams(teamsWithPlayerCount);
            }
        } catch (error) {
            console.error('Error searching teams:', error);
        }
    }, 300));
}

// Utility functions
function showLoading() {
    document.getElementById('loadingSpinner').style.display = 'block';
    document.getElementById('teamsContainer').style.display = 'none';
    document.getElementById('emptyState').style.display = 'none';
}

function hideLoading() {
    document.getElementById('loadingSpinner').style.display = 'none';
    document.getElementById('teamsContainer').style.display = 'flex';
}

function showSuccess(message) {
    alert(message); // You can replace this with a toast notification
}

function showError(message) {
    alert('Lỗi: ' + message); // You can replace this with a toast notification
}

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

