# Hệ thống Quản lý Giải Vô địch Bóng đá - Entities và Repositories

## Tổng quan
Hệ thống quản lý giải vô địch bóng đá được thiết kế để lưu trữ và quản lý toàn bộ thông tin về giải đấu, bao gồm các đội bóng, cầu thủ, lịch thi đấu, kết quả trận đấu và các thống kê liên quan.

## Cấu trúc Entities

### 1. **Stadium** (Sân vận động)
- **Thuộc tính**: ID, tên sân, địa chỉ, sức chứa
- **Quan hệ**: 
  - Một sân có thể là sân nhà của nhiều đội (OneToMany với Team)
  - Một sân có thể tổ chức nhiều trận đấu (OneToMany với Match)

### 2. **Coach** (Huấn luyện viên)
- **Thuộc tính**: ID, tên, ngày sinh, quốc tịch, kinh nghiệm, tiểu sử
- **Quan hệ**: 
  - Một huấn luyện viên chỉ dẫn dắt một đội (OneToOne với Team)

### 3. **Team** (Đội bóng)
- **Thuộc tính**: ID, tên đội, ngày thành lập, logo, mô tả
- **Quan hệ**:
  - Một đội có một huấn luyện viên (OneToOne với Coach)
  - Một đội có một sân nhà (ManyToOne với Stadium)
  - Một đội có nhiều cầu thủ (OneToMany với Player)
  - Một đội tham gia nhiều trận đấu (OneToMany với Match)

### 4. **Player** (Cầu thủ)
- **Thuộc tính**: ID, tên, số áo, vị trí, ngày sinh, quốc tịch, chiều cao, cân nặng, tiểu sử
- **Quan hệ**:
  - Một cầu thủ thuộc về một đội (ManyToOne với Team)
  - Một cầu thủ có thể ghi nhiều bàn thắng (OneToMany với Goal)
  - Một cầu thủ có thể nhận nhiều thẻ phạt (OneToMany với Card)
  - Một cầu thủ có thể tham gia nhiều trận đấu (ManyToMany với Match)

### 5. **Referee** (Trọng tài)
- **Thuộc tính**: ID, tên, ngày sinh, quốc tịch, kinh nghiệm, cấp bằng
- **Quan hệ**:
  - Một trọng tài có thể điều khiển nhiều trận đấu (OneToMany với Match)

### 6. **Match** (Trận đấu)
- **Thuộc tính**: ID, thời gian thi đấu, vòng đấu, trạng thái, số khán giả, tỷ số, ghi chú
- **Quan hệ**:
  - Một trận đấu có hai đội (ManyToOne với Team - homeTeam và awayTeam)
  - Một trận đấu diễn ra tại một sân (ManyToOne với Stadium)
  - Một trận đấu có một trọng tài (ManyToOne với Referee)
  - Một trận đấu có danh sách cầu thủ ra sân (ManyToMany với Player)
  - Một trận đấu có nhiều bàn thắng (OneToMany với Goal)
  - Một trận đấu có nhiều thẻ phạt (OneToMany với Card)

### 7. **Goal** (Bàn thắng)
- **Thuộc tính**: ID, phút ghi bàn, phút bù giờ, bàn phản lưới nhà, penalty, mô tả
- **Quan hệ**:
  - Một bàn thắng thuộc về một cầu thủ (ManyToOne với Player)
  - Một bàn thắng thuộc về một trận đấu (ManyToOne với Match)
  - Một bàn thắng có thể có cầu thủ kiến tạo (ManyToOne với Player)

### 8. **Card** (Thẻ phạt)
- **Thuộc tính**: ID, loại thẻ, phút nhận thẻ, phút bù giờ, lý do
- **Quan hệ**:
  - Một thẻ phạt thuộc về một cầu thủ (ManyToOne với Player)
  - Một thẻ phạt thuộc về một trận đấu (ManyToOne với Match)

## Enums

### 1. **Position** (Vị trí cầu thủ)
- GOALKEEPER (Thủ môn)
- DEFENDER (Hậu vệ)
- MIDFIELDER (Tiền vệ)
- FORWARD (Tiền đạo)

### 2. **CardType** (Loại thẻ phạt)
- YELLOW (Thẻ vàng)
- RED (Thẻ đỏ)

### 3. **MatchStatus** (Trạng thái trận đấu)
- SCHEDULED (Đã lên lịch)
- IN_PROGRESS (Đang diễn ra)
- FINISHED (Đã kết thúc)
- CANCELLED (Đã hủy)

## Repositories và Chức năng

### Chức năng Tra cứu
- **PlayerRepository**: Tìm kiếm cầu thủ theo tên, đội, vị trí, quốc tịch
- **TeamRepository**: Tìm kiếm đội bóng theo tên, huấn luyện viên, sân nhà
- **MatchRepository**: Tra cứu lịch thi đấu, kết quả trận đấu

### Chức năng Tính toán
- **MatchRepository**: Tính điểm cho từng đội (thắng 3 điểm, hòa 1 điểm, thua 0 điểm)
- **GoalRepository**: Thống kê bàn thắng theo cầu thủ, đội bóng
- **CardRepository**: Thống kê thẻ phạt theo cầu thủ, đội bóng

### Chức năng Xếp hạng
- Tính tổng điểm của từng đội
- Thống kê tổng số bàn thắng
- Tính hiệu số bàn thắng/bàn thua
- Hỗ trợ xếp hạng theo các tiêu chí

### Chức năng Kết xuất
- Danh sách cầu thủ theo đội và vị trí
- Lịch thi đấu chi tiết
- Bảng xếp hạng các đội
- Tổng kết ghi bàn của giải
- Tình hình phạt thẻ các đội

## Validation
Tất cả entities đều được tích hợp validation annotations để đảm bảo tính toàn vẹn dữ liệu:
- `@NotNull`, `@NotBlank` cho các trường bắt buộc
- `@Positive`, `@PositiveOrZero` cho các giá trị số
- Unique constraints cho các trường duy nhất như tên đội, số áo trong đội

## Cấu hình Database
Hệ thống sử dụng:
- **Database**: SQL Server
- **ORM**: Spring Data JPA với Hibernate
- **Auto DDL**: Tự động tạo bảng từ entities
- **Naming Strategy**: Tự động chuyển đổi tên Java sang SQL


