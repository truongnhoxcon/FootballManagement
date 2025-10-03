// Teams Management JavaScript
const API_BASE_URL = '/api/teams';

// Load teams when page loads
document.addEventListener('DOMContentLoaded', function() {
    loadTeams();
    loadStadiums();
    loadCoaches();
    setupSearchListener();
});

// Load all teams
async function loadTeams() {
    showLoading();
    try {
        const response = await fetch(API_BASE_URL);
        const data = await response.json();
        
        if (data.success) {
            displayTeams(data.data);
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
                    <p class="team-city mb-0">
                        <i class="bi bi-geo-alt-fill me-1"></i>${escapeHtml(team.city || 'N/A')}
                    </p>
                </div>
                <div class="team-card-body">
                    ${team.foundedYear ? `
                        <div class="team-info-item">
                            <i class="bi bi-calendar3 me-2"></i>
                            <div class="flex-grow-1">
                                <div class="team-info-label">Năm thành lập</div>
                                <div class="team-info-value">${team.foundedYear}</div>
                            </div>
                        </div>
                    ` : ''}
                    ${team.stadium ? `
                        <div class="team-info-item">
                            <i class="bi bi-building me-2"></i>
                            <div class="flex-grow-1">
                                <div class="team-info-label">Sân nhà</div>
                                <div class="team-info-value">${escapeHtml(team.stadium.name)}</div>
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
                                <span class="badge bg-success">${team.players ? team.players.length : 0} cầu thủ</span>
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
    
    if (!name || !city) {
        showError('Vui lòng điền đầy đủ thông tin bắt buộc');
        return;
    }
    
    const teamData = {
        name: name,
        city: city,
        foundedYear: foundedYear ? parseInt(foundedYear) : null,
        stadium: stadiumId ? { id: parseInt(stadiumId) } : null,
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
            document.getElementById('editTeamFoundedYear').value = team.foundedYear || '';
            document.getElementById('editTeamStadiumId').value = team.stadium ? team.stadium.id : '';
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
    
    if (!name || !city) {
        showError('Vui lòng điền đầy đủ thông tin bắt buộc');
        return;
    }
    
    const teamData = {
        name: name,
        city: city,
        foundedYear: foundedYear ? parseInt(foundedYear) : null,
        stadium: stadiumId ? { id: parseInt(stadiumId) } : null,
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
                displayTeams(data.data);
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

