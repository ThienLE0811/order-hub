# Bài 07. Redis (4 ngày)

## Mục tiêu

- Dùng cache đúng chỗ và biết khi nào dữ liệu trong cache bị cũ.
- Dùng counter và sorted set cho bài toán phù hợp.
- Dùng khóa phân tán chống gửi đơn hai lần.
- Chứng minh hiệu quả bằng số đo.

## Đề bài

### 1. Cache sản phẩm

- `GET /products/{id}` dùng `@Cacheable`, có TTL.
- `PUT /products/{id}` dùng `@CacheEvict`.
- Mọi thao tác khác làm đổi sản phẩm, gồm cả đặt và hủy đơn làm đổi tồn kho, cũng không được để cache trả dữ liệu cũ.
- Redis tắt thì vẫn xem được sản phẩm, chỉ chậm hơn.

### 2. Counter và sorted set

- Đếm số lượt xem từng sản phẩm. Lượt xem lấy từ cache cũng phải được tính.
- `GET /products/top-selling?limit=10`: sản phẩm bán chạy theo số lượng đã bán. Hủy đơn thì trừ lại.

### 3. Chống double-submit

- Dùng khóa của Redisson để hai yêu cầu tạo đơn giống nhau, đến gần như cùng lúc, chỉ được xử lý một lần.
- Khóa bổ sung cho cơ chế `Idempotency-Key` ở bài 04, không thay thế nó.
- Khóa phải tự hết hạn nếu app chết giữa chừng.

### 4. Đo latency

Đo `GET /products/{id}` với ít nhất 1.000 yêu cầu trong hai trường hợp: không cache và có cache. Ghi p50, p95, p99.

### 5. So sánh với Memcached

Viết một trang so sánh: kiểu dữ liệu, lưu xuống đĩa, sao chép, cách dùng bộ nhớ, và khi nào chọn bên nào.

## Output cần đạt

- API sản phẩm có cache, lượt xem và danh sách bán chạy.
- `docs/notes/07-latency.md`: bảng số đo và cách đo.
- `docs/notes/07-redis-memcached.md`: dài khoảng một trang.
- Test cho việc xóa cache và chống double-submit.

## Checklist tự kiểm tra

- [ ] Gọi GET hai lần: lần hai không có câu SQL nào.
- [ ] PUT rồi GET ngay: thấy dữ liệu mới.
- [ ] Đặt hàng rồi GET ngay: thấy tồn kho mới.
- [ ] Transaction bị rollback: cache và danh sách bán chạy không sai theo.
- [ ] Key trong Redis có TTL, xem được bằng `TTL`.
- [ ] Giá tiền đọc từ cache vẫn đúng tuyệt đối, không mất số lẻ.
- [ ] 10 yêu cầu cùng `Idempotency-Key` gửi cùng lúc: 1 đơn.
- [ ] Tắt Redis: xem sản phẩm vẫn được; bạn quyết định và ghi lại việc đặt hàng nên xử lý ra sao.
- [ ] 100 lượt xem đồng thời: counter tăng đúng 100.
- [ ] Việc quyết định còn hàng hay không vẫn dựa vào database, không dựa vào cache.

## Thông tin kết nối

```powershell
docker compose --profile cache up -d --wait
docker compose exec redis redis-cli
```

| Từ đâu | Địa chỉ | Mật khẩu |
|---|---|---|
| App chạy trên máy | `localhost:6379` | không có |
| App chạy trong compose | `redis:6379` | không có |

Bạn tự thêm dependency cho Spring Cache, Redis và Redisson. Chọn bản Redisson có hỗ trợ Spring Boot 3.5.

## Repo tham khảo

- [spring-guides/gs-caching](https://github.com/spring-guides/gs-caching)
