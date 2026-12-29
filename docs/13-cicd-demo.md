# Bài 13. CI/CD & Demo (2 ngày)

## Mục tiêu

- Tự động kiểm tra mọi thay đổi trước khi merge.
- Tự động build và phát hành image.
- Trình bày được hệ thống cho người khác hiểu.

## Đề bài

### 1. Build và test mỗi pull request

- Dùng GitHub Actions, chạy trên mọi pull request vào `main`.
- Chạy toàn bộ test, gồm cả test dùng Testcontainers.
- Pull request có test lỗi thì không merge được.

### 2. Build và push image

- Khi merge vào `main`, build image của từng service và push lên GitHub Container Registry.
- Mỗi image có tag cho biết chính xác nó được build từ commit nào.
- Pull request không được push image.

### 3. README và sơ đồ kiến trúc

- Cập nhật README: hệ thống làm gì, cách chạy trọn bộ, các quyết định kỹ thuật chính.
- Vẽ sơ đồ kiến trúc: service, database, cache, message broker, giám sát và luồng dữ liệu.

### 4. Demo

Chuẩn bị kịch bản demo 10 đến 15 phút:

1. Đăng ký, đăng nhập, xem sản phẩm, đặt hàng, nhận email.
2. Gửi lại cùng một yêu cầu, chỉ có một đơn.
3. Nhiều người cùng đặt sản phẩm sắp hết, không bán quá tồn kho.
4. Tắt một instance, hệ thống vẫn phục vụ.
5. Xem hoạt động trên Grafana, RabbitMQ UI và Kafka UI.

## Output cần đạt

- Workflow chạy qua trên GitHub, có image trong registry.
- README và sơ đồ đã cập nhật.
- `docs/notes/13-demo.md`: kịch bản demo và những điểm bạn muốn cải thiện tiếp.

## Checklist tự kiểm tra

- [ ] Mở pull request có test lỗi: GitHub chặn merge.
- [ ] Lần chạy thứ hai nhanh hơn nhờ cache Maven.
- [ ] Không có mật khẩu hay token trong file workflow, log hoặc image.
- [ ] Workflow chỉ có những quyền nó cần.
- [ ] Kéo image từ registry về và chạy được trên máy, không build lại.
- [ ] Từ tag của image tìm được đúng commit.
- [ ] Clone repo sang thư mục mới, làm theo README là chạy được.
- [ ] Demo chạy trọn từ trạng thái không có dữ liệu.

## Thông tin kết nối

| Mục | Giá trị |
|---|---|
| Repo | <https://github.com/ThienLE0811/order-hub> |
| Registry | `ghcr.io` |
| JDK dùng trong CI | 21 |

- Runner Ubuntu của GitHub có sẵn Docker, đủ cho Testcontainers.
- Khi chạy trọn bộ trên máy, xem README để biết port và tài khoản. Theo dõi RAM bằng `docker stats`.

## Repo tham khảo

- [actions/starter-workflows](https://github.com/actions/starter-workflows)
