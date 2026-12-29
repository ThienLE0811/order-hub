# Bài 01. REST API & Docker (4 ngày)

## Mục tiêu

- Thiết kế REST API đúng method, status code và định dạng lỗi thống nhất.
- Kiểm tra dữ liệu đầu vào, phân trang và sắp xếp.
- Đóng gói app thành image và chạy cùng MySQL bằng docker compose.
- Làm việc theo branch và pull request.

## Đề bài

Ở bài 01 và 02, dữ liệu lưu **trong bộ nhớ**, tắt app là mất. Chưa cần dùng database, chưa cần trừ tồn kho.

### 1. Product

| API | Yêu cầu |
|---|---|
| `POST /products` | Tạo sản phẩm |
| `GET /products/{id}` | Xem chi tiết |
| `GET /products` | Danh sách có phân trang, sắp xếp |
| `PUT /products/{id}` | Cập nhật |
| `DELETE /products/{id}` | Xóa |

Sản phẩm gồm: mã SKU (không trùng), tên, giá, số lượng tồn kho.

- Giá dùng `BigDecimal`, lớn hơn 0, tối đa 2 chữ số thập phân.
- Tồn kho là số nguyên, không âm.
- SKU và tên không được trống, có giới hạn độ dài do bạn chọn.

### 2. Order

| API | Yêu cầu |
|---|---|
| `POST /orders` | Tạo đơn |
| `GET /orders/{id}` | Xem chi tiết |
| `GET /orders` | Danh sách có phân trang, sắp xếp |
| `PUT /orders/{id}` | Sửa thông tin người nhận |
| `DELETE /orders/{id}` | Hủy đơn: đơn chuyển sang `CANCELLED`, vẫn xem lại được |

Đơn gồm: tên và email người nhận, trạng thái, thời điểm tạo, tổng tiền và danh sách sản phẩm (mỗi dòng có số lượng và đơn giá).

- Client chỉ gửi mã sản phẩm và số lượng. Server tự lấy giá và tính tổng tiền.
- Đơn có ít nhất một dòng, số lượng mỗi dòng từ 1 trở lên.
- Đổi giá sản phẩm không làm đổi đơn đã tạo.
- Đơn đã hủy thì không sửa được nữa.

### 3. Quy ước chung

- Kiểm tra đầu vào bằng `@Valid`, xử lý lỗi tập trung bằng `@RestControllerAdvice`.
- Mọi lỗi trả về cùng một cấu trúc JSON. Lỗi validation phải chỉ ra từng trường sai.
- Kích thước trang có mức tối đa. Trường sắp xếp không hợp lệ trả lỗi 400.
- Swagger UI mô tả đủ API, kèm các status code có thể trả về.

### 4. Docker

- Viết `Dockerfile` cho app.
- Thêm service `app` vào `docker-compose.yml`, có healthcheck, chỉ khởi động khi MySQL đã sẵn sàng, đọc cấu hình từ biến môi trường.

### 5. Git

- Làm trên branch riêng, chia commit nhỏ, mở pull request vào `main` và tự review trước khi merge.

## Output cần đạt

- 10 API chạy được trên Swagger UI.
- `docker compose up -d --build --wait` bật được cả app và MySQL.
- Một pull request có mô tả và ít nhất 3 commit có ý nghĩa.

## Checklist tự kiểm tra

- [ ] Tạo thành công trả 201; không tìm thấy trả 404; dữ liệu sai trả 400; trùng SKU trả 409.
- [ ] Gửi JSON sai cú pháp hoặc id không phải số: vẫn đúng cấu trúc lỗi chung, không lộ stack trace.
- [ ] Hai sản phẩm giá 0.10 và 0.20, mỗi loại mua 1: tổng là đúng 0.30.
- [ ] Client cố gửi giá hoặc tổng tiền: server không dùng giá trị đó.
- [ ] `size=1000000` không trả về một triệu dòng.
- [ ] Trang vượt quá số trang hiện có không gây lỗi 500.
- [ ] Trong source không có `double` hay `float` cho tiền.
- [ ] Xóa image rồi build lại từ đầu vẫn chạy.
- [ ] Mật khẩu không nằm trong `Dockerfile`.
- [ ] Test mẫu có sẵn vẫn chạy qua.

## Thông tin kết nối

| Từ đâu | Địa chỉ MySQL | Tài khoản |
|---|---|---|
| App chạy trên máy | `localhost:3307`, database `order_hub` | `order_hub` / `order_hub` |
| App chạy trong compose | `mysql:3306`, database `order_hub` | `order_hub` / `order_hub` |

- Biến môi trường app đang đọc: `APP_PORT`, `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`.
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Health: <http://localhost:8080/actuator/health>

## Repo tham khảo

- [spring-guides/gs-rest-service](https://github.com/spring-guides/gs-rest-service)
