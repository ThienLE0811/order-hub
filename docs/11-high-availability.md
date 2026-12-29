# Bài 11. High Availability (4 ngày)

## Mục tiêu

- Tìm ra điểm chết duy nhất trong hệ thống và cách xử lý.
- Dựng và thử failover thật, không chỉ vẽ sơ đồ.
- Đặt mục tiêu SLO, RTO, RPO và đo được chúng.

## Đề bài

### 1. Sơ đồ HA

Vẽ hệ thống hiện tại, đánh dấu từng điểm chết duy nhất. Vẽ bản cải tiến và ghi rõ phần nào bạn thực sự dựng trong bài này.

### 2. Readiness và liveness

- Bật hai loại kiểm tra cho các service.
- Quyết định MySQL, Redis, RabbitMQ ảnh hưởng đến loại nào, và giải thích.

### 3. MySQL replication

- Dựng 1 máy ghi và 1 máy đọc.
- Trong `order-service`, tách datasource: ghi vào máy ghi, đọc từ máy đọc.
- Việc kiểm tra tồn kho khi đặt hàng không được dựa vào dữ liệu trễ.

### 4. Redis Sentinel

- Dựng 1 master, 2 replica, 3 sentinel.
- Tắt master khi app đang chạy, đo thời gian đến khi app dùng lại được Redis.

### 5. SLA, SLO, RTO, RPO

- Đặt SLO cho API đặt hàng và API xem sản phẩm, gồm tỷ lệ thành công và p95.
- Đặt RTO, RPO cho MySQL và Redis, so với con số đo được ở mục 3 và 4.

### 6. Giám sát

- Xuất metrics của app bằng Micrometer, cho Prometheus thu thập.
- Dashboard Grafana có: số yêu cầu mỗi giây, tỷ lệ lỗi, p95, kết nối HikariCP, bộ nhớ JVM, và số đơn đã tạo.

## Output cần đạt

- `docs/notes/11-ha.md`: hai sơ đồ, bảng SLO, bảng RTO/RPO mục tiêu và thực đo.
- Nhật ký failover Redis và thí nghiệm replication, có mốc thời gian.
- Dashboard Grafana lưu thành file trong repo, tự có lại sau khi xóa volume.

## Checklist tự kiểm tra

- [ ] Tắt Redis không làm app bị khởi động lại liên tục.
- [ ] App chưa sẵn sàng thì không nhận yêu cầu.
- [ ] Ghi vào máy ghi, thấy dữ liệu ở máy đọc; tài khoản của app không ghi được vào máy đọc.
- [ ] Vừa tạo đơn rồi xem ngay: không bị 404 do replication trễ.
- [ ] Dừng replication, đặt hàng đồng thời: vẫn không bán quá tồn kho.
- [ ] Tắt Redis master: sentinel chọn master mới, app tự kết nối lại mà không cần khởi động lại.
- [ ] Bật lại master cũ: nó trở thành replica.
- [ ] Prometheus báo target của app là `UP`.
- [ ] Tạo lỗi có chủ đích: dashboard thể hiện được.
- [ ] Endpoint quản trị không lộ ra ngoài qua gateway.

## Thông tin kết nối

```powershell
docker compose --profile monitor up -d --wait
```

| Service | Từ máy | Từ container | Tài khoản |
|---|---|---|---|
| Prometheus | <http://localhost:9091> | `prometheus:9090` | |
| Grafana | <http://localhost:3001> | | `admin` / `admin` |

- Cấu hình thu thập nằm ở `docker/prometheus/prometheus.yml`, hiện chỉ theo dõi chính Prometheus. Sửa xong thì chạy `docker compose restart prometheus`.
- Từ container Prometheus, app chạy trên máy có địa chỉ `host.docker.internal:8080`.
- Grafana đã có sẵn nguồn dữ liệu tên `Prometheus`. Thư mục `docker/grafana/provisioning` được gắn vào `/etc/grafana/provisioning`.
- App hiện chỉ mở endpoint `health`.
- Bài này cần nhiều container. Hãy tắt những profile không dùng.

## Repo tham khảo

- [spring-guides/gs-actuator-service](https://github.com/spring-guides/gs-actuator-service)
