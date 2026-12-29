# Bài 08. RabbitMQ (5 ngày)

## Mục tiêu

- Hiểu exchange, queue, binding, ack và dead letter queue.
- Tách việc gửi email ra khỏi luồng đặt hàng.
- Xử lý lỗi, thử lại và message trùng.

## Đề bài

### 1. Tutorial

Làm các tutorial trong thư mục `spring-amqp` của repo tham khảo, từ bài 1 đến bài 5. Ghi lại khác biệt giữa các loại exchange.

### 2. Sự kiện OrderCreated

- Tạo đơn thành công thì publish `OrderCreated`.
- Đơn bị rollback thì không có message nào được gửi.
- Message đủ thông tin để gửi email mà không chứa dữ liệu nhạy cảm.
- RabbitMQ tạm thời không kết nối được: bạn quyết định việc đặt hàng xử lý ra sao, ghi lại lựa chọn và rủi ro.

### 3. Consumer gửi email

- Gửi email xác nhận đơn qua Mailpit: mã đơn, danh sách sản phẩm, phí ship, tổng tiền.
- Dùng manual ack, chỉ ack khi email đã gửi xong.
- Cùng một message đến hai lần: chỉ gửi một email.

### 4. Thử lại và DLQ

- Gửi lỗi thì thử lại 3 lần, có khoảng chờ giữa các lần. Vẫn lỗi thì chuyển vào DLQ.
- Tổng cộng tối đa 4 lần xử lý: 1 lần đầu và 3 lần thử lại.
- Có cách đưa message từ DLQ về xử lý lại sau khi đã sửa nguyên nhân.

### 5. Consumer ngừng hoạt động

Tắt consumer, tạo 5 đơn, bật lại. Ghi lại điều xảy ra với các message.

## Output cần đạt

- Email xác nhận hiện trên Mailpit sau khi đặt hàng.
- Sơ đồ exchange, queue, binding và đường đi của message lỗi trong `docs/notes/08-rabbitmq.md`.
- Nhật ký thí nghiệm khi consumer tắt và khi Mailpit tắt.

## Checklist tự kiểm tra

- [ ] API đặt hàng phản hồi mà không chờ gửi email.
- [ ] Đặt hàng thất bại vì hết hàng: không có message, không có email.
- [ ] Tắt Mailpit rồi đặt hàng: log cho thấy đúng 4 lần xử lý, sau đó message nằm trong DLQ.
- [ ] Trong lúc một message đang chờ thử lại, message khác vẫn được xử lý.
- [ ] Tắt consumer, tạo 5 đơn, bật lại: đủ 5 email, không trùng.
- [ ] Tắt consumer ngay khi đang xử lý: message không mất.
- [ ] Khởi động lại RabbitMQ: queue và message chưa xử lý còn nguyên.
- [ ] Message sai định dạng không làm consumer lặp vô hạn.
- [ ] Đưa message từ DLQ về xử lý lại thành công.

## Thông tin kết nối

```powershell
docker compose --profile mq up -d --wait
```

| Service | Từ máy | Từ container | Tài khoản |
|---|---|---|---|
| RabbitMQ | `localhost:5672` | `rabbitmq:5672` | `order_hub` / `order_hub` |
| RabbitMQ UI | <http://localhost:15672> | | `order_hub` / `order_hub` |
| Mailpit SMTP | `localhost:1025` | `mailpit:1025` | không cần |
| Mailpit UI | <http://localhost:8025> | | không cần |

- Mailpit nhận mọi email và không gửi ra ngoài. Vẫn chỉ nên dùng địa chỉ giả như `a@order-hub.test`.
- Tắt, bật Mailpit khi thí nghiệm: `docker compose stop mailpit` và `docker compose start mailpit`.
- Bạn tự thêm dependency cho RabbitMQ và gửi mail.

## Repo tham khảo

- [rabbitmq/rabbitmq-tutorials](https://github.com/rabbitmq/rabbitmq-tutorials)
