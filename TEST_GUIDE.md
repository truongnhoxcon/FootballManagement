# 🎯 HƯỚNG DẪN TEST FLOW ĐẦY ĐỦ - FOOTBALL MANAGEMENT SYSTEM

## 📋 TỔNG QUAN

File này hướng dẫn bạn test toàn bộ hệ thống từ A-Z với 23 bước hoàn chỉnh.

---

## 🚀 BƯỚC 1: CHUẨN BỊ

### 1.1. Đảm bảo SQL Server đang chạy
```sql
-- Kiểm tra database
SELECT name FROM sys.databases WHERE name = 'FootballManagement';

-- Nếu chưa có, tạo database
CREATE DATABASE FootballManagement;
```

### 1.2. Cấu hình application.properties
Kiểm tra file `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=FootballManagement;encrypt=true;trustServerCertificate=true
spring.datasource.username=nhombay
spring.datasource.password=123
```

### 1.3. Start Application
```bash
# Windows
restart.bat

# Linux/Mac
./restart.sh

# Hoặc
mvn clean spring-boot:run
```

**Chờ đến khi thấy:**
```
Started FootballManagementApplication in X.XXX seconds
```

---

## 📥 BƯỚC 2: IMPORT POSTMAN COLLECTION

### 2.1. Mở Postman
- Download tại: https://www.postman.com/downloads/

### 2.2. Import Collection
1. Click **Import** (góc trên trái)
2. Chọn file: `FootballManagement_Complete_TestFlow.postman_collection.json`
3. Click **Import**

### 2.3. Verify Import
Bạn sẽ thấy collection với 23 steps:
- Step 01: Health Check
- Step 02: Create Stadium
- Step 03-23: Các bước tiếp theo

---

## 🎮 BƯỚC 3: CHẠY TEST FLOW

### Option A: Chạy Tự động (Recommended)
1. Right-click vào collection name
2. Chọn **Run collection**
3. Click **Run Football Management - Complete Test Flow**
4. Xem kết quả trong tab **Run Results**

### Option B: Chạy Thủ công
Chạy từng request theo thứ tự từ Step 01 đến Step 23.

---

## 📝 CHI TIẾT TỪNG BƯỚC

### **Step 01: Health Check ✅**
```http
GET /api/management/health
```
**Mục đích:** Kiểm tra hệ thống hoạt động  
**Expected:** 200 OK, status = "UP"

---

### **Step 02: Create Stadium ✅**
```http
POST /api/stadiums
{
  "name": "Old Trafford",
  "address": "Sir Matt Busby Way, Manchester",
  "capacity": 74879
}
```
**Mục đích:** Tạo sân vận động  
**Expected:** 201 Created  
**Save:** `stadiumId` → Dùng cho team

---

### **Step 03: Create Coach 1 ✅**
```http
POST /api/coaches
{
  "name": "Erik ten Hag",
  "birthDate": "1970-02-02",
  "nationality": "Netherlands",
  "experience": 15
}
```
**Mục đích:** Tạo HLV cho Man Utd  
**Expected:** 201 Created  
**Save:** `coach1Id`

---

### **Step 04: Create Team 1 (Man Utd) ✅**
```http
POST /api/teams
{
  "name": "Manchester United",
  "foundedDate": "1878-03-01",
  "description": "The Red Devils",
  "coach": {"id": {{coach1Id}}},
  "homeStadium": {"id": {{stadiumId}}}
}
```
**Mục đích:** Tạo đội Manchester United  
**Expected:** 201 Created  
**Save:** `team1Id` → Đội nhà

---

### **Step 05: Create Coach 2 ✅**
```http
POST /api/coaches
{
  "name": "Jurgen Klopp",
  "birthDate": "1967-06-16",
  "nationality": "Germany",
  "experience": 20
}
```
**Mục đích:** Tạo HLV cho Liverpool  
**Expected:** 201 Created  
**Save:** `coach2Id`

---

### **Step 06: Create Team 2 (Liverpool) ✅**
```http
POST /api/teams
{
  "name": "Liverpool",
  "foundedDate": "1892-06-03",
  "description": "The Reds",
  "coach": {"id": {{coach2Id}}},
  "homeStadium": {"id": {{stadiumId}}}
}
```
**Mục đích:** Tạo đội Liverpool  
**Expected:** 201 Created  
**Save:** `team2Id` → Đội khách

---

### **Step 07: Create Player 1 (Bruno - Man Utd) ✅**
```http
POST /api/players
{
  "name": "Bruno Fernandes",
  "jerseyNumber": 8,
  "position": "MIDFIELDER",
  "birthDate": "1994-09-08",
  "nationality": "Portugal",
  "height": 179.0,
  "weight": 69.0,
  "team": {"id": {{team1Id}}}
}
```
**Mục đích:** Tạo cầu thủ cho Man Utd  
**Expected:** 201 Created  
**Save:** `player1Id`  
**Quan trọng:** Player này thuộc team1Id (Man Utd)

---

### **Step 08: Create Player 2 (Salah - Liverpool) ✅**
```http
POST /api/players
{
  "name": "Mohamed Salah",
  "jerseyNumber": 11,
  "position": "FORWARD",
  "birthDate": "1992-06-15",
  "nationality": "Egypt",
  "height": 175.0,
  "weight": 71.0,
  "team": {"id": {{team2Id}}}
}
```
**Mục đích:** Tạo cầu thủ cho Liverpool  
**Expected:** 201 Created  
**Save:** `player2Id`  
**Quan trọng:** Player này thuộc team2Id (Liverpool)

---

### **Step 09: Create Referee ✅**
```http
POST /api/referees
{
  "name": "Michael Oliver",
  "birthDate": "1985-02-20",
  "nationality": "England",
  "experience": 10,
  "licenseLevel": "FIFA"
}
```
**Mục đích:** Tạo trọng tài  
**Expected:** 201 Created  
**Save:** `refereeId`

---

### **Step 10: Verify Data ✅**
```http
GET /api/teams
```
**Mục đích:** Xác minh tất cả data đã được tạo  
**Expected:** 200 OK, có ít nhất 2 teams

---

### **Step 11: Create Match ✅**
```http
POST /api/matches
{
  "matchDateTime": "2024-12-25T15:00:00",
  "round": 1,
  "homeTeam": {"id": {{team1Id}}},
  "awayTeam": {"id": {{team2Id}}},
  "stadium": {"id": {{stadiumId}}},
  "referee": {"id": {{refereeId}}}
}
```
**Mục đích:** Tạo trận đấu Man Utd vs Liverpool  
**Expected:** 201 Created, status = "SCHEDULED"  
**Save:** `matchId`  
**Quan trọng:** homeTeam ≠ awayTeam

---

### **Step 12: Start Match ✅**
```http
POST /api/matches/{{matchId}}/start
```
**Mục đích:** Bắt đầu trận đấu  
**Expected:** 200 OK, status = "IN_PROGRESS"  
**Quan trọng:** Phải start match trước khi ghi bàn!

---

### **Step 13: Debug Goal Validation ✅**
```http
GET /api/debug/check-goal-validation?playerId={{player1Id}}&matchId={{matchId}}
```
**Mục đích:** Kiểm tra player có thuộc team trong match không  
**Expected:** isValid = true  
**Nếu false:** Xem validationMessage để biết lý do

---

### **Step 14: Create Goal 1 (Bruno) ⚽**
```http
POST /api/goals
{
  "minute": 25,
  "isOwnGoal": false,
  "isPenalty": false,
  "description": "Beautiful goal from outside the box",
  "player": {"id": {{player1Id}}},
  "match": {"id": {{matchId}}}
}
```
**Mục đích:** Bruno ghi bàn phút 25  
**Expected:** 201 Created  
**Điều kiện:** player1 phải thuộc team1 (homeTeam)

---

### **Step 15: Create Goal 2 (Salah) ⚽**
```http
POST /api/goals
{
  "minute": 45,
  "extraTime": 2,
  "isOwnGoal": false,
  "isPenalty": false,
  "description": "Mohamed Salah equalizer",
  "player": {"id": {{player2Id}}},
  "match": {"id": {{matchId}}}
}
```
**Mục đích:** Salah ghi bàn gỡ hòa phút 45+2  
**Expected:** 201 Created  
**Điều kiện:** player2 phải thuộc team2 (awayTeam)

---

### **Step 16: Create Card (Yellow) 🟨**
```http
POST /api/cards
{
  "cardType": "YELLOW",
  "minute": 30,
  "reason": "Tactical foul",
  "player": {"id": {{player2Id}}},
  "match": {"id": {{matchId}}}
}
```
**Mục đích:** Salah nhận thẻ vàng  
**Expected:** 201 Created

---

### **Step 17: Update Score 📊**
```http
PUT /api/matches/{{matchId}}/score?homeScore=1&awayScore=1
```
**Mục đích:** Cập nhật tỷ số 1-1  
**Expected:** 200 OK

---

### **Step 18: Finish Match 🏁**
```http
POST /api/matches/{{matchId}}/finish
```
**Mục đích:** Kết thúc trận đấu  
**Expected:** 200 OK, status = "FINISHED"

---

### **Step 19: Get Match Result 📋**
```http
GET /api/matches/{{matchId}}/result
```
**Mục đích:** Xem kết quả chi tiết  
**Expected:** 200 OK với goals, cards, score

---

### **Step 20: Get League Standings 🏆**
```http
GET /api/teams/standings
```
**Mục đích:** Xem bảng xếp hạng  
**Expected:** 200 OK  
**Kết quả:** Cả 2 đội đều có 1 điểm (hòa)

---

### **Step 21: Get Top Scorers 👑**
```http
GET /api/players/top-scorers?limit=5
```
**Mục đích:** Xem danh sách vua phá lưới  
**Expected:** Bruno và Salah mỗi người 1 bàn

---

### **Step 22: Get Card Statistics 🟨🟥**
```http
GET /api/cards/statistics
```
**Mục đích:** Xem thống kê thẻ phạt  
**Expected:** 1 thẻ vàng (Salah)

---

### **Step 23: Get League Overview 📊**
```http
GET /api/statistics/league-overview
```
**Mục đích:** Xem tổng quan giải đấu  
**Expected:** Tất cả thống kê tổng hợp

---

## 🎯 EXPECTED RESULTS

Sau khi hoàn thành flow:

### **Bảng xếp hạng:**
```
1. Manchester United - 1 điểm (0W 1D 0L)
2. Liverpool - 1 điểm (0W 1D 0L)
```

### **Top ghi bàn:**
```
1. Bruno Fernandes - 1 bàn
2. Mohamed Salah - 1 bàn
```

### **Thẻ phạt:**
```
- Tổng thẻ vàng: 1 (Salah)
- Tổng thẻ đỏ: 0
```

### **Kết quả trận đấu:**
```
Manchester United 1 - 1 Liverpool
Sân: Old Trafford
Trọng tài: Michael Oliver
```

---

## 🔍 TROUBLESHOOTING

### **Lỗi: "Cầu thủ phải thuộc một trong hai đội thi đấu"**

**Nguyên nhân:** Player.teamId không khớp với Match.homeTeamId hoặc Match.awayTeamId

**Giải pháp:**
1. Chạy debug endpoint:
   ```
   GET /api/debug/check-goal-validation?playerId=X&matchId=Y
   ```
2. Kiểm tra response:
   - Player thuộc team nào?
   - Match có teams nào?
   - TeamIds có khớp không?

**Fix:**
- Đảm bảo player1 có `team.id = team1Id`
- Đảm bảo player2 có `team.id = team2Id`
- Đảm bảo match có `homeTeam.id = team1Id` và `awayTeam.id = team2Id`

---

### **Lỗi: "Một đội không thể thi đấu với chính mình"**

**Nguyên nhân:** Match.homeTeamId = Match.awayTeamId

**Giải pháp:**
- Tạo 2 teams khác nhau (Step 4 và Step 6)
- Đảm bảo `team1Id ≠ team2Id`

---

### **Lỗi: "Thời gian thi đấu phải trong tương lai"**

**Nguyên nhân:** Validation time (đã disabled)

**Giải pháp:**
- Đã được fix trong code
- Nếu vẫn lỗi, check MatchServiceImpl.java

---

### **Lỗi: 401 Unauthorized**

**Nguyên nhân:** Spring Security chưa được config

**Giải pháp:**
- Kiểm tra file `SecurityConfig.java` đã tồn tại
- Restart application
- Nếu vẫn lỗi, xem file `SECURITY_FIX_README.md`

---

## ✅ CHECKLIST TRƯỚC KHI TEST

- [ ] SQL Server đang chạy
- [ ] Database "FootballManagement" đã được tạo
- [ ] application.properties đã cấu hình đúng
- [ ] Application đã start thành công
- [ ] Không có lỗi trong console
- [ ] Postman collection đã import
- [ ] Collection variables được reset (rỗng)

---

## 🎯 CÁCH CHẠY TEST

### **Method 1: Collection Runner (Tự động)**
```
1. Right-click collection
2. Run collection
3. Xem kết quả tự động
4. Tất cả 23 tests sẽ chạy tuần tự
```

### **Method 2: Manual (Thủ công)**
```
1. Click Step 01
2. Click Send
3. Verify response
4. Click Step 02
5. Click Send
6. ... tiếp tục đến Step 23
```

---

## 📊 KẾT QUẢ MONG ĐỢI

### **Console Output:**
```
✅ Step 1: Health Check - PASSED
✅ Stadium ID: 1
✅ Coach 1 ID: 1
✅ Team 1 (Man Utd) ID: 1
✅ Coach 2 ID: 2
✅ Team 2 (Liverpool) ID: 2
✅ Player 1 ID: 1
✅ Player 2 ID: 2
✅ Referee ID: 1
✅ Match ID: 1
📊 Score: 1 - 1
🏁 Match Status: FINISHED
⚽ Goals: 2
🟨 Cards: 1
✅✅✅ ALL TESTS COMPLETED SUCCESSFULLY! ✅✅✅
```

---

## 🎓 TIPS & BEST PRACTICES

### **1. Variables tự động:**
Collection đã config để tự động lưu IDs vào variables. Bạn không cần copy/paste IDs thủ công.

### **2. Kiểm tra Console:**
Click vào tab **Console** (góc dưới Postman) để xem logs chi tiết.

### **3. Test Scripts:**
Mỗi request có test scripts tự động verify response.

### **4. Debug Endpoint:**
Dùng Step 13 để debug nếu Step 14 fail.

### **5. Reset để test lại:**
```sql
-- Xóa tất cả dữ liệu
USE FootballManagement;
DROP TABLE IF EXISTS cards;
DROP TABLE IF EXISTS goals;
DROP TABLE IF EXISTS match_away_team_players;
DROP TABLE IF EXISTS match_home_team_players;
DROP TABLE IF EXISTS matches;
DROP TABLE IF EXISTS players;
DROP TABLE IF EXISTS teams;
DROP TABLE IF EXISTS coaches;
DROP TABLE IF EXISTS referees;
DROP TABLE IF EXISTS stadiums;

-- Restart application để JPA tạo lại tables
```

---

## 🚀 NEXT STEPS

Sau khi test flow thành công, bạn có thể:

1. **Tạo thêm data:**
   - Thêm nhiều teams
   - Thêm nhiều players cho mỗi team
   - Tạo nhiều matches

2. **Test các tính năng nâng cao:**
   - Search players
   - Filter matches by round
   - Get statistics by team
   - Top scorers
   - Card statistics

3. **Test edge cases:**
   - Tạo player với số áo trùng
   - Tạo team với tên trùng
   - Ghi bàn cho player không thuộc team
   - 2 thẻ vàng → thẻ đỏ

---

## 📞 HỖ TRỢ

Nếu gặp vấn đề:

1. **Kiểm tra console log** của application
2. **Chạy debug endpoint** (Step 13)
3. **Verify data** bằng GET requests
4. **Check database** trực tiếp trong SQL Server

---

## 🎉 DONE!

Sau khi hoàn thành flow này, bạn đã test được:
- ✅ 8 entities (Stadium, Coach, Team, Player, Referee, Match, Goal, Card)
- ✅ CRUD operations
- ✅ Business logic (tính điểm, xếp hạng)
- ✅ Validation rules
- ✅ Statistics và reporting
- ✅ Complete workflow từ đầu đến cuối

**Happy Testing! 🚀🎉**


