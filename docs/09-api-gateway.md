# Bài 09. API Gateway (3 ngày)

## Mục tiêu

- Tách ứng dụng theo ranh giới nghiệp vụ.
- Dùng gateway làm cửa vào duy nhất, lo xác thực và giới hạn tần suất.
- Lần theo một yêu cầu qua nhiều service.

## Đề bài

### 1. Tách service

| Service | Phụ trách |
|---|---|
| `user-service` | Đăng ký, đăng nhập, token, thông tin người dùng |
| `order-service` | Sản phẩm, đơn hàng, phí ship, thanh toán giả lập, email |
| `gateway` | Cửa vào, không chứa nghiệp vụ |

- Mỗi service build và chạy độc lập.
- `order-service` không đọc trực tiếp bảng của `user-service`, và ngược lại.

### 2. Định tuyến

- `/api/users/**` đến `user-service`, gồm cả đăng ký và đăng nhập.
- `/api/orders/**` đến `order-service`.
- Bạn tự quyết định và ghi lại đường dẫn để client xem sản phẩm.

### 3. Xác thực tại gateway

- Gateway kiểm tra JWT. Token sai hoặc thiếu bị chặn ngay, không đến service phía sau.
- Các API công khai, như đăng nhập, đi qua được mà không cần token.
- Service phía sau biết ai đang gọi. Client không thể giả mạo thông tin này.
- Phân quyền theo chủ sở hữu đơn vẫn do `order-service` quyết định.

### 4. Giới hạn tần suất

- Mỗi người dùng tối đa 10 yêu cầu mỗi giây, đếm bằng Redis.
- Vượt mức trả 429.

### 5. Request-id và log tập trung

- Gateway gắn request-id cho mỗi yêu cầu, chuyển tiếp cho service và trả lại client trong response.
- Mọi dòng log của mọi service trong cùng một yêu cầu đều có request-id đó.
- Log của tất cả container xem được ở một nơi bằng `docker compose logs`. Không cần thêm công cụ khác.

## Output cần đạt

- Ba ứng dụng chạy bằng docker compose, client chỉ gọi gateway.
- `docs/notes/09-gateway.md`: sơ đồ, bảng định tuyến, lý do chọn ranh giới tách.
- Một đoạn log theo dấu một yêu cầu tạo đơn qua gateway và service.

## Checklist tự kiểm tra

- [ ] Đăng ký, đăng nhập, đặt hàng, nhận email: chạy trọn luồng qua gateway.
- [ ] Token sai: `order-service` không có dòng log nào cho yêu cầu đó.
- [ ] Client tự gửi header giả danh người khác: không có tác dụng.
- [ ] Gửi 30 yêu cầu trong 1 giây: có yêu cầu nhận 429; người dùng khác không bị ảnh hưởng.
- [ ] Chạy hai gateway: giới hạn vẫn tính chung.
- [ ] Tìm theo một request-id ra đủ log của gateway và service.
- [ ] Tắt `user-service`: người đã có token vẫn đặt hàng được.
- [ ] Tắt `order-service`: gateway trả lỗi 5xx rõ ràng, đúng cấu trúc lỗi chung.
- [ ] Port của service phía sau không mở ra ngoài khi chạy bằng compose.

## Thông tin kết nối

```powershell
docker compose --profile cache --profile mq up -d --wait
```

| Service | Từ máy | Từ container |
|---|---|---|
| MySQL | `localhost:3307` | `mysql:3306` |
| Redis | `localhost:6379` | `redis:6379` |
| RabbitMQ | `localhost:5672` | `rabbitmq:5672` |
| Mailpit SMTP | `localhost:1025` | `mailpit:1025` |

- Port gợi ý khi chạy trên máy: gateway 8080, `order-service` 8083, `user-service` 8084. Các port 8081, 8082, 8086 đã dành cho WebGoat, WebWolf và Kafka UI.
- Spring Boot 3.5 đi với Spring Cloud **2025.0.x**. Các nhánh mới hơn dành cho Spring Boot 4.
- Tài khoản `order_hub` chỉ có quyền trên database `order_hub` và `employees`. Muốn thêm database, dùng `root` / `root`.

## Repo tham khảo

- [spring-guides/gs-gateway](https://github.com/spring-guides/gs-gateway)
