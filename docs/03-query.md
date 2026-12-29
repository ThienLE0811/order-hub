# Bài 03. Query (4 ngày)

## Mục tiêu

- Viết DDL có đủ khóa chính, khóa ngoại, index và constraint.
- Viết thành thạo JOIN, GROUP BY, subquery và window function.
- Dùng `JdbcTemplate` và hiểu ranh giới của transaction.

## Đề bài

Làm trên database `employees`. Nạp dữ liệu trước, xem README mục "DB mẫu employees".

Quy ước của dữ liệu: `to_date = '9999-01-01'` nghĩa là bản ghi đang có hiệu lực.

### 1. DDL

Viết câu lệnh tạo hai bảng mới. Mỗi bảng phải có khóa chính, khóa ngoại, constraint và index phù hợp:

- `department_budgets`: ngân sách của phòng ban theo năm. Mỗi phòng chỉ có một ngân sách mỗi năm, số tiền không âm.
- `department_transfers`: lịch sử chuyển phòng ban, gồm nhân viên, phòng cũ, phòng mới, ngày hiệu lực, lý do, thời điểm ghi nhận. Phòng cũ phải khác phòng mới. Bảng thường được tra theo nhân viên, mới nhất trước.

### 2. 20 query

**JOIN từ 3 bảng**

1. Nhân viên đang làm việc: mã, họ tên, phòng ban, chức danh hiện tại.
2. Trưởng phòng hiện tại của từng phòng, kèm lương hiện tại.
3. Nhân viên phòng Sales có lương hiện tại trên 100.000.
4. Nhân viên từng làm ở từ hai phòng ban, kèm tên các phòng.
5. Nhân viên và trưởng phòng hiện tại của họ, bỏ qua người tự quản lý mình.
6. Nhân viên từng là trưởng phòng nhưng hiện không còn giữ vị trí đó, kèm tên phòng.

**GROUP BY / HAVING**

7. Số nhân viên hiện tại của mỗi phòng, giảm dần.
8. Lương trung bình hiện tại theo chức danh, chỉ lấy chức danh trên 60.000.
9. Số người được tuyển theo từng năm.
10. Phòng có trên 20.000 nhân viên hiện tại.
11. Tỷ lệ nam, nữ hiện tại ở mỗi phòng.

**Subquery**

12. Nhân viên có lương hiện tại cao hơn mức trung bình toàn công ty.
13. Nhân viên có lương hiện tại cao hơn mức trung bình của phòng mình.
14. Nhân viên chưa từng đổi chức danh.
15. Phòng có lương trung bình hiện tại cao nhất.

**Window function**

16. Ba người lương cao nhất hiện tại ở mỗi phòng, xử lý được trường hợp bằng lương.
17. Mức tăng lương của từng nhân viên so với lần trước.
18. Tổng số người được tuyển lũy kế theo năm.
19. Chia nhân viên hiện tại thành 4 nhóm bằng nhau theo lương.
20. Chênh lệch giữa lương mỗi người và lương cao nhất của phòng họ.

### 3. Chuyển phòng ban bằng JdbcTemplate

Viết một API nhận mã nhân viên, phòng mới, ngày hiệu lực và lý do. Trong **một transaction**:

- kết thúc bản ghi phòng ban hiện tại;
- tạo bản ghi ở phòng mới;
- ghi vào `department_transfers`.

Trả lỗi rõ ràng khi: nhân viên không tồn tại, đã nghỉ việc, phòng mới không tồn tại, phòng mới trùng phòng cũ, hoặc ngày hiệu lực không hợp lệ.

## Output cần đạt

- `docs/notes/03/`: file DDL và file 20 query, mỗi query ghi số dòng trả về.
- API chuyển phòng ban.
- Bằng chứng rollback: trạng thái dữ liệu trước và sau một lần chuyển bị lỗi giữa chừng.

## Checklist tự kiểm tra

- [ ] Hai bảng mới từ chối dữ liệu sai ở mức database, không chỉ ở mức code.
- [ ] Query về "hiện tại" không tính bản ghi đã hết hiệu lực.
- [ ] Số liệu của query 7 cộng lại khớp với số nhân viên đang làm việc.
- [ ] Query 16 cho kết quả đúng khi có hai người bằng lương.
- [ ] Gây lỗi ở bước cuối: hai bước trước không để lại thay đổi nào.
- [ ] Sau khi chuyển, nhân viên có đúng một phòng ban hiện tại.
- [ ] Thử chuyển một người quay lại phòng họ từng làm; bạn giải thích được kết quả và cách API xử lý.
- [ ] Không ghép chuỗi giá trị người dùng nhập vào câu SQL.
- [ ] Mọi câu SQL đều chạy được với tài khoản `order_hub`, không cần `root`.

## Thông tin kết nối

| Mục | Giá trị |
|---|---|
| MySQL | `localhost:3307` |
| Database | `employees` |
| Tài khoản | `order_hub` / `order_hub` |

- Mở dòng lệnh MySQL: `docker compose exec mysql mysql -uorder_hub -porder_hub employees`
- App đang trỏ vào database `order_hub`. Cả hai database nằm trên cùng server và cùng tài khoản.
- Muốn làm lại từ dữ liệu gốc: chạy script nạp với `-Force`. Mọi bảng bạn tạo trong `employees` sẽ mất.

## Repo tham khảo

- [datacharmer/test_db](https://github.com/datacharmer/test_db)
