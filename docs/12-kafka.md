# Bài 12. Kafka (4 ngày)

## Mục tiêu

- Hiểu topic, partition, key, offset và consumer group.
- Kiểm soát việc commit offset và đọc lại dữ liệu cũ.
- Biết khi nào chọn Kafka, khi nào chọn RabbitMQ.

## Đề bài

### 1. Gửi sự kiện đơn hàng

- Tạo topic `order-events` có 3 partition.
- Gửi sự kiện khi đơn được tạo và khi đơn bị hủy.
- Các sự kiện của cùng một đơn phải được đọc đúng thứ tự.
- Luồng gửi email bằng RabbitMQ ở bài 08 giữ nguyên.

### 2. Consumer thống kê

Viết consumer tính số đơn và doanh thu theo ngày từ `order-events`, lưu vào database. Đơn bị hủy thì trừ lại.

### 3. Consumer group và rebalance

- Chạy 2 instance consumer cùng group, ghi lại partition của từng instance.
- Tắt 1 instance, bật lại, rồi tăng lên 4 instance. Giải thích từng lần phân chia.

### 4. Commit offset thủ công

- Chỉ commit sau khi đã lưu kết quả.
- Tắt đột ngột consumer giữa lúc xử lý và cho thấy số liệu vẫn đúng sau khi chạy lại.

### 5. Replay

Xóa bảng thống kê, đọc lại từ đầu topic và dựng lại số liệu. Kết quả phải giống trước khi xóa.

### 6. So sánh

Lập bảng RabbitMQ / Kafka / ActiveMQ: mô hình, thứ tự, lưu trữ, đọc lại, thử lại và DLQ, thông lượng, trường hợp phù hợp. Phần ActiveMQ chỉ cần đọc tài liệu, không cần cài.

## Output cần đạt

- Producer và consumer chạy được, số liệu khớp với bảng đơn hàng.
- `docs/notes/12-kafka.md`: nhật ký rebalance, thí nghiệm replay, bảng so sánh.

## Checklist tự kiểm tra

- [ ] Kafka UI cho thấy `order-events` có đúng 3 partition.
- [ ] Sự kiện của cùng một đơn luôn nằm ở cùng partition.
- [ ] Đơn bị rollback không sinh ra sự kiện.
- [ ] Với 4 consumer cùng group, bạn giải thích được vì sao có 1 consumer không nhận gì.
- [ ] Tắt consumer giữa chừng rồi bật lại: không mất và không tính trùng doanh thu.
- [ ] Replay hai lần liên tiếp cho cùng một kết quả.
- [ ] Một message hỏng không chặn mãi cả partition.
- [ ] Doanh thu dùng `BigDecimal`, không lệch khi đi qua JSON.
- [ ] Xem được lag của consumer group trên Kafka UI.

## Thông tin kết nối

```powershell
docker compose --profile kafka up -d --wait
```

| Từ đâu | Bootstrap server |
|---|---|
| App chạy trên máy | `localhost:9094` |
| Container trong compose, và lệnh chạy bên trong container Kafka | `kafka:9092` |

- Kafka UI: <http://localhost:8086>
- Bộ lệnh Kafka: `docker compose exec kafka ls /opt/kafka/bin`
- Cluster chỉ có 1 broker, nên replication factor tối đa là 1.
- Topic được tự động tạo khi có người gửi vào sẽ chỉ có 1 partition. Hãy tạo topic trước.
- Bạn tự thêm dependency Spring Kafka. Spring Boot đã quản lý version.

## Repo tham khảo

- [spring-projects/spring-kafka](https://github.com/spring-projects/spring-kafka)
