// Players Management JavaScript
const API_BASE_URL = '/api/players';
const TEAMS_API = '/api/teams';

let allPlayers = [];

// Position translations
const positionNames = {
    'GOALKEEPER': 'Thủ Môn',
    'DEFENDER': 'Hậu Vệ',
    'MIDFIELDER': 'Tiền Vệ',
    'FORWARD': 'Tiền Đạo'
};

// Load data when page loads
document.addEventListener('DOMContentLoaded', function() {
    loadPlayers();
    loadTeams();
    setupSearchListener();
    loadStatistics();
});

// Load all players
async function loadPlayers() {
    showLoading();
    try {
        const response = await fetch(API_BASE_URL);
        const data = await response.json();
        
        if (data.success) {
            allPlayers = data.data;
            displayPlayers(allPlayers);
            updateTotalCount(allPlayers.length);
        } else {
            showError('Không thể tải danh sách cầu thủ');
        }
    } catch (error) {
        console.error('Error loading players:', error);
        showError('Lỗi kết nối đến server');
    } finally {
        hideLoading();
    }
}

// Display players in grid
function displayPlayers(players) {
    const container = document.getElementById('playersContainer');
    const emptyState = document.getElementById('emptyState');
    
    if (!players || players.length === 0) {
        container.innerHTML = '';
        emptyState.style.display = 'block';
        return;
    }
    
    emptyState.style.display = 'none';
    
    container.innerHTML = players.map(player => `
        <div class="col-lg-4 col-md-6">
            <div class="player-card">
                <div class="player-card-header">
                    <div class="player-avatar">
                        <i class="bi bi-person-fill"></i>
                        <div class="jersey-number">${player.jerseyNumber || '?'}</div>
                    </div>
                    <h3 class="player-name">${escapeHtml(player.name)}</h3>
                    <span class="position-badge ${player.position}">${positionNames[player.position] || player.position}</span>
                </div>
                <div class="player-card-body">
                    ${player.team ? `
                        <div class="player-info-item">
                            <i class="bi bi-shield-fill-check me-2"></i>
                            <div class="flex-grow-1">
                                <div class="player-info-label">Đội bóng</div>
                                <div class="player-info-value">${escapeHtml(player.team.name)}</div>
                            </div>
                        </div>
                    ` : ''}
                    ${player.nationality ? `
                        <div class="player-info-item">
                            <i class="bi bi-flag me-2"></i>
                            <div class="flex-grow-1">
                                <div class="player-info-label">Quốc tịch</div>
                                <div class="player-info-value">${escapeHtml(player.nationality)}</div>
                            </div>
                        </div>
                    ` : ''}
                    ${player.birthDate ? `
                        <div class="player-info-item">
                            <i class="bi bi-calendar3 me-2"></i>
                            <div class="flex-grow-1">
                                <div class="player-info-label">Ngày sinh</div>
                                <div class="player-info-value">${formatDate(player.birthDate)} (${calculateAge(player.birthDate)} tuổi)</div>
                            </div>
                        </div>
                    ` : ''}
                    ${(player.height || player.weight) ? `
                        <div class="player-info-item">
                            <i class="bi bi-person-bounding-box me-2"></i>
                            <div class="flex-grow-1">
                                <div class="player-info-label">Thể hình</div>
                                <div class="player-info-value">
                                    ${player.height ? player.height + ' cm' : ''} 
                                    ${player.height && player.weight ? ' / ' : ''}
                                    ${player.weight ? player.weight + ' kg' : ''}
                                </div>
                            </div>
                        </div>
                    ` : ''}
                </div>
                <div class="player-card-footer">
                    <button class="btn btn-primary btn-player-action btn-sm" onclick="viewPlayerStats(${player.id})">
                        <i class="bi bi-bar-chart me-1"></i>Thống kê
                    </button>
                    <button class="btn btn-warning btn-player-action btn-sm" onclick="editPlayer(${player.id})">
                        <i class="bi bi-pencil me-1"></i>Sửa
                    </button>
                    <button class="btn btn-danger btn-player-action btn-sm" onclick="deletePlayer(${player.id}, '${escapeHtml(player.name)}')">
                        <i class="bi bi-trash me-1"></i>Xóa
                    </button>
                </div>
            </div>
        </div>
    `).join('');
}

// Filter players
async function filterPlayers() {
    const teamId = document.getElementById('filterTeam').value;
    const position = document.getElementById('filterPosition').value;
    
    showLoading();
    
    try {
        let url = API_BASE_URL;
        
        if (teamId && position) {
            url = `${API_BASE_URL}/by-team-and-position?teamId=${teamId}&position=${position}`;
        } else if (teamId) {
            url = `${API_BASE_URL}/by-team/${teamId}`;
        } else if (position) {
            url = `${API_BASE_URL}/by-position/${position}`;
        }
        
        const response = await fetch(url);
        const data = await response.json();
        
        if (data.success) {
            allPlayers = data.data;
            displayPlayers(allPlayers);
        }
    } catch (error) {
        console.error('Error filtering players:', error);
        showError('Lỗi khi lọc cầu thủ');
    } finally {
        hideLoading();
    }
}

// Add new player
async function addPlayer() {
    const name = document.getElementById('playerName').value.trim();
    const dateOfBirth = document.getElementById('playerDateOfBirth').value;
    const nationality = document.getElementById('playerNationality').value.trim();
    const height = document.getElementById('playerHeight').value;
    const weight = document.getElementById('playerWeight').value;
    const position = document.getElementById('playerPosition').value;
    const jerseyNumber = document.getElementById('playerJerseyNumber').value;
    const teamId = document.getElementById('playerTeamId').value;
    
    if (!name || !dateOfBirth || !position || !jerseyNumber || !teamId) {
        showError('Vui lòng điền đầy đủ thông tin bắt buộc');
        return;
    }
    
    const playerData = {
        name: name,
        birthDate: dateOfBirth,
        nationality: nationality || null,
        height: height ? parseFloat(height) : null,
        weight: weight ? parseFloat(weight) : null,
        position: position,
        jerseyNumber: parseInt(jerseyNumber),
        team: { id: parseInt(teamId) }
    };
    
    try {
        const response = await fetch(API_BASE_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(playerData)
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Thêm cầu thủ thành công!');
            bootstrap.Modal.getInstance(document.getElementById('addPlayerModal')).hide();
            document.getElementById('addPlayerForm').reset();
            loadPlayers();
            loadStatistics();
        } else {
            showError(data.message || 'Không thể thêm cầu thủ');
        }
    } catch (error) {
        console.error('Error adding player:', error);
        showError('Lỗi khi thêm cầu thủ');
    }
}

// Edit player
async function editPlayer(playerId) {
    try {
        const response = await fetch(`${API_BASE_URL}/${playerId}`);
        const data = await response.json();
        
        if (data.success) {
            const player = data.data;
            document.getElementById('editPlayerId').value = player.id;
            document.getElementById('editPlayerName').value = player.name;
            document.getElementById('editPlayerDateOfBirth').value = player.birthDate || '';
            document.getElementById('editPlayerNationality').value = player.nationality || '';
            document.getElementById('editPlayerHeight').value = player.height || '';
            document.getElementById('editPlayerWeight').value = player.weight || '';
            document.getElementById('editPlayerPosition').value = player.position || '';
            document.getElementById('editPlayerJerseyNumber').value = player.jerseyNumber || '';
            document.getElementById('editPlayerTeamId').value = player.team ? player.team.id : '';
            
            new bootstrap.Modal(document.getElementById('editPlayerModal')).show();
        }
    } catch (error) {
        console.error('Error loading player details:', error);
        showError('Không thể tải thông tin cầu thủ');
    }
}

// Update player
async function updatePlayer() {
    const playerId = document.getElementById('editPlayerId').value;
    const name = document.getElementById('editPlayerName').value.trim();
    const dateOfBirth = document.getElementById('editPlayerDateOfBirth').value;
    const nationality = document.getElementById('editPlayerNationality').value.trim();
    const height = document.getElementById('editPlayerHeight').value;
    const weight = document.getElementById('editPlayerWeight').value;
    const position = document.getElementById('editPlayerPosition').value;
    const jerseyNumber = document.getElementById('editPlayerJerseyNumber').value;
    const teamId = document.getElementById('editPlayerTeamId').value;
    
    if (!name || !dateOfBirth || !position || !jerseyNumber || !teamId) {
        showError('Vui lòng điền đầy đủ thông tin bắt buộc');
        return;
    }
    
    const playerData = {
        name: name,
        birthDate: dateOfBirth,
        nationality: nationality || null,
        height: height ? parseFloat(height) : null,
        weight: weight ? parseFloat(weight) : null,
        position: position,
        jerseyNumber: parseInt(jerseyNumber),
        team: { id: parseInt(teamId) }
    };
    
    try {
        const response = await fetch(`${API_BASE_URL}/${playerId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(playerData)
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Cập nhật cầu thủ thành công!');
            bootstrap.Modal.getInstance(document.getElementById('editPlayerModal')).hide();
            loadPlayers();
        } else {
            showError(data.message || 'Không thể cập nhật cầu thủ');
        }
    } catch (error) {
        console.error('Error updating player:', error);
        showError('Lỗi khi cập nhật cầu thủ');
    }
}

// Delete player
async function deletePlayer(playerId, playerName) {
    if (!confirm(`Bạn có chắc chắn muốn xóa cầu thủ "${playerName}"?`)) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/${playerId}`, {
            method: 'DELETE'
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Xóa cầu thủ thành công!');
            loadPlayers();
            loadStatistics();
        } else {
            showError(data.message || 'Không thể xóa cầu thủ');
        }
    } catch (error) {
        console.error('Error deleting player:', error);
        showError('Lỗi khi xóa cầu thủ');
    }
}

// View player statistics
function viewPlayerStats(playerId) {
    window.location.href = `/player-stats.html?id=${playerId}`;
}

// Load teams for dropdown
async function loadTeams() {
    try {
        const response = await fetch(TEAMS_API);
        const data = await response.json();
        
        if (data.success && data.data) {
            const teamSelects = ['playerTeamId', 'editPlayerTeamId', 'filterTeam'];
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

// Load statistics
async function loadStatistics() {
    try {
        // Load top scorer
        const scorersResponse = await fetch(`${API_BASE_URL}/top-scorers?limit=1`);
        const scorersData = await scorersResponse.json();
        
        if (scorersData.success && scorersData.data.length > 0) {
            const topScorer = scorersData.data[0];
            document.getElementById('topScorer').textContent = 
                `${topScorer.playerName} (${topScorer.goals} bàn)`;
        }
        
        // Load most cards
        const cardsResponse = await fetch(`${API_BASE_URL}/most-cards?limit=1`);
        const cardsData = await cardsResponse.json();
        
        if (cardsData.success && cardsData.data.length > 0) {
            const mostCards = cardsData.data[0];
            const totalCards = (mostCards.yellowCards || 0) + (mostCards.redCards || 0);
            document.getElementById('mostCards').textContent = 
                `${mostCards.playerName} (${totalCards} thẻ)`;
        }
    } catch (error) {
        console.error('Error loading statistics:', error);
    }
}

// Update total count
function updateTotalCount(count) {
    document.getElementById('totalPlayers').textContent = count;
}

// Search functionality
function setupSearchListener() {
    const searchInput = document.getElementById('searchInput');
    searchInput.addEventListener('input', debounce(async function(e) {
        const searchTerm = e.target.value.trim();
        
        if (searchTerm.length === 0) {
            loadPlayers();
            return;
        }
        
        if (searchTerm.length < 2) {
            return;
        }
        
        try {
            const response = await fetch(`${API_BASE_URL}/search?name=${encodeURIComponent(searchTerm)}`);
            const data = await response.json();
            
            if (data.success) {
                allPlayers = data.data;
                displayPlayers(allPlayers);
            }
        } catch (error) {
            console.error('Error searching players:', error);
        }
    }, 300));
}

// Utility functions
function formatDate(dateString) {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('vi-VN');
}

function calculateAge(dateOfBirth) {
    if (!dateOfBirth) return '';
    const today = new Date();
    const birthDate = new Date(dateOfBirth);
    let age = today.getFullYear() - birthDate.getFullYear();
    const monthDiff = today.getMonth() - birthDate.getMonth();
    
    if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
        age--;
    }
    
    return age;
}

function showLoading() {
    document.getElementById('loadingSpinner').style.display = 'block';
    document.getElementById('playersContainer').style.display = 'none';
    document.getElementById('emptyState').style.display = 'none';
}

function hideLoading() {
    document.getElementById('loadingSpinner').style.display = 'none';
    document.getElementById('playersContainer').style.display = 'flex';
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

