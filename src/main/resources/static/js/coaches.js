// Coaches Management JavaScript
const API_BASE_URL = '/api/coaches';

let allCoaches = [];

// Load data when page loads
document.addEventListener('DOMContentLoaded', function() {
    loadCoaches();
    setupSearchListener();
    loadStatistics();
});

// Load all coaches
async function loadCoaches() {
    showLoading();
    try {
        const response = await fetch(API_BASE_URL);
        const data = await response.json();
        
        if (data.success) {
            // Load team information for each coach
            const coachesWithTeamInfo = await Promise.all(
                data.data.map(async (coach) => {
                    try {
                        const teamResponse = await fetch(`/api/teams/by-coach/${coach.id}`);
                        const teamData = await teamResponse.json();
                        return {
                            ...coach,
                            team: teamData.success ? teamData.data : null
                        };
                    } catch (error) {
                        console.error(`Error loading team info for coach ${coach.id}:`, error);
                        return {
                            ...coach,
                            team: null
                        };
                    }
                })
            );
            allCoaches = coachesWithTeamInfo;
            displayCoaches(allCoaches);
            updateStatistics(allCoaches);
        } else {
            showError('Không thể tải danh sách HLV');
        }
    } catch (error) {
        console.error('Error loading coaches:', error);
        showError('Lỗi kết nối đến server');
    } finally {
        hideLoading();
    }
}

// Display coaches in grid
function displayCoaches(coaches) {
    const container = document.getElementById('coachesContainer');
    const emptyState = document.getElementById('emptyState');
    
    if (!coaches || coaches.length === 0) {
        container.innerHTML = '';
        emptyState.style.display = 'block';
        return;
    }
    
    emptyState.style.display = 'none';
    
    container.innerHTML = coaches.map(coach => {
        const hasTeam = coach.team && coach.team.name;
        const age = calculateAge(coach.birthDate);
        
        return `
        <div class="col-lg-4 col-md-6">
            <div class="coach-card">
                <div class="coach-card-header">
                    <div class="experience-badge">
                        <i class="bi bi-star-fill me-1"></i>${coach.experience || 0} năm
                    </div>
                    <div class="coach-avatar">
                        <i class="bi bi-person-badge-fill"></i>
                    </div>
                    <h3 class="coach-name">${escapeHtml(coach.name)}</h3>
                    <p class="coach-nationality mb-0">
                        <i class="bi bi-flag-fill"></i>
                        ${escapeHtml(coach.nationality || 'N/A')}
                    </p>
                </div>
                <div class="coach-card-body">
                    ${coach.birthDate ? `
                        <div class="coach-info-item">
                            <i class="bi bi-calendar3 me-2"></i>
                            <div class="flex-grow-1">
                                <div class="coach-info-label">Ngày sinh</div>
                                <div class="coach-info-value">${formatDate(coach.birthDate)} (${age} tuổi)</div>
                            </div>
                        </div>
                    ` : ''}
                    <div class="coach-info-item">
                        <i class="bi bi-trophy-fill me-2"></i>
                        <div class="flex-grow-1">
                            <div class="coach-info-label">Kinh nghiệm</div>
                            <div class="coach-info-value">${coach.experience || 0} năm huấn luyện</div>
                        </div>
                    </div>
                    <div class="coach-info-item">
                        <i class="bi bi-shield-fill-check me-2"></i>
                        <div class="flex-grow-1">
                            <div class="coach-info-label">Trạng thái</div>
                            <div class="coach-info-value">
                                ${hasTeam ? 
                                    `<span class="status-badge with-team"><i class="bi bi-check-circle-fill me-1"></i>Đang dẫn dắt: ${escapeHtml(coach.team.name)}</span>` :
                                    '<span class="status-badge available"><i class="bi bi-clock-history me-1"></i>Chưa có đội</span>'
                                }
                            </div>
                        </div>
                    </div>
                    ${coach.biography ? `
                        <div class="mt-3">
                            <div class="coach-info-label mb-2">Tiểu sử</div>
                            <div class="coach-biography">${escapeHtml(coach.biography)}</div>
                        </div>
                    ` : ''}
                </div>
                <div class="coach-card-footer">
                    <button class="btn btn-info btn-coach-action btn-sm text-white" onclick="viewCoachDetails(${coach.id})">
                        <i class="bi bi-eye me-1"></i>Chi tiết
                    </button>
                    <button class="btn btn-warning btn-coach-action btn-sm" onclick="editCoach(${coach.id})">
                        <i class="bi bi-pencil me-1"></i>Sửa
                    </button>
                    <button class="btn btn-danger btn-coach-action btn-sm" onclick="deleteCoach(${coach.id}, '${escapeHtml(coach.name)}')">
                        <i class="bi bi-trash me-1"></i>Xóa
                    </button>
                </div>
            </div>
        </div>
    `;
    }).join('');
}

// Filter coaches
async function filterCoaches() {
    const status = document.getElementById('filterStatus').value;
    const minExperience = document.getElementById('filterExperience').value;
    
    showLoading();
    
    try {
        let url = API_BASE_URL;
        
        if (status === 'available') {
            url = `${API_BASE_URL}/available`;
        } else if (status === 'with-team') {
            url = `${API_BASE_URL}/with-team`;
        } else if (minExperience) {
            url = `${API_BASE_URL}/by-experience?minExperience=${minExperience}`;
        }
        
        const response = await fetch(url);
        const data = await response.json();
        
        if (data.success) {
            // Load team information for each coach
            const coachesWithTeamInfo = await Promise.all(
                data.data.map(async (coach) => {
                    try {
                        const teamResponse = await fetch(`/api/teams/by-coach/${coach.id}`);
                        const teamData = await teamResponse.json();
                        return {
                            ...coach,
                            team: teamData.success ? teamData.data : null
                        };
                    } catch (error) {
                        console.error(`Error loading team info for coach ${coach.id}:`, error);
                        return {
                            ...coach,
                            team: null
                        };
                    }
                })
            );
            
            allCoaches = coachesWithTeamInfo;
            
            // Apply additional filtering if both filters are selected
            if (minExperience && (status === 'available' || status === 'with-team')) {
                allCoaches = allCoaches.filter(coach => coach.experience >= parseInt(minExperience));
            }
            
            displayCoaches(allCoaches);
            updateStatistics(allCoaches);
        }
    } catch (error) {
        console.error('Error filtering coaches:', error);
        showError('Lỗi khi lọc HLV');
    } finally {
        hideLoading();
    }
}

// Add new coach
async function addCoach() {
    const name = document.getElementById('coachName').value.trim();
    const birthDate = document.getElementById('coachBirthDate').value;
    const nationality = document.getElementById('coachNationality').value.trim();
    const experience = document.getElementById('coachExperience').value;
    const biography = document.getElementById('coachBiography').value.trim();
    
    if (!name || !birthDate || !nationality || !experience) {
        showError('Vui lòng điền đầy đủ thông tin bắt buộc');
        return;
    }
    
    const coachData = {
        name: name,
        birthDate: birthDate,
        nationality: nationality,
        experience: parseInt(experience),
        biography: biography || null
    };
    
    try {
        const response = await fetch(API_BASE_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(coachData)
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Thêm HLV thành công!');
            bootstrap.Modal.getInstance(document.getElementById('addCoachModal')).hide();
            document.getElementById('addCoachForm').reset();
            loadCoaches();
        } else {
            showError(data.message || 'Không thể thêm HLV');
        }
    } catch (error) {
        console.error('Error adding coach:', error);
        showError('Lỗi khi thêm HLV');
    }
}

// Edit coach
async function editCoach(coachId) {
    try {
        const response = await fetch(`${API_BASE_URL}/${coachId}`);
        const data = await response.json();
        
        if (data.success) {
            const coach = data.data;
            document.getElementById('editCoachId').value = coach.id;
            document.getElementById('editCoachName').value = coach.name;
            document.getElementById('editCoachBirthDate').value = coach.birthDate || '';
            document.getElementById('editCoachNationality').value = coach.nationality || '';
            document.getElementById('editCoachExperience').value = coach.experience || 0;
            document.getElementById('editCoachBiography').value = coach.biography || '';
            
            new bootstrap.Modal(document.getElementById('editCoachModal')).show();
        }
    } catch (error) {
        console.error('Error loading coach details:', error);
        showError('Không thể tải thông tin HLV');
    }
}

// Update coach
async function updateCoach() {
    const coachId = document.getElementById('editCoachId').value;
    const name = document.getElementById('editCoachName').value.trim();
    const birthDate = document.getElementById('editCoachBirthDate').value;
    const nationality = document.getElementById('editCoachNationality').value.trim();
    const experience = document.getElementById('editCoachExperience').value;
    const biography = document.getElementById('editCoachBiography').value.trim();
    
    if (!name || !birthDate || !nationality || !experience) {
        showError('Vui lòng điền đầy đủ thông tin bắt buộc');
        return;
    }
    
    const coachData = {
        name: name,
        birthDate: birthDate,
        nationality: nationality,
        experience: parseInt(experience),
        biography: biography || null
    };
    
    try {
        const response = await fetch(`${API_BASE_URL}/${coachId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(coachData)
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Cập nhật HLV thành công!');
            bootstrap.Modal.getInstance(document.getElementById('editCoachModal')).hide();
            loadCoaches();
        } else {
            showError(data.message || 'Không thể cập nhật HLV');
        }
    } catch (error) {
        console.error('Error updating coach:', error);
        showError('Lỗi khi cập nhật HLV');
    }
}

// Delete coach
async function deleteCoach(coachId, coachName) {
    if (!confirm(`Bạn có chắc chắn muốn xóa HLV "${coachName}"?`)) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/${coachId}`, {
            method: 'DELETE'
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Xóa HLV thành công!');
            loadCoaches();
        } else {
            showError(data.message || 'Không thể xóa HLV');
        }
    } catch (error) {
        console.error('Error deleting coach:', error);
        showError('Lỗi khi xóa HLV');
    }
}

// View coach details
async function viewCoachDetails(coachId) {
    try {
        const [coachResponse, teamResponse] = await Promise.all([
            fetch(`${API_BASE_URL}/${coachId}`),
            fetch(`/api/teams/by-coach/${coachId}`)
        ]);
        
        const [coachData, teamData] = await Promise.all([
            coachResponse.json(),
            teamResponse.json()
        ]);
        
        if (coachData.success) {
            const coach = coachData.data;
            const team = teamData.success ? teamData.data : null;
            const hasTeam = team && team.name;
            const age = calculateAge(coach.birthDate);
            
            document.getElementById('coachDetailsContent').innerHTML = `
                <div class="row">
                    <div class="col-md-12 mb-4 text-center">
                        <div class="coach-avatar mx-auto mb-3" style="width: 120px; height: 120px;">
                            <i class="bi bi-person-badge-fill" style="font-size: 4rem;"></i>
                        </div>
                        <h3 class="mb-1">${escapeHtml(coach.name)}</h3>
                        <p class="text-muted mb-3">
                            <i class="bi bi-flag-fill me-1"></i>${escapeHtml(coach.nationality)}
                        </p>
                        <span class="badge bg-primary px-4 py-2">
                            <i class="bi bi-star-fill me-1"></i>${coach.experience} năm kinh nghiệm
                        </span>
                    </div>
                    <div class="col-12">
                        <div class="detail-item">
                            <i class="bi bi-calendar3"></i>
                            <div class="detail-content">
                                <h6>Ngày sinh</h6>
                                <p>${formatDate(coach.birthDate)} (${age} tuổi)</p>
                            </div>
                        </div>
                        <div class="detail-item">
                            <i class="bi bi-shield-fill-check"></i>
                            <div class="detail-content">
                                <h6>Trạng thái</h6>
                                <p>${hasTeam ? 
                                    `Đang dẫn dắt đội <strong>${escapeHtml(team.name)}</strong>` :
                                    'Chưa có đội bóng'
                                }</p>
                            </div>
                        </div>
                        ${coach.biography ? `
                            <div class="detail-item">
                                <i class="bi bi-journal-text"></i>
                                <div class="detail-content">
                                    <h6>Tiểu sử</h6>
                                    <p>${escapeHtml(coach.biography)}</p>
                                </div>
                            </div>
                        ` : ''}
                    </div>
                </div>
            `;
            
            new bootstrap.Modal(document.getElementById('coachDetailsModal')).show();
        }
    } catch (error) {
        console.error('Error loading coach details:', error);
        showError('Không thể tải chi tiết HLV');
    }
}

// Load and update statistics
async function loadStatistics() {
    try {
        const [allResponse, availableResponse, withTeamResponse] = await Promise.all([
            fetch(API_BASE_URL),
            fetch(`${API_BASE_URL}/available`),
            fetch(`${API_BASE_URL}/with-team`)
        ]);
        
        const [allData, availableData, withTeamData] = await Promise.all([
            allResponse.json(),
            availableResponse.json(),
            withTeamResponse.json()
        ]);
        
        if (allData.success) {
            document.getElementById('totalCoaches').textContent = allData.data.length;
            
            // Calculate average experience
            const avgExp = allData.data.reduce((sum, coach) => sum + (coach.experience || 0), 0) / allData.data.length;
            document.getElementById('avgExperience').textContent = Math.round(avgExp) + ' năm';
        }
        
        if (availableData.success) {
            document.getElementById('availableCoaches').textContent = availableData.data.length;
        }
        
        if (withTeamData.success) {
            document.getElementById('coachesWithTeam').textContent = withTeamData.data.length;
        }
    } catch (error) {
        console.error('Error loading statistics:', error);
    }
}

// Update statistics from current data
function updateStatistics(coaches) {
    if (!coaches || coaches.length === 0) {
        document.getElementById('totalCoaches').textContent = '0';
        document.getElementById('avgExperience').textContent = '0 năm';
        return;
    }
    
    document.getElementById('totalCoaches').textContent = coaches.length;
    
    const avgExp = coaches.reduce((sum, coach) => sum + (coach.experience || 0), 0) / coaches.length;
    document.getElementById('avgExperience').textContent = Math.round(avgExp) + ' năm';
    
    const withTeam = coaches.filter(c => c.team && c.team.name).length;
    const available = coaches.length - withTeam;
    
    document.getElementById('coachesWithTeam').textContent = withTeam;
    document.getElementById('availableCoaches').textContent = available;
}

// Search functionality
function setupSearchListener() {
    const searchInput = document.getElementById('searchInput');
    searchInput.addEventListener('input', debounce(async function(e) {
        const searchTerm = e.target.value.trim();
        
        if (searchTerm.length === 0) {
            loadCoaches();
            return;
        }
        
        if (searchTerm.length < 2) {
            return;
        }
        
        try {
            const response = await fetch(`${API_BASE_URL}/search?name=${encodeURIComponent(searchTerm)}`);
            const data = await response.json();
            
            if (data.success) {
                // Load team information for each coach in search results
                const coachesWithTeamInfo = await Promise.all(
                    data.data.map(async (coach) => {
                        try {
                            const teamResponse = await fetch(`/api/teams/by-coach/${coach.id}`);
                            const teamData = await teamResponse.json();
                            return {
                                ...coach,
                                team: teamData.success ? teamData.data : null
                            };
                        } catch (error) {
                            console.error(`Error loading team info for coach ${coach.id}:`, error);
                            return {
                                ...coach,
                                team: null
                            };
                        }
                    })
                );
                allCoaches = coachesWithTeamInfo;
                displayCoaches(allCoaches);
                updateStatistics(allCoaches);
            }
        } catch (error) {
            console.error('Error searching coaches:', error);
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
    document.getElementById('coachesContainer').style.display = 'none';
    document.getElementById('emptyState').style.display = 'none';
}

function hideLoading() {
    document.getElementById('loadingSpinner').style.display = 'none';
    document.getElementById('coachesContainer').style.display = 'flex';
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

