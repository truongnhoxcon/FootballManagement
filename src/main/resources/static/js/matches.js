// Matches Management JavaScript
const API_BASE_URL = '/api/matches';
const TEAMS_API = '/api/teams';
const STADIUMS_API = '/api/stadiums';
const REFEREES_API = '/api/referees';

let allMatches = [];
let currentFilter = 'all';

// Match status translations
const statusNames = {
    'SCHEDULED': 'Đã Lên Lịch',
    'LIVE': 'Đang Diễn Ra',
    'FINISHED': 'Đã Kết Thúc',
    'POSTPONED': 'Hoãn',
    'CANCELLED': 'Hủy'
};

// Load data when page loads
document.addEventListener('DOMContentLoaded', function() {
    loadMatches();
    loadTeams();
    loadStadiums();
    loadReferees();
    loadStatistics();
});

// Load all matches
async function loadMatches() {
    showLoading();
    try {
        const response = await fetch(API_BASE_URL);
        const data = await response.json();
        
        if (data.success) {
            allMatches = data.data;
            displayMatches(allMatches);
            updateStatistics();
        } else {
            showError('Không thể tải danh sách trận đấu');
        }
    } catch (error) {
        console.error('Error loading matches:', error);
        showError('Lỗi kết nối đến server');
    } finally {
        hideLoading();
    }
}

// Display matches
function displayMatches(matches) {
    const container = document.getElementById('matchesContainer');
    const emptyState = document.getElementById('emptyState');
    
    if (!matches || matches.length === 0) {
        container.innerHTML = '';
        emptyState.style.display = 'block';
        return;
    }
    
    emptyState.style.display = 'none';
    
    // Sort by date
    matches.sort((a, b) => new Date(b.matchDate) - new Date(a.matchDate));
    
    container.innerHTML = matches.map(match => {
        const homeScore = match.homeScore !== null ? match.homeScore : '-';
        const awayScore = match.awayScore !== null ? match.awayScore : '-';
        const isLive = match.status === 'LIVE';
        const isFinished = match.status === 'FINISHED';
        
        return `
        <div class="col-lg-6">
            <div class="match-card">
                <div class="match-header">
                    <div class="d-flex justify-content-between align-items-center">
                        <span class="match-round">
                            <i class="bi bi-flag-fill me-1"></i>Vòng ${match.round}
                        </span>
                        <span class="match-status status-${match.status}">
                            ${isLive ? '<i class="bi bi-broadcast me-1"></i>' : ''}${statusNames[match.status] || match.status}
                        </span>
                    </div>
                    <div class="match-datetime">
                        <i class="bi bi-calendar3 me-1"></i>${formatDateTime(match.matchDate)}
                    </div>
                </div>
                
                <div class="match-body">
                    <div class="match-teams">
                        <div class="team-info">
                            <div class="team-logo">
                                <i class="bi bi-shield-fill"></i>
                            </div>
                            <div class="team-name">${escapeHtml(match.homeTeam.name)}</div>
                        </div>
                        
                        <div class="match-score">
                            <div class="score-display">
                                ${homeScore}<span class="score-separator">:</span>${awayScore}
                            </div>
                        </div>
                        
                        <div class="team-info">
                            <div class="team-logo">
                                <i class="bi bi-shield-fill"></i>
                            </div>
                            <div class="team-name">${escapeHtml(match.awayTeam.name)}</div>
                        </div>
                    </div>
                    
                    <div class="match-info">
                        ${match.stadium ? `
                            <div class="info-item">
                                <i class="bi bi-geo-alt-fill"></i>
                                <span>${escapeHtml(match.stadium.name)}</span>
                            </div>
                        ` : ''}
                        ${match.referee ? `
                            <div class="info-item">
                                <i class="bi bi-flag-fill"></i>
                                <span>Trọng tài: ${escapeHtml(match.referee.name)}</span>
                            </div>
                        ` : ''}
                    </div>
                </div>
                
                <div class="match-footer">
                    ${match.status === 'SCHEDULED' ? `
                        <button class="btn btn-success btn-match-action btn-sm" onclick="startMatch(${match.id})">
                            <i class="bi bi-play-fill me-1"></i>Bắt đầu
                        </button>
                    ` : ''}
                    ${isLive ? `
                        <button class="btn btn-primary btn-match-action btn-sm" onclick="openScoreModal(${match.id}, '${escapeHtml(match.homeTeam.name)}', '${escapeHtml(match.awayTeam.name)}', ${homeScore === '-' ? 0 : homeScore}, ${awayScore === '-' ? 0 : awayScore})">
                            <i class="bi bi-pencil me-1"></i>Cập nhật tỷ số
                        </button>
                        <button class="btn btn-danger btn-match-action btn-sm" onclick="finishMatch(${match.id})">
                            <i class="bi bi-stop-fill me-1"></i>Kết thúc
                        </button>
                    ` : ''}
                    ${isFinished ? `
                        <button class="btn btn-info btn-match-action btn-sm text-white" onclick="viewMatchResult(${match.id})">
                            <i class="bi bi-eye me-1"></i>Xem kết quả
                        </button>
                    ` : ''}
                    <button class="btn btn-danger btn-match-action btn-sm" onclick="deleteMatch(${match.id})">
                        <i class="bi bi-trash me-1"></i>Xóa
                    </button>
                </div>
            </div>
        </div>
    `;
    }).join('');
}

// Filter by status
async function filterByStatus(status) {
    currentFilter = status;
    
    // Update active tab
    document.querySelectorAll('#matchTabs .nav-link').forEach(btn => btn.classList.remove('active'));
    event.target.classList.add('active');
    
    showLoading();
    
    try {
        let url = API_BASE_URL;
        
        if (status === 'upcoming') {
            url = `${API_BASE_URL}/upcoming`;
        } else if (status === 'LIVE' || status === 'FINISHED') {
            url = `${API_BASE_URL}/by-status/${status}`;
        }
        
        const response = await fetch(url);
        const data = await response.json();
        
        if (data.success) {
            allMatches = data.data;
            displayMatches(allMatches);
        }
    } catch (error) {
        console.error('Error filtering matches:', error);
        showError('Lỗi khi lọc trận đấu');
    } finally {
        hideLoading();
    }
}

// Apply additional filters
async function applyFilters() {
    const teamId = document.getElementById('filterTeam').value;
    const round = document.getElementById('filterRound').value;
    const stadiumId = document.getElementById('filterStadium').value;
    
    if (!teamId && !round && !stadiumId) {
        filterByStatus(currentFilter);
        return;
    }
    
    showLoading();
    
    try {
        let matches = [...allMatches];
        
        if (teamId) {
            matches = matches.filter(m => 
                m.homeTeam.id == teamId || m.awayTeam.id == teamId
            );
        }
        
        if (round) {
            matches = matches.filter(m => m.round == round);
        }
        
        if (stadiumId) {
            matches = matches.filter(m => m.stadium && m.stadium.id == stadiumId);
        }
        
        displayMatches(matches);
    } catch (error) {
        console.error('Error applying filters:', error);
    } finally {
        hideLoading();
    }
}

// Add new match
async function addMatch() {
    const homeTeamId = document.getElementById('matchHomeTeamId').value;
    const awayTeamId = document.getElementById('matchAwayTeamId').value;
    const matchDate = document.getElementById('matchDateTime').value;
    const round = document.getElementById('matchRound').value;
    const stadiumId = document.getElementById('matchStadiumId').value;
    const refereeId = document.getElementById('matchRefereeId').value;
    
    if (!homeTeamId || !awayTeamId || !matchDate || !round || !stadiumId) {
        showError('Vui lòng điền đầy đủ thông tin bắt buộc');
        return;
    }
    
    if (homeTeamId === awayTeamId) {
        showError('Đội nhà và đội khách không thể giống nhau');
        return;
    }
    
    const matchData = {
        homeTeam: { id: parseInt(homeTeamId) },
        awayTeam: { id: parseInt(awayTeamId) },
        matchDate: matchDate,
        round: parseInt(round),
        stadium: { id: parseInt(stadiumId) },
        referee: refereeId ? { id: parseInt(refereeId) } : null,
        status: 'SCHEDULED'
    };
    
    try {
        const response = await fetch(API_BASE_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(matchData)
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Tạo trận đấu thành công!');
            bootstrap.Modal.getInstance(document.getElementById('addMatchModal')).hide();
            document.getElementById('addMatchForm').reset();
            loadMatches();
            loadStatistics();
        } else {
            showError(data.message || 'Không thể tạo trận đấu');
        }
    } catch (error) {
        console.error('Error adding match:', error);
        showError('Lỗi khi tạo trận đấu');
    }
}

// Start match
async function startMatch(matchId) {
    if (!confirm('Bắt đầu trận đấu này?')) return;
    
    try {
        const response = await fetch(`${API_BASE_URL}/${matchId}/start`, {
            method: 'POST'
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Đã bắt đầu trận đấu!');
            loadMatches();
            loadStatistics();
        } else {
            showError(data.message || 'Không thể bắt đầu trận đấu');
        }
    } catch (error) {
        console.error('Error starting match:', error);
        showError('Lỗi khi bắt đầu trận đấu');
    }
}

// Finish match
async function finishMatch(matchId) {
    if (!confirm('Kết thúc trận đấu này?')) return;
    
    try {
        const response = await fetch(`${API_BASE_URL}/${matchId}/finish`, {
            method: 'POST'
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Đã kết thúc trận đấu!');
            loadMatches();
            loadStatistics();
        } else {
            showError(data.message || 'Không thể kết thúc trận đấu');
        }
    } catch (error) {
        console.error('Error finishing match:', error);
        showError('Lỗi khi kết thúc trận đấu');
    }
}

// Open score update modal
function openScoreModal(matchId, homeTeam, awayTeam, homeScore, awayScore) {
    document.getElementById('scoreMatchId').value = matchId;
    document.getElementById('scoreHomeTeamLabel').textContent = homeTeam;
    document.getElementById('scoreAwayTeamLabel').textContent = awayTeam;
    document.getElementById('scoreHomeScore').value = homeScore;
    document.getElementById('scoreAwayScore').value = awayScore;
    
    new bootstrap.Modal(document.getElementById('updateScoreModal')).show();
}

// Update score
async function updateScore() {
    const matchId = document.getElementById('scoreMatchId').value;
    const homeScore = document.getElementById('scoreHomeScore').value;
    const awayScore = document.getElementById('scoreAwayScore').value;
    
    try {
        const response = await fetch(`${API_BASE_URL}/${matchId}/score?homeScore=${homeScore}&awayScore=${awayScore}`, {
            method: 'PUT'
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Cập nhật tỷ số thành công!');
            bootstrap.Modal.getInstance(document.getElementById('updateScoreModal')).hide();
            loadMatches();
        } else {
            showError(data.message || 'Không thể cập nhật tỷ số');
        }
    } catch (error) {
        console.error('Error updating score:', error);
        showError('Lỗi khi cập nhật tỷ số');
    }
}

// Delete match
async function deleteMatch(matchId) {
    if (!confirm('Bạn có chắc chắn muốn xóa trận đấu này?')) return;
    
    try {
        const response = await fetch(`${API_BASE_URL}/${matchId}`, {
            method: 'DELETE'
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Xóa trận đấu thành công!');
            loadMatches();
            loadStatistics();
        } else {
            showError(data.message || 'Không thể xóa trận đấu');
        }
    } catch (error) {
        console.error('Error deleting match:', error);
        showError('Lỗi khi xóa trận đấu');
    }
}

// View match result
function viewMatchResult(matchId) {
    window.location.href = `/match-result.html?id=${matchId}`;
}

// Load teams
async function loadTeams() {
    try {
        const response = await fetch(TEAMS_API);
        const data = await response.json();
        
        if (data.success && data.data) {
            const teamSelects = ['matchHomeTeamId', 'matchAwayTeamId', 'filterTeam'];
            teamSelects.forEach(selectId => {
                const select = document.getElementById(selectId);
                const defaultOption = selectId === 'filterTeam' ? 
                    '<option value="">Tất cả đội</option>' : 
                    '<option value="">-- Chọn đội --</option>';
                
                select.innerHTML = defaultOption +
                    data.data.map(team => 
                        `<option value="${team.id}">${team.name}</option>`
                    ).join('');
            });
        }
    } catch (error) {
        console.error('Error loading teams:', error);
    }
}

// Load stadiums
async function loadStadiums() {
    try {
        const response = await fetch(STADIUMS_API);
        const data = await response.json();
        
        if (data.success && data.data) {
            const selects = ['matchStadiumId', 'filterStadium'];
            selects.forEach(selectId => {
                const select = document.getElementById(selectId);
                const defaultOption = selectId === 'filterStadium' ? 
                    '<option value="">Tất cả sân</option>' : 
                    '<option value="">-- Chọn sân --</option>';
                
                select.innerHTML = defaultOption +
                    data.data.map(stadium => 
                        `<option value="${stadium.id}">${stadium.name}</option>`
                    ).join('');
            });
        }
    } catch (error) {
        console.error('Error loading stadiums:', error);
    }
}

// Load referees
async function loadReferees() {
    try {
        const response = await fetch(REFEREES_API);
        const data = await response.json();
        
        if (data.success && data.data) {
            document.getElementById('matchRefereeId').innerHTML = 
                '<option value="">-- Chọn trọng tài --</option>' +
                data.data.map(referee => 
                    `<option value="${referee.id}">${referee.name}</option>`
                ).join('');
        }
    } catch (error) {
        console.error('Error loading referees:', error);
    }
    
    // Load rounds (1-38 for example)
    const roundSelect = document.getElementById('filterRound');
    roundSelect.innerHTML = '<option value="">Tất cả vòng đấu</option>';
    for (let i = 1; i <= 38; i++) {
        roundSelect.innerHTML += `<option value="${i}">Vòng ${i}</option>`;
    }
}

// Load statistics
async function loadStatistics() {
    try {
        const [allRes, upcomingRes, finishedRes] = await Promise.all([
            fetch(API_BASE_URL),
            fetch(`${API_BASE_URL}/upcoming`),
            fetch(`${API_BASE_URL}/finished`)
        ]);
        
        const [allData, upcomingData, finishedData] = await Promise.all([
            allRes.json(),
            upcomingRes.json(),
            finishedRes.json()
        ]);
        
        if (allData.success) {
            const total = allData.data.length;
            const live = allData.data.filter(m => m.status === 'LIVE').length;
            
            document.getElementById('totalMatches').textContent = total;
            document.getElementById('liveMatches').textContent = live;
        }
        
        if (upcomingData.success) {
            document.getElementById('upcomingMatches').textContent = upcomingData.data.length;
        }
        
        if (finishedData.success) {
            document.getElementById('finishedMatches').textContent = finishedData.data.length;
        }
    } catch (error) {
        console.error('Error loading statistics:', error);
    }
}

// Update statistics from current data
function updateStatistics() {
    if (!allMatches) return;
    
    document.getElementById('totalMatches').textContent = allMatches.length;
    document.getElementById('liveMatches').textContent = allMatches.filter(m => m.status === 'LIVE').length;
}

// Utility functions
function formatDateTime(dateTimeString) {
    if (!dateTimeString) return '';
    const date = new Date(dateTimeString);
    return date.toLocaleString('vi-VN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function showLoading() {
    document.getElementById('loadingSpinner').style.display = 'block';
    document.getElementById('matchesContainer').style.display = 'none';
    document.getElementById('emptyState').style.display = 'none';
}

function hideLoading() {
    document.getElementById('loadingSpinner').style.display = 'none';
    document.getElementById('matchesContainer').style.display = 'flex';
}

function showSuccess(message) {
    alert(message);
}

function showError(message) {
    alert('Lỗi: ' + message);
}

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

