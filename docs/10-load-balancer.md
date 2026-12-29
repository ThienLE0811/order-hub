# Bài 10. Load Balancer (2 ngày)

## Mục tiêu

- Phân biệt cân bằng tải phía client và phía server.
- So sánh các thuật toán chia tải bằng thí nghiệm.
- Giữ hệ thống phục vụ được khi một instance ngừng.

## Đề bài

### 1. Spring Cloud LoadBalancer

- Chạy nhiều instance `order-service`.
- Gateway chia yêu cầu cho các instance bằng Spring Cloud LoadBalancer, danh sách instance khai báo trong cấu hình.

### 2. Nginx với 3 instance

- Đặt Nginx trước 3 instance `order-service`.
- Mỗi response cho biết instance nào đã xử lý, để đếm được.
- Chạy lần lượt round robin và `least_conn`. Tạo tình huống một instance chậm hơn hẳn để thấy khác biệt.

### 3. Health check

- Tắt 1 trong 3 instance khi đang có yêu cầu chạy liên tục.
- Ghi lại số yêu cầu lỗi, thời gian Nginx ngừng gửi đến instance đó, và điều xảy ra khi bật lại.
- Làm lại thí nghiệm với Spring Cloud LoadBalancer và so sánh.

### 4. ip_hash

- Chuyển sang `ip_hash` và mô tả sự thay đổi.
- Trả lời: `order-hub` có cần `ip_hash` không, vì sao?

## Output cần đạt

- Cấu hình Nginx và compose cho 3 instance.
- `docs/notes/10-load-balancer.md`: bảng số yêu cầu mỗi instance nhận theo từng thuật toán, và kết quả khi tắt 1 instance.

## Checklist tự kiểm tra

- [ ] 300 yêu cầu với round robin: mỗi instance nhận xấp xỉ 100.
- [ ] Với một instance chậm, `least_conn` cho kết quả khác round robin và bạn giải thích được.
- [ ] Tắt 1 instance: hệ thống vẫn phục vụ, số lỗi được ghi lại.
- [ ] Bật lại instance: nó nhận yêu cầu trở lại mà không cần khởi động lại Nginx.
- [ ] Yêu cầu tạo đơn bị gửi lại sang instance khác không tạo hai đơn.
- [ ] Tồn kho vẫn đúng khi 3 instance cùng nhận đơn.
- [ ] Đăng nhập một lần, yêu cầu rơi vào instance nào cũng dùng được.
- [ ] Log vẫn có địa chỉ IP thật của client và request-id.
- [ ] Bạn giải thích được vì sao mọi yêu cầu từ máy bạn dồn vào một instance khi dùng `ip_hash`.

## Thông tin kết nối

- Port gợi ý cho Nginx: `8088`.
- Trong mạng compose, các container gọi nhau bằng tên service; xem README mục "Port và tài khoản".
- Khung dự án chưa có Nginx. Bạn tự thêm vào `docker-compose.yml` với version image cố định.

## Repo tham khảo

- [spring-guides/gs-spring-cloud-loadbalancer](https://github.com/spring-guides/gs-spring-cloud-loadbalancer)
