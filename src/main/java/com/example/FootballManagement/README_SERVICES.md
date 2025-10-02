# Service Layer - Hệ thống Quản lý Giải Vô địch Bóng đá

## Tổng quan
Service layer chứa toàn bộ business logic của hệ thống, xử lý các quy tắc nghiệp vụ, validation và orchestration giữa các entities.

## Cấu trúc Service Layer

### 1. **DTO (Data Transfer Objects)**
- `TeamStandingDto`: Thông tin xếp hạng đội bóng
- `PlayerStatisticsDto`: Thống kê cầu thủ
- `MatchResultDto`: Kết quả trận đấu chi tiết
- `GoalDto`: Thông tin bàn thắng
- `CardDto`: Thông tin thẻ phạt

### 2. **Custom Exceptions**
- `ResourceNotFoundException`: Không tìm thấy tài nguyên
- `BusinessRuleException`: Vi phạm quy tắc nghiệp vụ
- `DuplicateResourceException`: Tài nguyên đã tồn tại

### 3. **Service Interfaces và Implementations**

#### **TeamService / TeamServiceImpl**
**Chức năng chính:**
- CRUD operations cho đội bóng
- Tính toán bảng xếp hạng
- Validation quy tắc đội bóng
- Thống kê điểm số và thành tích

**Business Rules:**
- Tên đội phải duy nhất
- Mỗi đội phải có huấn luyện viên và sân nhà
- Không thể xóa đội đã tham gia trận đấu

#### **PlayerService / PlayerServiceImpl**
**Chức năng chính:**
- CRUD operations cho cầu thủ
- Quản lý số áo trong đội
- Thống kê cá nhân cầu thủ
- Tìm kiếm theo nhiều tiêu chí

**Business Rules:**
- Số áo duy nhất trong đội (1-99)
- Cầu thủ phải từ 16 tuổi trở lên
- Không thể xóa cầu thủ đã có thành tích

#### **MatchService / MatchServiceImpl**
**Chức năng chính:**
- Quản lý lịch thi đấu và kết quả
- Quản lý trạng thái trận đấu
- Quản lý danh sách cầu thủ ra sân
- Cập nhật tỷ số real-time

**Business Rules:**
- Thời gian thi đấu phải trong tương lai
- Một đội không thể thi đấu với chính mình
- Chỉ có thể xóa trận đấu chưa diễn ra

#### **GoalService / GoalServiceImpl**
**Chức năng chính:**
- Quản lý bàn thắng trong trận đấu
- Thống kê ghi bàn theo cầu thủ/đội
- Phân loại bàn thắng (penalty, phản lưới nhà)
- Top ghi bàn và kiến tạo

**Business Rules:**
- Phút ghi bàn hợp lệ (1-120)
- Cầu thủ phải tham gia trận đấu
- Cầu thủ kiến tạo khác cầu thủ ghi bàn

#### **CardService / CardServiceImpl**
**Chức năng chính:**
- Quản lý thẻ phạt trong trận đấu
- Thống kê thẻ phạt theo cầu thủ/đội
- Phân loại thẻ vàng/đỏ
- Kiểm tra quy tắc thẻ phạt

**Business Rules:**
- Phút nhận thẻ hợp lệ (1-120)
- Không thể nhận thêm thẻ sau khi có thẻ đỏ
- 2 thẻ vàng = 1 thẻ đỏ (logic validation)

#### **StadiumService / StadiumServiceImpl**
**Chức năng chính:**
- CRUD operations cho sân vận động
- Quản lý sức chứa và thông tin sân
- Kiểm tra sân đang được sử dụng

**Business Rules:**
- Tên sân phải duy nhất
- Sức chứa tối thiểu 1000 chỗ
- Không thể xóa sân đang làm sân nhà

#### **StatisticsService / StatisticsServiceImpl**
**Chức năng chính:**
- Tổng hợp thống kê toàn giải
- Báo cáo bảng xếp hạng
- Thống kê ghi bàn và thẻ phạt
- Tổng quan giải đấu

## Tính năng Business Logic

### 1. **Tính điểm và Xếp hạng**
```java
// Quy tắc tính điểm: Thắng 3, Hòa 1, Thua 0
// Xếp hạng theo: Điểm > Hiệu số > Số bàn thắng > Đối kháng trực tiếp
List<TeamStandingDto> standings = teamService.getLeagueStandings();
```

### 2. **Validation Nghiệp vụ**
- Kiểm tra tuổi cầu thủ (≥16)
- Validation số áo duy nhất trong đội
- Kiểm tra thời gian trận đấu hợp lệ
- Validation logic thẻ phạt

### 3. **Quản lý Trạng thái**
- Trận đấu: SCHEDULED → IN_PROGRESS → FINISHED
- Cập nhật tỷ số real-time
- Quản lý danh sách cầu thủ ra sân

### 4. **Thống kê và Báo cáo**
- Top ghi bàn/kiến tạo
- Bảng xếp hạng real-time
- Thống kê thẻ phạt theo đội
- Tổng quan giải đấu

## Transaction Management
- `@Transactional` cho write operations
- `@Transactional(readOnly = true)` cho read operations
- Rollback tự động khi có exception

## Error Handling
- Custom exceptions với thông báo tiếng Việt
- Validation chi tiết cho từng business rule
- Graceful handling cho các trường hợp edge case

## Performance Considerations
- Lazy loading cho relationships
- Pagination cho large datasets
- Optimized queries trong repositories
- Caching có thể được thêm sau

## Extensibility
Service layer được thiết kế để dễ dàng mở rộng:
- Thêm business rules mới
- Tích hợp với external services
- Thêm các loại thống kê mới
- Hỗ trợ multiple leagues/seasons

## Usage Examples

```java
// Tạo trận đấu mới
Match match = new Match();
// ... set properties
Match savedMatch = matchService.createMatch(match);

// Bắt đầu trận đấu
matchService.startMatch(matchId);

// Ghi bàn
Goal goal = new Goal();
// ... set properties
goalService.createGoal(goal);

// Cập nhật tỷ số
matchService.updateScore(matchId, 2, 1);

// Kết thúc trận đấu
matchService.finishMatch(matchId);

// Xem bảng xếp hạng
List<TeamStandingDto> standings = teamService.getLeagueStandings();
```

Service layer này cung cấp foundation vững chắc cho việc xây dựng REST API và frontend application.


