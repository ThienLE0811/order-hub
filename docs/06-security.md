# Bài 06. Security (5 ngày)

## Mục tiêu

- Tự khai thác vài lỗ hổng phổ biến trong môi trường luyện tập để hiểu cách phòng.
- Đăng nhập bằng JWT với access token và refresh token.
- Phân quyền theo vai trò và theo chủ sở hữu dữ liệu.
- Rà soát app theo OWASP Top 10.

## Đề bài

### 1. WebGoat

Hoàn thành các bài về SQL Injection, XSS và Broken Authentication. Chỉ thực hành tấn công trên WebGoat ở máy bạn.

Với mỗi loại, ghi: lỗi nằm ở đâu, khai thác thế nào, và `order-hub` có nguy cơ tương tự không.

### 2. Người dùng và JWT

| API | Yêu cầu |
|---|---|
| `POST /auth/register` | Đăng ký bằng email và mật khẩu, luôn có role `USER` |
| `POST /auth/login` | Trả access token và refresh token |
| `POST /auth/refresh` | Đổi refresh token lấy cặp token mới |
| `POST /auth/logout` | Vô hiệu refresh token |

- Mật khẩu lưu bằng BCrypt.
- Access token hết hạn sau 15 phút, refresh token sau 7 ngày.
- Refresh token đã dùng hoặc đã đăng xuất thì không dùng lại được.
- Khóa ký token đọc từ biến môi trường, không nằm trong Git.
- Có cách tạo tài khoản `ADMIN` đầu tiên mà không mở lỗ hổng cho người khác tự lên `ADMIN`.

### 3. Phân quyền

| Hành động | Khách | USER | ADMIN |
|---|---|---|---|
| Xem sản phẩm | có | có | có |
| Thêm, sửa, xóa sản phẩm | | | có |
| Tạo đơn | | có | có |
| Xem, sửa, hủy đơn của mình | | có | có |
| Xem, sửa, hủy đơn của người khác | | | có |

- Dùng `@PreAuthorize`.
- Đơn gắn với người đang đăng nhập, không nhận mã người dùng từ client.
- `Idempotency-Key` của người này không được ảnh hưởng đến người khác.

### 4. CORS

Chỉ cho phép origin `http://localhost:5173`, đọc từ cấu hình.

### 5. OWASP Top 10

Rà soát app theo bản mới nhất trên owasp.org. Mỗi mục ghi: có áp dụng không, đã xử lý thế nào, còn thiếu gì.

## Output cần đạt

- `docs/notes/06-webgoat.md` và `docs/notes/06-owasp.md`.
- API đăng nhập và phân quyền chạy được, thử được trên Swagger UI bằng token.
- Test cho bảng phân quyền ở trên.

## Checklist tự kiểm tra

- [ ] Chưa đăng nhập trả 401, sai quyền trả 403, đúng cấu trúc lỗi chung.
- [ ] USER A đoán mã đơn của USER B: không xem, sửa hay hủy được.
- [ ] Gửi `role=ADMIN` khi đăng ký: vẫn là `USER`.
- [ ] Sửa một ký tự trong token, dùng token hết hạn: đều bị từ chối.
- [ ] Dùng refresh token để gọi API đặt hàng: bị từ chối.
- [ ] Dùng lại refresh token cũ: bị từ chối.
- [ ] Đăng nhập sai không cho biết email có tồn tại hay không.
- [ ] Log và response không chứa mật khẩu hay token.
- [ ] Yêu cầu từ origin khác `http://localhost:5173` không được CORS cho phép.
- [ ] Hai người dùng khác nhau dùng cùng một `Idempotency-Key`: mỗi người có đơn riêng.
- [ ] Database không lưu mật khẩu ở dạng đọc được.

## Thông tin kết nối

```powershell
docker compose --profile security up -d --wait
```

| Service | Địa chỉ | Tài khoản |
|---|---|---|
| WebGoat | <http://localhost:8081/WebGoat> | tự đăng ký |
| WebWolf | <http://localhost:8082/WebWolf> | dùng tài khoản WebGoat |

WebGoat cố ý có lỗ hổng. Port chỉ mở trên `127.0.0.1`; đừng đổi thành `0.0.0.0`, và tắt nó khi học xong.

## Repo tham khảo

- [WebGoat/WebGoat](https://github.com/WebGoat/WebGoat)
