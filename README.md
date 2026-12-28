# SparkRoom

**SparkRoom** là nền tảng **Chat Room thời gian thực (v1)** và sẽ mở rộng thành **Phòng chơi Quiz trực tiếp (v2)** ngay trong cùng phòng chat. Dự án được thiết kế để vừa ôn tập trọn bộ kiến thức nền CNTT (*DSA, OOP, Concurrency, Mạng máy tính, CSDL, Kiến trúc hệ thống*) vừa phù hợp đưa vào GitHub/CV xin vị trí **Java Backend Intern**.

## Kiến trúc tổng quan

```mermaid
flowchart LR
    Client["Trình duyệt (HTML/JS + STOMP)"] -->|REST API + JWT| Controller["REST Controllers (auth, room, chat)"]
    Client <-->|WebSocket /ws| WS["WebSocket STOMP Broker (/topic, /queue)"]
    Controller --> Core["Core DSA & Concurrency (LruCache, RateLimiter, PresenceTracker)"]
    WS --> Core
    Controller --> DB[("H2 (dev) / PostgreSQL (prod) + Flyway")]
```

## Tech Stack

- **Ngôn ngữ & Framework:** Java 21, Spring Boot 3.4, Maven
- **Real-time:** Spring WebSocket (STOMP + SockJS)
- **Bảo mật:** Spring Security, JWT (JJWT), BCrypt
- **Database:** H2 (`MODE=PostgreSQL` cho `dev`), PostgreSQL 16 (`prod`), Spring Data JPA, Flyway
- **Tài liệu API & Kiểm thử:** OpenAPI / Swagger UI, JUnit 5

## Thiết kế Database (v1)

Migration khởi tạo tại [`V1__init_schema.sql`](src/main/resources/db/migration/V1__init_schema.sql):
- `users`: thông tin tài khoản và mật khẩu đã băm BCrypt.
- `rooms`: phòng chat với mã mời `code` (6–12 ký tự) và cột `type` (`CHAT`, `DIRECT`, sẵn sàng mở rộng `QUIZ` ở v2).
- `room_members`: thành viên và vai trò trong phòng (`HOST`, `MEMBER`).
- `messages`: lịch sử tin nhắn kèm Composite Index `(room_id, created_at DESC)` phục vụ Cursor Pagination.

## Cách chạy dự án

### 1. Chế độ `dev` (Mặc định — Không cần Docker / PostgreSQL)
Chạy trực tiếp bằng Maven hoặc bấm Run class `SparkRoomApplication` trong IntelliJ IDEA:

```bash
mvn spring-boot:run
```

Sau khi chạy thành công, truy cập:
- Trang chủ: `http://localhost:8080`
- Health Check: `http://localhost:8080/api/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 Console: `http://localhost:8080/h2-console` *(JDBC URL: `jdbc:h2:file:./data/sparkroom;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH`, User: `sa`, Password để trống)*

### 2. Chế độ `prod` (Với Docker + PostgreSQL)
Khi máy đã cài Docker Desktop:

```bash
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### Chạy kiểm thử (Unit / Integration Test)

```bash
mvn test
```

## Lộ trình phát triển

### Bản v1 — Chat Room
- [x] Khởi tạo khung Spring Boot 3, Dual Profile (`dev` H2 / `prod` PostgreSQL), Flyway schema & WebSocket config
- [ ] **Tuần 1:** Đăng ký / Đăng nhập (JWT), bộ lọc `JwtAuthenticationFilter`, CRUD phòng chat & Join/Leave bằng mã phòng
- [ ] **Tuần 2:** Chat phòng real-time qua STOMP, nhắn riêng 1-1 (DM), danh sách Online (`PresenceTracker`) & Typing indicator
- [ ] **Tuần 3:** Lưu tin nhắn + Cursor Pagination, cài đặt `LruCache` (HashMap + Doubly Linked List) & `TokenBucketRateLimiter` + Unit Test
- [ ] **Tuần 4:** Giao diện web chat đa tab trong `static/`, GitHub Actions CI, hoàn thiện README & GIF demo

### Bản v2 — Live Quiz trong phòng chat
- [ ] Tạo bộ câu hỏi & phiên Quiz gắn theo `room_id`
- [ ] Đẩy câu hỏi đồng loạt qua WebSocket, tính điểm theo tốc độ ở Server
- [ ] Bảng xếp hạng (Leaderboard) cập nhật trực tiếp sau mỗi câu hỏi
