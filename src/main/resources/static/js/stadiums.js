// Stadiums Management JavaScript
const API_BASE_URL = '/api/stadiums';

let allStadiums = [];

// Load data when page loads
document.addEventListener('DOMContentLoaded', function() {
    loadStadiums();
    setupSearchListener();
});

// Load all stadiums
async function loadStadiums() {
    showLoading();
    try {
        const response = await fetch(API_BASE_URL);
        const data = await response.json();
        
        if (data.success) {
            allStadiums = data.data;
            displayStadiums(allStadiums);
            updateStatistics(allStadiums);
        } else {
            showError('Không thể tải danh sách sân vận động');
        }
    } catch (error) {
        console.error('Error loading stadiums:', error);
        showError('Lỗi kết nối đến server');
    } finally {
        hideLoading();
    }
}

// Display stadiums
function displayStadiums(stadiums) {
    const container = document.getElementById('stadiumsContainer');
    const emptyState = document.getElementById('emptyState');
    
    if (!stadiums || stadiums.length === 0) {
        container.innerHTML = '';
        emptyState.style.display = 'block';
        return;
    }
    
    emptyState.style.display = 'none';
    
    container.innerHTML = stadiums.map(stadium => `
        <div class="col-lg-4 col-md-6">
            <div class="stadium-card">
                <div class="stadium-card-header">
                    <div class="capacity-badge">
                        <i class="bi bi-people-fill me-1"></i>${formatNumber(stadium.capacity)}
                    </div>
                    <div class="stadium-icon">
                        <i class="bi bi-building"></i>
                    </div>
                    <h3 class="stadium-name">${escapeHtml(stadium.name)}</h3>
                    <p class="stadium-city mb-0">
                        <i class="bi bi-geo-alt-fill"></i>
                        ${escapeHtml(stadium.city || 'N/A')}
                    </p>
                </div>
                
                <div class="stadium-card-body">
                    ${stadium.capacity ? `
                        <div class="stadium-info-item">
                            <i class="bi bi-people-fill me-2"></i>
                            <div class="flex-grow-1">
                                <div class="stadium-info-label">Sức chứa</div>
                                <div class="stadium-info-value">${formatNumber(stadium.capacity)} chỗ ngồi</div>
                            </div>
                        </div>
                    ` : ''}
                    ${stadium.address ? `
                        <div class="stadium-info-item">
                            <i class="bi bi-pin-map-fill me-2"></i>
                            <div class="flex-grow-1">
                                <div class="stadium-info-label">Địa chỉ</div>
                                <div class="stadium-info-value">${escapeHtml(stadium.address)}</div>
                            </div>
                        </div>
                    ` : ''}
                    ${stadium.country ? `
                        <div class="stadium-info-item">
                            <i class="bi bi-flag-fill me-2"></i>
                            <div class="flex-grow-1">
                                <div class="stadium-info-label">Quốc gia</div>
                                <div class="stadium-info-value">${escapeHtml(stadium.country)}</div>
                            </div>
                        </div>
                    ` : ''}
                </div>
                
                <div class="stadium-card-footer">
                    <button class="btn btn-warning btn-stadium-action btn-sm" onclick="editStadium(${stadium.id})">
                        <i class="bi bi-pencil me-1"></i>Sửa
                    </button>
                    <button class="btn btn-danger btn-stadium-action btn-sm" onclick="deleteStadium(${stadium.id}, '${escapeHtml(stadium.name)}')">
                        <i class="bi bi-trash me-1"></i>Xóa
                    </button>
                </div>
            </div>
        </div>
    `).join('');
}

// Add new stadium
async function addStadium() {
    const name = document.getElementById('stadiumName').value.trim();
    const city = document.getElementById('stadiumCity').value.trim();
    const capacity = document.getElementById('stadiumCapacity').value;
    const country = document.getElementById('stadiumCountry').value.trim();
    const address = document.getElementById('stadiumAddress').value.trim();
    
    if (!name || !city || !capacity) {
        showError('Vui lòng điền đầy đủ thông tin bắt buộc');
        return;
    }
    
    const stadiumData = {
        name: name,
        city: city,
        capacity: parseInt(capacity),
        country: country || null,
        address: address || null
    };
    
    try {
        const response = await fetch(API_BASE_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(stadiumData)
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Thêm sân vận động thành công!');
            bootstrap.Modal.getInstance(document.getElementById('addStadiumModal')).hide();
            document.getElementById('addStadiumForm').reset();
            loadStadiums();
        } else {
            showError(data.message || 'Không thể thêm sân vận động');
        }
    } catch (error) {
        console.error('Error adding stadium:', error);
        showError('Lỗi khi thêm sân vận động');
    }
}

// Edit stadium
async function editStadium(stadiumId) {
    try {
        const response = await fetch(`${API_BASE_URL}/${stadiumId}`);
        const data = await response.json();
        
        if (data.success) {
            const stadium = data.data;
            document.getElementById('editStadiumId').value = stadium.id;
            document.getElementById('editStadiumName').value = stadium.name;
            document.getElementById('editStadiumCity').value = stadium.city || '';
            document.getElementById('editStadiumCapacity').value = stadium.capacity || '';
            document.getElementById('editStadiumCountry').value = stadium.country || '';
            document.getElementById('editStadiumAddress').value = stadium.address || '';
            
            new bootstrap.Modal(document.getElementById('editStadiumModal')).show();
        }
    } catch (error) {
        console.error('Error loading stadium details:', error);
        showError('Không thể tải thông tin sân vận động');
    }
}

// Update stadium
async function updateStadium() {
    const stadiumId = document.getElementById('editStadiumId').value;
    const name = document.getElementById('editStadiumName').value.trim();
    const city = document.getElementById('editStadiumCity').value.trim();
    const capacity = document.getElementById('editStadiumCapacity').value;
    const country = document.getElementById('editStadiumCountry').value.trim();
    const address = document.getElementById('editStadiumAddress').value.trim();
    
    if (!name || !city || !capacity) {
        showError('Vui lòng điền đầy đủ thông tin bắt buộc');
        return;
    }
    
    const stadiumData = {
        name: name,
        city: city,
        capacity: parseInt(capacity),
        country: country || null,
        address: address || null
    };
    
    try {
        const response = await fetch(`${API_BASE_URL}/${stadiumId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(stadiumData)
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Cập nhật sân vận động thành công!');
            bootstrap.Modal.getInstance(document.getElementById('editStadiumModal')).hide();
            loadStadiums();
        } else {
            showError(data.message || 'Không thể cập nhật sân vận động');
        }
    } catch (error) {
        console.error('Error updating stadium:', error);
        showError('Lỗi khi cập nhật sân vận động');
    }
}

// Delete stadium
async function deleteStadium(stadiumId, stadiumName) {
    if (!confirm(`Bạn có chắc chắn muốn xóa sân vận động "${stadiumName}"?`)) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/${stadiumId}`, {
            method: 'DELETE'
        });
        
        const data = await response.json();
        
        if (data.success) {
            showSuccess('Xóa sân vận động thành công!');
            loadStadiums();
        } else {
            showError(data.message || 'Không thể xóa sân vận động');
        }
    } catch (error) {
        console.error('Error deleting stadium:', error);
        showError('Lỗi khi xóa sân vận động');
    }
}

// Filter by capacity
async function filterByCapacity() {
    const range = document.getElementById('filterCapacity').value;
    
    if (!range) {
        displayStadiums(allStadiums);
        return;
    }
    
    const [min, max] = range.split('-').map(Number);
    
    try {
        const response = await fetch(`${API_BASE_URL}/by-capacity-range?minCapacity=${min}&maxCapacity=${max}`);
        const data = await response.json();
        
        if (data.success) {
            displayStadiums(data.data);
            updateStatistics(data.data);
        }
    } catch (error) {
        console.error('Error filtering by capacity:', error);
        showError('Lỗi khi lọc theo sức chứa');
    }
}

// Sort by capacity
async function sortByCapacity() {
    showLoading();
    try {
        const response = await fetch(`${API_BASE_URL}/order-by-capacity`);
        const data = await response.json();
        
        if (data.success) {
            allStadiums = data.data;
            displayStadiums(allStadiums);
            updateStatistics(allStadiums);
        }
    } catch (error) {
        console.error('Error sorting by capacity:', error);
        showError('Lỗi khi sắp xếp');
    } finally {
        hideLoading();
    }
}

// Search functionality
function setupSearchListener() {
    const searchInput = document.getElementById('searchInput');
    searchInput.addEventListener('input', debounce(function(e) {
        const searchTerm = e.target.value.trim().toLowerCase();
        
        if (searchTerm.length === 0) {
            displayStadiums(allStadiums);
            return;
        }
        
        // Client-side search
        const filtered = allStadiums.filter(stadium => 
            (stadium.name && stadium.name.toLowerCase().includes(searchTerm)) ||
            (stadium.city && stadium.city.toLowerCase().includes(searchTerm)) ||
            (stadium.address && stadium.address.toLowerCase().includes(searchTerm))
        );
        
        displayStadiums(filtered);
        updateStatistics(filtered);
    }, 300));
}

// Update statistics
function updateStatistics(stadiums) {
    if (!stadiums || stadiums.length === 0) {
        document.getElementById('totalStadiums').textContent = '0';
        document.getElementById('totalCapacity').textContent = '0';
        document.getElementById('largestStadium').textContent = '-';
        document.getElementById('totalCities').textContent = '0';
        return;
    }
    
    // Total stadiums
    document.getElementById('totalStadiums').textContent = stadiums.length;
    
    // Total capacity
    const totalCapacity = stadiums.reduce((sum, s) => sum + (s.capacity || 0), 0);
    document.getElementById('totalCapacity').textContent = formatNumber(totalCapacity);
    
    // Largest stadium
    const largest = stadiums.reduce((max, s) => 
        (s.capacity || 0) > (max.capacity || 0) ? s : max, stadiums[0]
    );
    document.getElementById('largestStadium').textContent = largest.name.length > 15 ? 
        largest.name.substring(0, 15) + '...' : largest.name;
    
    // Unique cities
    const cities = new Set(stadiums.map(s => s.city).filter(c => c));
    document.getElementById('totalCities').textContent = cities.size;
}

// Utility functions
function formatNumber(num) {
    if (!num) return '0';
    return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',');
}

function showLoading() {
    document.getElementById('loadingSpinner').style.display = 'block';
    document.getElementById('stadiumsContainer').style.display = 'none';
    document.getElementById('emptyState').style.display = 'none';
}

function hideLoading() {
    document.getElementById('loadingSpinner').style.display = 'none';
    document.getElementById('stadiumsContainer').style.display = 'flex';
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

