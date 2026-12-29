# Bài 02. Design Pattern (4 ngày)

## Mục tiêu

- Áp dụng SOLID vào code thật, giải thích được mỗi lần tách lớp giải quyết vấn đề gì.
- Tách rõ Controller, Service, Repository.
- Dùng Strategy và Factory đúng chỗ.
- Viết unit test nhanh, không cần Spring hay database.

## Đề bài

Viết lại module Order của bài 01. Dữ liệu vẫn lưu trong bộ nhớ. API cũ phải tiếp tục hoạt động.

### 1. Tách tầng

- Controller chỉ lo HTTP, Service lo nghiệp vụ, Repository lo lưu trữ.
- Service không được phụ thuộc vào cách lưu cụ thể. Sang bài 04 bạn sẽ thay phần lưu trữ, khi đó Service cần sửa càng ít càng tốt.

### 2. Phí ship bằng Strategy

Client chọn một cách giao hàng khi tạo đơn:

| Cách giao | Phí |
|---|---|
| `STANDARD` | 30.000; miễn phí khi tiền hàng từ 500.000 trở lên |
| `EXPRESS` | 50.000, cộng 5.000 cho mỗi sản phẩm từ sản phẩm thứ 4 |
| `PICKUP` | 0 |

Số sản phẩm là tổng số lượng của mọi dòng. Đơn phải lưu riêng tiền hàng, phí ship và tổng thanh toán.

### 3. Thanh toán giả lập bằng Factory

Client chọn một cách thanh toán. Factory tạo `PaymentMethod` tương ứng:

| Cách thanh toán | Kết quả |
|---|---|
| `COD` | `PENDING` |
| `BANK_TRANSFER` | `PAID` |
| `E_WALLET` | `PAID`; từ chối khi tổng thanh toán trên 10.000.000 |

Thanh toán bị từ chối thì không tạo đơn, API trả lỗi 422. Không gọi cổng thanh toán thật.

### 4. Unit test

Dùng JUnit 5 và Mockito cho phí ship, factory và service đặt hàng.

## Output cần đạt

- Module Order đã tách tầng, API nhận thêm cách giao và cách thanh toán.
- Bộ unit test chạy trong vài giây.
- `docs/notes/02-solid.md`: với mỗi nguyên tắc SOLID, chỉ ra một chỗ trong code của bạn và lý do.

## Checklist tự kiểm tra

- [ ] Thêm một cách giao hàng mới mà không sửa Service đặt hàng.
- [ ] Thêm một cách thanh toán mới mà không sửa Service đặt hàng.
- [ ] Có test ở biên: tiền hàng 499.999 và 500.000; 3 và 4 sản phẩm; tổng 10.000.000 và 10.000.001.
- [ ] Có test cho đơn giao `EXPRESS` gồm nhiều dòng, mỗi dòng số lượng lớn hơn 1.
- [ ] Có test chứng minh thanh toán bị từ chối thì không có đơn nào được lưu.
- [ ] Cách giao hoặc cách thanh toán không tồn tại trả 400, đúng cấu trúc lỗi chung.
- [ ] Unit test không khởi động Spring, không cần Docker.
- [ ] Controller không chứa công thức tính tiền.
- [ ] Bạn giải thích được pattern nào đã cân nhắc nhưng không dùng, và vì sao.

## Thông tin kết nối

Không cần service nào ngoài app. Test mẫu có sẵn vẫn cần Docker; để chỉ chạy một lớp unit test:

```powershell
.\mvnw.cmd test "-Dtest=TenLopTest"
```

## Repo tham khảo

- [iluwatar/java-design-patterns](https://github.com/iluwatar/java-design-patterns): đọc phần `strategy` và các phần `factory`.
