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
    'IN_PROGRESS': 'Đang Diễn Ra',
    'FINISHED': 'Đã Kết Thúc',
    'CANCELLED': 'Hủy'
};

// Load data when page loads
document.addEventListener('DOMContentLoaded', function() {
    const savedFilter = localStorage.getItem('matches_filter') || 'all';
    currentFilter = savedFilter;
    filterByStatus(savedFilter);
    loadTeams();
    loadStadiums();
    loadReferees();
    loadStatistics();

    // Auto-select stadium based on selected home team when creating a match
    const homeTeamSelect = document.getElementById('matchHomeTeamId');
    if (homeTeamSelect) {
        homeTeamSelect.addEventListener('change', autoSelectStadiumForHomeTeam);
    }
});

// Safe JSON parsing helper
async function parseJsonResponse(response) {
    const contentType = response.headers.get('content-type') || '';
    if (contentType.includes('application/json')) {
        return await response.json();
    }
    const text = await response.text();
    throw new Error(text || `HTTP ${response.status}`);
}

// Load all matches
async function loadMatches() {
    showLoading();
    try {
        const response = await fetch(API_BASE_URL);
        const data = await parseJsonResponse(response);
        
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
    matches.sort((a, b) => new Date(b.matchDateTime) - new Date(a.matchDateTime));
    
    container.innerHTML = matches.map(match => {
        const homeScore = match.homeTeamScore !== null && match.homeTeamScore !== undefined ? match.homeTeamScore : '-';
        const awayScore = match.awayTeamScore !== null && match.awayTeamScore !== undefined ? match.awayTeamScore : '-';
        const isLive = match.status === 'IN_PROGRESS';
        const isFinished = match.status === 'FINISHED';
        
        return `
        <div class="col-lg-6" id="matchCard-${match.id}" data-home-id="${match.homeTeam.id}" data-away-id="${match.awayTeam.id}">
            <div class="match-card">
                <div class="match-header">
                    <div class="d-flex justify-content-between align-items-center">
                        <span class="match-round">
                            <i class="bi bi-flag-fill me-1"></i>Vòng ${match.round}
                        </span>
                        <span class="match-status status-${match.status}" id="matchStatus-${match.id}">
                            ${isLive ? '<i class="bi bi-broadcast me-1"></i>' : ''}${statusNames[match.status] || match.status}
                        </span>
                    </div>
                    <div class="match-datetime">
                        <i class="bi bi-calendar3 me-1"></i>${formatDateTime(match.matchDateTime)}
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
                                <span id="matchHomeScore-${match.id}">${homeScore}</span><span class="score-separator">:</span><span id="matchAwayScore-${match.id}">${awayScore}</span>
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

                    <div class="match-events mt-2">
                        <div class="row">
                            <div class="col-6">
                                <div class="events-side" id="matchEvents-home-${match.id}">
                                    <div class="text-muted small">Đang tải sự kiện...</div>
                                </div>
                            </div>
                            <div class="col-6">
                                <div class="events-side text-end" id="matchEvents-away-${match.id}">
                                    <div class="text-muted small">Đang tải sự kiện...</div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                
                <div class="match-footer" id="matchFooter-${match.id}">
                    ${match.status === 'SCHEDULED' ? `
                        <button class="btn btn-success btn-match-action btn-sm" onclick="startMatch(${match.id})">
                            <i class="bi bi-play-fill me-1"></i>Bắt đầu
                        </button>
                    ` : ''}
                    ${isLive ? `
                        <button class="btn btn-success btn-match-action btn-sm" onclick="openAddGoalModal(${match.id}, ${match.homeTeam.id}, ${match.awayTeam.id})">
                            <i class="bi bi-plus-circle me-1"></i>Ghi bàn
                        </button>
                        <button class="btn btn-warning btn-match-action btn-sm" onclick="openAddCardModal(${match.id}, ${match.homeTeam.id}, ${match.awayTeam.id})">
                            <i class="bi bi-exclamation-octagon me-1"></i>Thẻ phạt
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

    // After rendering, load events for each match with team info
    matches.forEach(m => loadMatchEvents(m.id, m.homeTeam?.id, m.awayTeam?.id));
}

// Filter by status
async function filterByStatus(status) {
    currentFilter = status;
    
    // Update active tab safely (don't rely on implicit global event)
    document.querySelectorAll('#matchTabs .nav-link').forEach(btn => btn.classList.remove('active'));
    const liveBtn = Array.from(document.querySelectorAll('#matchTabs .nav-link')).find(b => b.textContent.includes('Đang Diễn Ra'));
    const finishedBtn = Array.from(document.querySelectorAll('#matchTabs .nav-link')).find(b => b.textContent.includes('Đã Kết Thúc'));
    const upcomingBtn = Array.from(document.querySelectorAll('#matchTabs .nav-link')).find(b => b.textContent.includes('Sắp Diễn Ra'));
    const allBtn = Array.from(document.querySelectorAll('#matchTabs .nav-link')).find(b => b.textContent.includes('Tất Cả'));
    const map = { 'IN_PROGRESS': liveBtn, 'FINISHED': finishedBtn, 'upcoming': upcomingBtn, 'all': allBtn };
    (map[status] || allBtn)?.classList?.add('active');
    try { localStorage.setItem('matches_filter', status); } catch (e) {}
    
    showLoading();
    
    try {
        let url;
        if (status === 'all') {
            url = API_BASE_URL;
        } else if (status === 'upcoming') {
            url = `${API_BASE_URL}/upcoming`;
        } else if (status === 'IN_PROGRESS' || status === 'FINISHED') {
            url = `${API_BASE_URL}/by-status/${status}`;
        } else {
            url = API_BASE_URL;
        }
        
        const response = await fetch(url);
        const data = await parseJsonResponse(response);
        
        if (data.success) {
            const list = data.data || [];
            // Defensive client-side filter to ensure correctness even if backend returns mixed statuses
            let filtered = list;
            if (status === 'IN_PROGRESS' || status === 'FINISHED') {
                filtered = list.filter(m => m.status === status);
            } else if (status === 'upcoming') {
                filtered = list.filter(m => m.status === 'SCHEDULED');
            }
            allMatches = filtered;
            displayMatches(filtered);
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
    
    if (!homeTeamId || !awayTeamId || !matchDate || !round || !stadiumId || !refereeId) {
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
        matchDateTime: matchDate,
        round: parseInt(round),
        stadium: { id: parseInt(stadiumId) },
        referee: { id: parseInt(refereeId) },
        status: 'SCHEDULED',
        homeTeamScore: 0,
        awayTeamScore: 0
    };
    
    try {
        const response = await fetch(API_BASE_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(matchData)
        });
        
        const data = await parseJsonResponse(response);
        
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
        
        const data = await parseJsonResponse(response);
        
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
        
        const data = await parseJsonResponse(response);
        
        if (data.success) {
            showSuccess('Đã kết thúc trận đấu!');
            // Update status text and footer buttons inline
            const statusEl = document.getElementById(`matchStatus-${matchId}`);
            if (statusEl) {
                statusEl.className = `match-status status-FINISHED`;
                statusEl.innerHTML = `${'<i class="bi bi-check-circle me-1"></i>'}Đã Kết Thúc`;
            }
            const footer = document.getElementById(`matchFooter-${matchId}`);
            if (footer) {
                footer.innerHTML = `
                    <button class="btn btn-info btn-match-action btn-sm text-white" onclick="viewMatchResult(${matchId})">
                        <i class="bi bi-eye me-1"></i>Xem kết quả
                    </button>
                    <button class="btn btn-danger btn-match-action btn-sm" onclick="deleteMatch(${matchId})">
                        <i class="bi bi-trash me-1"></i>Xóa
                    </button>
                `;
            }
        } else {
            showError(data.message || 'Không thể kết thúc trận đấu');
        }
    } catch (error) {
        console.error('Error finishing match:', error);
        showError('Lỗi khi kết thúc trận đấu');
    }
}

// Score update UI removed; scores are adjusted automatically after goals

// Open Add Goal modal
async function openAddGoalModal(matchId, homeTeamId, awayTeamId) {
    try {
        await loadPlayersForMatch(homeTeamId, awayTeamId);
        document.getElementById('goalMatchId').value = matchId;
        new bootstrap.Modal(document.getElementById('addGoalModal')).show();
    } catch (e) {
        showError('Không thể tải danh sách cầu thủ cho trận đấu');
    }
}

// Open Add Card modal
async function openAddCardModal(matchId, homeTeamId, awayTeamId) {
    try {
        await loadPlayersForMatch(homeTeamId, awayTeamId);
        document.getElementById('cardMatchId').value = matchId;
        new bootstrap.Modal(document.getElementById('addCardModal')).show();
    } catch (e) {
        showError('Không thể tải danh sách cầu thủ cho trận đấu');
    }
}

// Load players for both teams into selects
async function loadPlayersForMatch(homeTeamId, awayTeamId) {
    const [homeRes, awayRes] = await Promise.all([
        fetch(`/api/players/by-team/${homeTeamId}`),
        fetch(`/api/players/by-team/${awayTeamId}`)
    ]);
    const [homeData, awayData] = await Promise.all([
        parseJsonResponse(homeRes),
        parseJsonResponse(awayRes)
    ]);
    const homePlayers = homeData.success ? homeData.data : [];
    const awayPlayers = awayData.success ? awayData.data : [];

    const goalPlayer = document.getElementById('goalPlayerId');
    const goalAssist = document.getElementById('goalAssistPlayerId');
    const cardPlayer = document.getElementById('cardPlayerId');

    const optionsFor = (players, labelPrefix) => [
        `<optgroup label="${labelPrefix}">`,
        ...players.map(p => `<option value="${p.id}">${escapeHtml(p.name)} (#${p.jerseyNumber || ''})</option>`),
        '</optgroup>'
    ].join('');

    const combined = optionsFor(homePlayers, 'Đội nhà') + optionsFor(awayPlayers, 'Đội khách');
    goalPlayer.innerHTML = `<option value="">-- Chọn cầu thủ ghi bàn --</option>` + combined;
    goalAssist.innerHTML = `<option value="">-- Chọn cầu thủ kiến tạo (tuỳ chọn) --</option>` + combined;
    cardPlayer.innerHTML = `<option value="">-- Chọn cầu thủ nhận thẻ --</option>` + combined;
}

// Submit add goal
async function addGoal() {
    const matchId = document.getElementById('goalMatchId').value;
    const playerId = document.getElementById('goalPlayerId').value;
    const assistId = document.getElementById('goalAssistPlayerId').value;
    const minute = document.getElementById('goalMinute').value;
    const extra = document.getElementById('goalExtraTime').value;
    const isOwn = document.getElementById('goalIsOwn').checked;
    const isPen = document.getElementById('goalIsPenalty').checked;
    const desc = document.getElementById('goalDescription').value.trim();

    if (!matchId || !playerId || !minute) {
        showError('Vui lòng chọn cầu thủ và phút ghi bàn');
        return;
    }

    const payload = {
        minute: parseInt(minute),
        extraTime: extra ? parseInt(extra) : null,
        isOwnGoal: !!isOwn,
        isPenalty: !!isPen,
        description: desc || null,
        player: { id: parseInt(playerId) },
        match: { id: parseInt(matchId) },
        assistPlayer: assistId ? { id: parseInt(assistId) } : null
    };

    try {
        const res = await fetch('/api/goals', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await parseJsonResponse(res);
        if (data.success) {
            // Auto-increment score for the scoring team
            try {
                const matchRes = await fetch(`${API_BASE_URL}/${matchId}`);
                const matchData = await parseJsonResponse(matchRes);
                if (matchData.success) {
                    const match = matchData.data;
                    if (match.homeTeam && match.awayTeam) {
                        // Determine if player belongs to home or away team
                        let isHome = false;
                        try {
                            const playerRes = await fetch(`/api/players/${parseInt(playerId)}`);
                            const playerData = await parseJsonResponse(playerRes);
                            if (playerData.success && playerData.data && playerData.data.team) {
                                isHome = playerData.data.team.id === match.homeTeam.id;
                            }
                        } catch (e) { /* ignore, fallback below */ }

                        // Own goal counts for the opponent side
                        const scoringHome = isOwn ? !isHome : isHome;
                        const newHome = (match.homeTeamScore || 0) + (scoringHome ? 1 : 0);
                        const newAway = (match.awayTeamScore || 0) + (scoringHome ? 0 : 1);
                        await fetch(`${API_BASE_URL}/${matchId}/score?homeScore=${newHome}&awayScore=${newAway}`, { method: 'PUT' });
                        // Update UI score in place
                        const homeEl = document.getElementById(`matchHomeScore-${matchId}`);
                        const awayEl = document.getElementById(`matchAwayScore-${matchId}`);
                        if (homeEl) homeEl.textContent = newHome;
                        if (awayEl) awayEl.textContent = newAway;
                    }
                }
            } catch (e) {
                console.warn('Không thể tự cập nhật tỷ số sau khi ghi bàn:', e);
            }

            showSuccess('Đã ghi nhận bàn thắng!');
            bootstrap.Modal.getInstance(document.getElementById('addGoalModal')).hide();
            document.getElementById('addGoalForm').reset();
            // Refresh only events list for this match
            const card = document.getElementById(`matchCard-${matchId}`);
            if (card) {
                const homeId = parseInt(card.getAttribute('data-home-id'));
                const awayId = parseInt(card.getAttribute('data-away-id'));
                loadMatchEvents(parseInt(matchId), homeId, awayId);
            }
        } else {
            showError(data.message || 'Không thể ghi nhận bàn thắng');
        }
    } catch (e) {
        console.error('Error adding goal:', e);
        showError('Lỗi khi ghi nhận bàn thắng');
    }
}

// Submit add card
async function addCard() {
    const matchId = document.getElementById('cardMatchId').value;
    const playerId = document.getElementById('cardPlayerId').value;
    const minute = document.getElementById('cardMinute').value;
    const extra = document.getElementById('cardExtraTime').value;
    const cardType = document.getElementById('cardType').value;
    const reason = document.getElementById('cardReason').value.trim();

    if (!matchId || !playerId || !minute || !cardType) {
        showError('Vui lòng chọn cầu thủ, phút và loại thẻ');
        return;
    }

    const payload = {
        minute: parseInt(minute),
        extraTime: extra ? parseInt(extra) : null,
        reason: reason || null,
        cardType: cardType,
        player: { id: parseInt(playerId) },
        match: { id: parseInt(matchId) }
    };

    try {
        const res = await fetch('/api/cards', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await parseJsonResponse(res);
        if (data.success) {
            showSuccess('Đã ghi nhận thẻ phạt!');
            bootstrap.Modal.getInstance(document.getElementById('addCardModal')).hide();
            document.getElementById('addCardForm').reset();
            // Refresh only events list for this match
            const cardEl = document.getElementById(`matchCard-${matchId}`);
            if (cardEl) {
                const homeId = parseInt(cardEl.getAttribute('data-home-id'));
                const awayId = parseInt(cardEl.getAttribute('data-away-id'));
                loadMatchEvents(parseInt(matchId), homeId, awayId);
            }
        } else {
            showError(data.message || 'Không thể ghi nhận thẻ phạt');
        }
    } catch (e) {
        console.error('Error adding card:', e);
        showError('Lỗi khi ghi nhận thẻ phạt');
    }
}

// Delete match
async function deleteMatch(matchId) {
    if (!confirm('Bạn có chắc chắn muốn xóa trận đấu này?')) return;
    
    try {
        const response = await fetch(`${API_BASE_URL}/${matchId}`, {
            method: 'DELETE'
        });
        
        const data = await parseJsonResponse(response);
        
        if (data.success) {
            showSuccess('Xóa trận đấu thành công!');
            const card = document.getElementById(`matchCard-${matchId}`);
            if (card && card.parentElement) {
                card.parentElement.removeChild(card);
            }
            // Update quick stats without full reload
            try { loadStatistics(); } catch (e) {}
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
        const data = await parseJsonResponse(response);
        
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

            // After teams are loaded, try to auto-select stadium if a home team is already chosen
            autoSelectStadiumForHomeTeam();
        }
    } catch (error) {
        console.error('Error loading teams:', error);
    }
}

// Load stadiums
async function loadStadiums() {
    try {
        const response = await fetch(STADIUMS_API);
        const data = await parseJsonResponse(response);
        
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

            // After stadiums are loaded, try to auto-select by current home team
            autoSelectStadiumForHomeTeam();
        }
    } catch (error) {
        console.error('Error loading stadiums:', error);
    }
}

// Load referees
async function loadReferees() {
    try {
        const response = await fetch(REFEREES_API);
        const data = await parseJsonResponse(response);
        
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
        const [allRes, upcomingRes, finishedRes, liveRes] = await Promise.all([
            fetch(API_BASE_URL),
            fetch(`${API_BASE_URL}/upcoming`),
            fetch(`${API_BASE_URL}/finished`),
            fetch(`${API_BASE_URL}/by-status/IN_PROGRESS`)
        ]);
        
        const [allData, upcomingData, finishedData, liveData] = await Promise.all([
            parseJsonResponse(allRes),
            parseJsonResponse(upcomingRes),
            parseJsonResponse(finishedRes),
            parseJsonResponse(liveRes)
        ]);
        
        if (allData.success) {
            document.getElementById('totalMatches').textContent = allData.data.length;
        }
        if (liveData.success) {
            document.getElementById('liveMatches').textContent = liveData.data.length;
        }
        
        if (upcomingData.success) {
            const upcomingOnly = (upcomingData.data || []).filter(m => m.status === 'SCHEDULED');
            document.getElementById('upcomingMatches').textContent = upcomingOnly.length;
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
    document.getElementById('liveMatches').textContent = allMatches.filter(m => m.status === 'IN_PROGRESS').length;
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

// Auto-select stadium based on selected home team (uses team.homeStadium.id)
function autoSelectStadiumForHomeTeam() {
    const homeTeamId = document.getElementById('matchHomeTeamId')?.value;
    const stadiumSelect = document.getElementById('matchStadiumId');
    if (!homeTeamId || !stadiumSelect) return;

    // Fetch team detail to get its homeStadium
    fetch(`${TEAMS_API}/${homeTeamId}`)
        .then(parseJsonResponse)
        .then(data => {
            if (data.success && data.data && data.data.homeStadium) {
                const stadiumId = data.data.homeStadium.id;
                if (stadiumId) {
                    stadiumSelect.value = String(stadiumId);
                }
            }
        })
        .catch(() => {});
}

// Load and render match events (goals and cards)
async function loadMatchEvents(matchId, homeTeamId, awayTeamId) {
    const homeContainer = document.getElementById(`matchEvents-home-${matchId}`);
    const awayContainer = document.getElementById(`matchEvents-away-${matchId}`);
    if (!homeContainer || !awayContainer) return;
    try {
        const [goalsRes, cardsRes] = await Promise.all([
            fetch(`/api/goals/by-match/${matchId}`),
            fetch(`/api/cards/by-match/${matchId}`)
        ]);
        const [goalsData, cardsData] = await Promise.all([
            parseJsonResponse(goalsRes),
            parseJsonResponse(cardsRes)
        ]);

        const goals = goalsData.success ? goalsData.data : [];
        const cards = cardsData.success ? cardsData.data : [];

        const goalRows = goals
            .sort((a, b) => (a.minute + (a.extraTime || 0) / 100) - (b.minute + (b.extraTime || 0) / 100))
            .map(g => ({
                html: `
                    <div class="event-row">
                        <span class="event-time">${g.minute}${g.extraTime ? "+" + g.extraTime : ''}'</span>
                        <span class="event-icon text-success"><i class="bi bi-soccer"></i></span>
                        <span class="event-text">${escapeHtml(g.player?.name || 'Cầu thủ')}</span>
                        ${g.isPenalty ? '<span class="badge bg-secondary ms-2">PEN</span>' : ''}
                        ${g.isOwnGoal ? '<span class="badge bg-danger ms-2">OG</span>' : ''}
                    </div>
                `,
                teamId: g.player?.team?.id
            }));

        const cardRows = cards
            .sort((a, b) => (a.minute + (a.extraTime || 0) / 100) - (b.minute + (b.extraTime || 0) / 100))
            .map(c => ({
                html: `
                    <div class="event-row">
                        <span class="event-time">${c.minute}${c.extraTime ? "+" + c.extraTime : ''}'</span>
                        <span class="event-icon">${c.cardType === 'RED' ? '<i class="bi bi-square-fill text-danger"></i>' : '<i class="bi bi-square-fill text-warning"></i>'}</span>
                        <span class="event-text">${escapeHtml(c.player?.name || 'Cầu thủ')}</span>
                    </div>
                `,
                teamId: c.player?.team?.id
            }));

        const renderSide = (items, teamId, container) => {
            const sideHtml = items
                .filter(it => it.teamId && (it.teamId === teamId))
                .map(it => it.html)
                .join('');
            container.innerHTML = sideHtml || '<div class="text-muted small">Chưa có sự kiện</div>';
        };

        renderSide([...goalRows, ...cardRows], homeTeamId, homeContainer);
        renderSide([...goalRows, ...cardRows], awayTeamId, awayContainer);
    } catch (e) {
        if (homeContainer) homeContainer.innerHTML = '<div class="text-muted small">Không tải được sự kiện</div>';
        if (awayContainer) awayContainer.innerHTML = '';
    }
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

