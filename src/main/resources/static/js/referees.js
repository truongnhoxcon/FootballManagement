// Referees Management JavaScript
const API_BASE_URL = '/api/referees';

let allReferees = [];

// License level translations
const licenseNames = {
    'FIFA': 'FIFA',
    'AFC': 'AFC',
    'National': 'Quốc gia',
    'Regional': 'Khu vực'
};

// Load data when page loads
document.addEventListener('DOMContentLoaded', function() {
    loadReferees();
    setupSearchListener();
    loadStatistics();
});

// Load all referees
async function loadReferees() {
    showLoading();
    try {
        const response = await fetch(API_BASE_URL);
        const data = await response.json();
        
        if (data.success) {
            allReferees = data.data;
            displayReferees(allReferees);
            updateStatistics(allReferees);
        } else {
            showError('Không thể tải danh sách trọng tài');
        }
    } catch (error) {
        console.error('Error loading referees:', error);
        showError('Lỗi kết nối đến server');
    } finally {
        hideLoading();
    }
}

// Display referees
function displayReferees(referees) {
    const container = document.getElementById('refereesContainer');
    const emptyState = document.getElementById('emptyState');
    
    if (!referees || referees.length === 0) {
        container.innerHTML = '';
        emptyState.style.display = 'block';
        return;
    }
    
    emptyState.style.display = 'none';
    
    container.innerHTML = referees.map(referee => {
        const age = calculateAge(referee.birthDate);
        
        return `
        <div class="col-lg-4 col-md-6">
            <div class="referee-card">
                <div class="referee-card-header">
                    <div class="experience-badge">
                        <i class="bi bi-star-fill me-1"></i>${referee.experience || 0} năm
                    </div>
                    <div class="referee-avatar">
                        <i class="bi bi-person-badge-fill"></i>
                    </div>
                    <h3 class="referee-name">${escapeHtml(referee.name)}</h3>
                    <p class="referee-nationality mb-0">
                        <i class="bi bi-flag-fill"></i>
                        ${escapeHtml(referee.nationality || 'N/A')}
                    </p>
                    ${referee.licenseLevel ? `
                        <span class="license-badge license-${referee.licenseLevel}">
                            <i class="bi bi-patch-check-fill me-1"></i>${licenseNames[referee.licenseLevel] || referee.licenseLevel}
                        </span>
                    ` : ''}
                </div>
                
                <div class="referee-card-body">
                    ${referee.birthDate ? `
                        <div class="referee-info-item">
                            <i class="bi bi-calendar3 me-2"></i>
                            <div class="flex-grow-1">
                                <div class="referee-info-label">Ngày sinh</div>
                                <div class="referee-info-value">${formatDate(referee.birthDate)} (${age} tuổi)</div>
                            </div>
                        </div>
                    ` : ''}
                    <div class="referee-info-item">
                        <i class="bi bi-trophy-fill me-2"></i>
                        <div class="flex-grow-1">
                            <div class="referee-info-label">Kinh nghiệm</div>
                            <div class="referee-info-value">${referee.experience || 0} năm điều khiển</div>
                        </div>
                    </div>
                    <div class="referee-info-item">
                        <i class="bi bi-calendar-event-fill me-2"></i>
                        <div class="flex-grow-1">
                            <div class="referee-info-label">Số trận điều khiển</div>
                            <div class="referee-info-value">
                                <span class="match-count-badge" id="matchCount${referee.id}">
                                    <i class="bi bi-hourglass-split"></i> Đang tải...
                                </span>
                            </div>
                        </div>
                    </div>
                </div>
                
                <div class="referee-card-footer">
                    <button class="btn btn-warning btn-referee-action btn-sm" onclick="editReferee(${referee.id})">
                        <i class="bi bi-pencil me-1"></i>Sửa
                    </button>
                    <button class="btn btn-danger btn-referee-action btn-sm" onclick="deleteReferee(${referee.id}, '${escapeHtml(referee.name)}')">
                        <i class="bi bi-trash me-1"></i>Xóa
                    </button>
                </div>
            </div>
        </div>
    `;
    }).join('');
    
    // Load match counts for each referee
    referees.forEach(referee => {
        loadMatchCount(referee.id);
    });
}

// Load match count for a referee
async function loadMatchCount(refereeId) {
    try {
        const response = await fetch(`${API_BASE_URL}/${refereeId}/match-count`);
        const data = await response.json();
        
        if (data.success) {
            const element = document.getElementById(`matchCount${refereeId}`);
            if (element) {
                element.innerHTML = `<i class="bi bi-whistle me-1"></i>${data.data} trận`;
            }
        }
    } catch (error) {
        console.error(`Error loading match count for referee ${refereeId}:`, error);
    }
}

// Filter referees
async function filterReferees() {
    const license = document.getElementById('filterLicense').value;
    const minExp = document.getElementById('filterExperience').value;
    
    showLoading();
    
    try {
        let url = API_BASE_URL;
        let referees = allReferees;
        
        if (license && minExp) {
            // Fetch by license first, then filter by experience
            const response = await fetch(`${API_BASE_URL}/by-license/${license}`);
            const data = await response.json();
            if (data.success) {
                referees = data.data.filter(r => r.experience >= parseInt(minExp));
            }
        } else if (license) {
            url = `${API_BASE_URL}/by-license/${license}`;
            const response = await fetch(url);
            const data = await response.json();
            if (data.success) referees = data.data;
        } else if (minExp) {
            url = `${API_BASE_URL}/by-experience?minExperience=${minExp}`;
            const response = await fetch(url);
            const data = await response.json();
            if (data.success) referees = data.data;
        }
        
        displayReferees(referees);
        updateStatistics(referees);
    } catch (error) {
        console.error('Error filtering referees:', error);
        showError('Lỗi khi lọc trọng tài');
    } finally {
        hideLoading();
    }
}

// Add new referee
async function addReferee() {
    const name = document.getElementById('refereeName').value.trim();
    const birthDate = document.getElementById('refereeBirthDate').value;
    const nationality = document.getElementById('refereeNationality').value.trim();
    const experience = document.getElementById('refereeExperience').value;
    const licenseLevel = document.getElementById('refereeLicenseLevel').value;
    
    if (!name || !birthDate || !nationality || !experience || !licenseLevel) {
        showError('Vui lòng điền đầy đủ thông tin bắt buộc');
        return;
    }
    
    const refereeData = {
        name: name,
        birthDate: birthDate,
        nationality: nationality,
        experience: parseInt(experience),
        licenseLevel: licenseLevel
    };
    
    try {
        const response = await fetch(API_BASE_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(refereeData)
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Thêm trọng tài thành công!');
            bootstrap.Modal.getInstance(document.getElementById('addRefereeModal')).hide();
            document.getElementById('addRefereeForm').reset();
            loadReferees();
            loadStatistics();
        } else {
            showError(data.message || 'Không thể thêm trọng tài');
        }
    } catch (error) {
        console.error('Error adding referee:', error);
        showError('Lỗi khi thêm trọng tài');
    }
}

// Edit referee
async function editReferee(refereeId) {
    try {
        const response = await fetch(`${API_BASE_URL}/${refereeId}`);
        const data = await response.json();
        
        if (data.success) {
            const referee = data.data;
            document.getElementById('editRefereeId').value = referee.id;
            document.getElementById('editRefereeName').value = referee.name;
            document.getElementById('editRefereeBirthDate').value = referee.birthDate || '';
            document.getElementById('editRefereeNationality').value = referee.nationality || '';
            document.getElementById('editRefereeExperience').value = referee.experience || 0;
            document.getElementById('editRefereeLicenseLevel').value = referee.licenseLevel || '';
            
            new bootstrap.Modal(document.getElementById('editRefereeModal')).show();
        }
    } catch (error) {
        console.error('Error loading referee details:', error);
        showError('Không thể tải thông tin trọng tài');
    }
}

// Update referee
async function updateReferee() {
    const refereeId = document.getElementById('editRefereeId').value;
    const name = document.getElementById('editRefereeName').value.trim();
    const birthDate = document.getElementById('editRefereeBirthDate').value;
    const nationality = document.getElementById('editRefereeNationality').value.trim();
    const experience = document.getElementById('editRefereeExperience').value;
    const licenseLevel = document.getElementById('editRefereeLicenseLevel').value;
    
    if (!name || !birthDate || !nationality || !experience || !licenseLevel) {
        showError('Vui lòng điền đầy đủ thông tin bắt buộc');
        return;
    }
    
    const refereeData = {
        name: name,
        birthDate: birthDate,
        nationality: nationality,
        experience: parseInt(experience),
        licenseLevel: licenseLevel
    };
    
    try {
        const response = await fetch(`${API_BASE_URL}/${refereeId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(refereeData)
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Cập nhật trọng tài thành công!');
            bootstrap.Modal.getInstance(document.getElementById('editRefereeModal')).hide();
            loadReferees();
        } else {
            showError(data.message || 'Không thể cập nhật trọng tài');
        }
    } catch (error) {
        console.error('Error updating referee:', error);
        showError('Lỗi khi cập nhật trọng tài');
    }
}

// Delete referee
async function deleteReferee(refereeId, refereeName) {
    if (!confirm(`Bạn có chắc chắn muốn xóa trọng tài "${refereeName}"?`)) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/${refereeId}`, {
            method: 'DELETE'
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Xóa trọng tài thành công!');
            loadReferees();
            loadStatistics();
        } else {
            showError(data.message || 'Không thể xóa trọng tài');
        }
    } catch (error) {
        console.error('Error deleting referee:', error);
        showError('Lỗi khi xóa trọng tài');
    }
}

// Load statistics
async function loadStatistics() {
    try {
        const [mostActiveRes, withoutMatchesRes] = await Promise.all([
            fetch(`${API_BASE_URL}/most-matches`),
            fetch(`${API_BASE_URL}/without-matches`)
        ]);
        
        const [mostActiveData, withoutMatchesData] = await Promise.all([
            mostActiveRes.json(),
            withoutMatchesRes.json()
        ]);
        
        if (mostActiveData.success && mostActiveData.data.length > 0) {
            const topReferee = mostActiveData.data[0];
            document.getElementById('mostActiveReferee').textContent = 
                topReferee.name.length > 15 ? topReferee.name.substring(0, 15) + '...' : topReferee.name;
        }
        
        if (withoutMatchesData.success) {
            document.getElementById('refereesWithoutMatches').textContent = withoutMatchesData.data.length;
        }
    } catch (error) {
        console.error('Error loading statistics:', error);
    }
}

// Update statistics from current data
function updateStatistics(referees) {
    if (!referees || referees.length === 0) {
        document.getElementById('totalReferees').textContent = '0';
        document.getElementById('avgExperience').textContent = '0 năm';
        return;
    }
    
    document.getElementById('totalReferees').textContent = referees.length;
    
    const avgExp = referees.reduce((sum, r) => sum + (r.experience || 0), 0) / referees.length;
    document.getElementById('avgExperience').textContent = Math.round(avgExp) + ' năm';
}

// Search functionality
function setupSearchListener() {
    const searchInput = document.getElementById('searchInput');
    searchInput.addEventListener('input', debounce(async function(e) {
        const searchTerm = e.target.value.trim();
        
        if (searchTerm.length === 0) {
            loadReferees();
            return;
        }
        
        if (searchTerm.length < 2) {
            return;
        }
        
        try {
            const response = await fetch(`${API_BASE_URL}/search?name=${encodeURIComponent(searchTerm)}`);
            const data = await response.json();
            
            if (data.success) {
                allReferees = data.data;
                displayReferees(allReferees);
                updateStatistics(allReferees);
            }
        } catch (error) {
            console.error('Error searching referees:', error);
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
    document.getElementById('refereesContainer').style.display = 'none';
    document.getElementById('emptyState').style.display = 'none';
}

function hideLoading() {
    document.getElementById('loadingSpinner').style.display = 'none';
    document.getElementById('refereesContainer').style.display = 'flex';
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

