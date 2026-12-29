# Bài 04. ORM (3 ngày)

## Mục tiêu

- Chuyển từ lưu trong bộ nhớ sang MySQL bằng Spring Data JPA.
- Ánh xạ quan hệ và nhận ra vấn đề N+1.
- Quản lý thay đổi schema bằng Flyway.
- Viết integration test với database thật.

## Đề bài

### 1. JPA và Flyway

- Chuyển CRUD Product và Order sang Spring Data JPA, database `order_hub`.
- Toàn bộ bảng do Flyway tạo. Hibernate chỉ kiểm tra schema, không tự tạo hay sửa bảng.
- Cột tiền dùng kiểu số thập phân chính xác, khớp với `BigDecimal`.
- API của bài 01 và 02 giữ nguyên hành vi.

### 2. Quan hệ

- `@OneToMany`: một đơn có nhiều dòng sản phẩm.
- `@ManyToMany`: một sản phẩm thuộc nhiều nhóm, một nhóm có nhiều sản phẩm. Khi tạo hoặc sửa sản phẩm có thể gán danh sách nhóm.

### 3. N+1

- Tái hiện N+1 ở API danh sách đơn có kèm dòng sản phẩm và tên sản phẩm.
- Ghi lại số câu SQL với 20 đơn, sửa, rồi đếm lại.
- Phân trang phải vẫn đúng sau khi sửa.

### 4. Tạo đơn và trừ tồn kho

- Tạo đơn và trừ tồn kho nằm trong **cùng một transaction**.
- Không đủ hàng ở bất kỳ dòng nào: không tạo đơn, không trừ dòng nào, trả 409.
- Thanh toán bị từ chối: tồn kho giữ nguyên.
- Hủy đơn thì hoàn lại tồn kho, đúng một lần.

Trường hợp nhiều người đặt cùng lúc sẽ làm ở bài 05.

### 5. Gửi lại cùng một yêu cầu

Client gửi kèm header `Idempotency-Key` khi tạo đơn:

- Cùng key, cùng nội dung: trả lại đơn đã tạo, không tạo đơn thứ hai, không trừ kho lần hai.
- Cùng key, khác nội dung: trả 409.
- Thiếu key: trả 400.
- Database phải là nơi bảo đảm cuối cùng rằng một key không sinh ra hai đơn.

### 6. Integration test

Dùng Testcontainers với MySQL cho các tình huống ở mục 4 và 5.

## Output cần đạt

- App chạy trên database trống, Flyway tự tạo đủ bảng.
- `docs/notes/04-n-plus-1.md`: số câu SQL trước và sau khi sửa, kèm giải thích.
- Bộ integration test chạy qua bằng `.\mvnw.cmd test`.

## Checklist tự kiểm tra

- [ ] Khởi động lại app: dữ liệu còn nguyên.
- [ ] Không sửa file migration đã chạy; thay đổi mới nằm ở file mới.
- [ ] Đơn 2 dòng, dòng thứ hai thiếu hàng: tồn kho dòng thứ nhất không đổi.
- [ ] Gửi cùng một yêu cầu 3 lần: 1 đơn, kho trừ 1 lần, 3 kết quả cùng mã đơn.
- [ ] Hủy cùng một đơn 2 lần: kho chỉ được hoàn 1 lần.
- [ ] Số câu SQL của API danh sách đơn không tăng theo số đơn.
- [ ] Xóa sản phẩm đã có trong đơn: đơn cũ vẫn xem được, hoặc API từ chối rõ ràng.
- [ ] API không trả thẳng entity ra ngoài.
- [ ] Unit test của bài 02 vẫn chạy qua, ít phải sửa.
- [ ] Test không phụ thuộc vào thứ tự chạy.

## Thông tin kết nối

| Mục | Giá trị |
|---|---|
| MySQL | `localhost:3307`, database `order_hub` |
| Tài khoản | `order_hub` / `order_hub` |
| Image cho Testcontainers | `mysql:8.4.13`, giống docker compose |

- Bạn tự thêm dependency cho JPA và Flyway vào `pom.xml`. Spring Boot đã quản lý version của chúng.
- Test mẫu `OrderHubApplicationTests` cho thấy Testcontainers đã hoạt động trên máy bạn.

## Repo tham khảo

- [spring-projects/spring-petclinic](https://github.com/spring-projects/spring-petclinic)
