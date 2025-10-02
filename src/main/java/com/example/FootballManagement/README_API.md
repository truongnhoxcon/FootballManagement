# REST API Documentation - Hệ thống Quản lý Giải Vô địch Bóng đá

## Tổng quan
REST API cung cấp các endpoints để quản lý toàn bộ hệ thống giải vô địch bóng đá, bao gồm đội bóng, cầu thủ, trận đấu, bàn thắng, thẻ phạt và thống kê.

## Base URL
```
http://localhost:8080/api
```

## Response Format
Tất cả API responses đều có format chuẩn:

```json
{
  "success": true,
  "message": "Thành công",
  "data": {...},
  "timestamp": "2024-01-01T10:00:00",
  "path": "/api/teams"
}
```

## Authentication
Hiện tại API chưa yêu cầu authentication. Có thể được thêm vào sau.

## API Endpoints

### 1. Teams Management (`/api/teams`)

#### Get All Teams
```http
GET /api/teams
```
**Response:** Danh sách tất cả đội bóng

#### Get Team by ID
```http
GET /api/teams/{id}
```
**Response:** Thông tin chi tiết đội bóng

#### Create Team
```http
POST /api/teams
Content-Type: application/json

{
  "name": "Manchester United",
  "foundedDate": "1878-01-01",
  "description": "Câu lạc bộ bóng đá nổi tiếng",
  "coach": {
    "id": 1
  },
  "homeStadium": {
    "id": 1
  }
}
```

#### Update Team
```http
PUT /api/teams/{id}
```

#### Delete Team
```http
DELETE /api/teams/{id}
```

#### Get League Standings
```http
GET /api/teams/standings
```
**Response:** Bảng xếp hạng giải đấu

#### Search Teams
```http
GET /api/teams/search?name=Manchester
```

### 2. Players Management (`/api/players`)

#### Get All Players
```http
GET /api/players
```

#### Get Player by ID
```http
GET /api/players/{id}
```

#### Create Player
```http
POST /api/players
Content-Type: application/json

{
  "name": "Cristiano Ronaldo",
  "jerseyNumber": 7,
  "position": "FORWARD",
  "birthDate": "1985-02-05",
  "nationality": "Portugal",
  "height": 187.0,
  "weight": 84.0,
  "team": {
    "id": 1
  }
}
```

#### Get Players by Team
```http
GET /api/players/by-team/{teamId}
```

#### Get Players by Position
```http
GET /api/players/by-position/{position}
```
**Positions:** `GOALKEEPER`, `DEFENDER`, `MIDFIELDER`, `FORWARD`

#### Get Top Scorers
```http
GET /api/players/top-scorers?limit=10
```

#### Get Player Statistics
```http
GET /api/players/{id}/statistics
```

### 3. Matches Management (`/api/matches`)

#### Get All Matches
```http
GET /api/matches
```

#### Create Match
```http
POST /api/matches
Content-Type: application/json

{
  "matchDateTime": "2024-12-25T15:00:00",
  "round": 1,
  "homeTeam": {
    "id": 1
  },
  "awayTeam": {
    "id": 2
  },
  "stadium": {
    "id": 1
  },
  "referee": {
    "id": 1
  }
}
```

#### Start Match
```http
POST /api/matches/{id}/start
```

#### Finish Match
```http
POST /api/matches/{id}/finish
```

#### Update Score
```http
PUT /api/matches/{id}/score?homeScore=2&awayScore=1
```

#### Get Upcoming Matches
```http
GET /api/matches/upcoming
```

#### Get Finished Matches
```http
GET /api/matches/finished
```

#### Get Match Results
```http
GET /api/matches/results
```

### 4. Goals Management (`/api/goals`)

#### Create Goal
```http
POST /api/goals
Content-Type: application/json

{
  "minute": 45,
  "extraTime": 2,
  "isOwnGoal": false,
  "isPenalty": false,
  "description": "Bàn thắng đẹp mắt",
  "player": {
    "id": 1
  },
  "match": {
    "id": 1
  },
  "assistPlayer": {
    "id": 2
  }
}
```

#### Get Goals by Match
```http
GET /api/goals/by-match/{matchId}
```

#### Get Goals by Player
```http
GET /api/goals/by-player/{playerId}
```

#### Get Top Scorers
```http
GET /api/goals/top-scorers
```

#### Get Penalty Goals
```http
GET /api/goals/penalties
```

### 5. Cards Management (`/api/cards`)

#### Create Card
```http
POST /api/cards
Content-Type: application/json

{
  "cardType": "YELLOW",
  "minute": 30,
  "reason": "Phạm lỗi thô bạo",
  "player": {
    "id": 1
  },
  "match": {
    "id": 1
  }
}
```
**Card Types:** `YELLOW`, `RED`

#### Get Cards by Match
```http
GET /api/cards/by-match/{matchId}
```

#### Get Cards by Player
```http
GET /api/cards/by-player/{playerId}
```

#### Get Yellow Cards
```http
GET /api/cards/yellow
```

#### Get Red Cards
```http
GET /api/cards/red
```

### 6. Stadiums Management (`/api/stadiums`)

#### Get All Stadiums
```http
GET /api/stadiums
```

#### Create Stadium
```http
POST /api/stadiums
Content-Type: application/json

{
  "name": "Old Trafford",
  "address": "Manchester, England",
  "capacity": 74879
}
```

#### Search Stadiums by Address
```http
GET /api/stadiums/search-by-address?address=Manchester
```

#### Get Stadiums by Capacity Range
```http
GET /api/stadiums/by-capacity-range?minCapacity=50000&maxCapacity=80000
```

### 7. Statistics (`/api/statistics`)

#### Get League Table
```http
GET /api/statistics/league-table
```
**Response:** Bảng xếp hạng với điểm số, hiệu số, thứ hạng

#### Get League Overview
```http
GET /api/statistics/league-overview
```
**Response:** Tổng quan giải đấu (số đội, cầu thủ, trận đấu, bàn thắng, thẻ phạt)

#### Get Team Statistics
```http
GET /api/statistics/team/{teamId}
```
**Response:** Thống kê chi tiết của đội (điểm số, bàn thắng, thẻ phạt, cầu thủ)

#### Get Player Statistics
```http
GET /api/statistics/player/{playerId}
```
**Response:** Thống kê chi tiết của cầu thủ (bàn thắng, kiến tạo, thẻ phạt)

#### Get Top Scorers
```http
GET /api/statistics/top-scorers?limit=10
```

#### Get Goal Statistics by Team
```http
GET /api/statistics/goals/by-team
```

#### Get Card Statistics by Team
```http
GET /api/statistics/cards/by-team
```

### 8. Management (`/api/management`)

#### Get System Info
```http
GET /api/management/system-info
```

#### Health Check
```http
GET /api/management/health
```

#### Get Available Positions
```http
GET /api/management/enums/positions
```

#### Get Available Card Types
```http
GET /api/management/enums/card-types
```

#### Get API Endpoints
```http
GET /api/management/api-endpoints
```

## Error Handling

### Error Response Format
```json
{
  "success": false,
  "message": "Thông báo lỗi",
  "data": null,
  "timestamp": "2024-01-01T10:00:00",
  "path": "/api/teams/999"
}
```

### HTTP Status Codes
- `200 OK` - Thành công
- `201 Created` - Tạo mới thành công
- `400 Bad Request` - Dữ liệu không hợp lệ
- `404 Not Found` - Không tìm thấy tài nguyên
- `409 Conflict` - Tài nguyên đã tồn tại
- `500 Internal Server Error` - Lỗi server

### Common Error Messages
- `"Đội bóng không tìm thấy với id : '999'"` - Resource not found
- `"Tên đội đã tồn tại với tên : 'Manchester United'"` - Duplicate resource
- `"Tên đội không được để trống"` - Validation error
- `"Không thể xóa đội bóng đã tham gia trận đấu"` - Business rule violation

## Usage Examples

### Complete Match Flow
```bash
# 1. Tạo trận đấu
POST /api/matches
{
  "matchDateTime": "2024-12-25T15:00:00",
  "homeTeam": {"id": 1},
  "awayTeam": {"id": 2},
  "stadium": {"id": 1},
  "referee": {"id": 1}
}

# 2. Bắt đầu trận đấu
POST /api/matches/1/start

# 3. Ghi bàn thắng
POST /api/goals
{
  "minute": 25,
  "player": {"id": 7},
  "match": {"id": 1}
}

# 4. Cập nhật tỷ số
PUT /api/matches/1/score?homeScore=1&awayScore=0

# 5. Kết thúc trận đấu
POST /api/matches/1/finish

# 6. Xem bảng xếp hạng
GET /api/statistics/league-table
```

### Get Team Complete Information
```bash
# Thông tin cơ bản đội
GET /api/teams/1

# Danh sách cầu thủ
GET /api/players/by-team/1

# Thống kê đội
GET /api/statistics/team/1

# Lịch thi đấu
GET /api/matches/by-team/1
```

## CORS Support
API hỗ trợ CORS với `@CrossOrigin(origins = "*")` cho phép truy cập từ mọi domain.

## Future Enhancements
- Authentication & Authorization
- Pagination cho large datasets
- File upload cho logo đội, ảnh cầu thủ
- Real-time updates với WebSocket
- API versioning
- Rate limiting
- Caching layer


