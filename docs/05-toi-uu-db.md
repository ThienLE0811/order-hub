# Bài 05. Tối ưu DB (5 ngày)

## Mục tiêu

- Đọc được `EXPLAIN` và chứng minh cải thiện bằng số đo.
- Hiểu isolation level, khóa và deadlock qua thí nghiệm.
- Giữ tồn kho đúng khi nhiều người đặt cùng lúc.
- Cấu hình HikariCP có căn cứ.

## Đề bài

### 1. Năm query chậm

Làm trên database `employees`. Với mỗi query: đo, đọc `EXPLAIN`, tối ưu, đo lại. Kết quả trả về phải giữ nguyên.

```sql
-- Q1
SELECT emp_no, first_name, last_name, hire_date
FROM employees
WHERE YEAR(hire_date) = 1990 AND MONTH(hire_date) = 6;

-- Q2
SELECT emp_no, first_name, last_name, hire_date
FROM employees
WHERE last_name = 'Facello'
ORDER BY hire_date DESC
LIMIT 20;

-- Q3
SELECT title, COUNT(*) AS total
FROM titles
WHERE to_date = '9999-01-01'
GROUP BY title;

-- Q4: trang thứ 50.001 của danh sách lương
SELECT emp_no, salary, from_date
FROM salaries
ORDER BY salary DESC, emp_no, from_date
LIMIT 20 OFFSET 1000000;

-- Q5
SELECT e.emp_no, e.first_name, e.last_name,
       (SELECT MAX(s.salary) FROM salaries s WHERE s.emp_no = e.emp_no) AS max_salary
FROM employees e
ORDER BY max_salary DESC
LIMIT 10;
```

Với Q4, được phép đổi cách client yêu cầu trang tiếp theo; ghi rõ bạn đánh đổi điều gì.

### 2. Isolation level

Mở hai phiên MySQL và tái hiện:

- cùng một câu `SELECT` trong một transaction cho hai kết quả khác nhau ở `READ COMMITTED`;
- kết quả của thí nghiệm đó khi chạy ở `REPEATABLE READ`;
- một trường hợp hai phiên cùng đọc rồi cùng ghi làm mất một lần cập nhật.

### 3. Deadlock

- Tạo một deadlock bằng hai phiên, đọc thông tin deadlock mà MySQL ghi lại.
- Tái hiện deadlock bằng hai đơn hàng đặt cùng lúc trong `order-hub`, rồi sửa để không còn xảy ra.

### 4. Không bán quá tồn kho

- Nhiều người đặt cùng một sản phẩm cùng lúc: tổng số lượng bán ra không vượt tồn kho, tồn kho không âm.
- Người đặt không thành công nhận lỗi 409, không phải 500.
- Viết test đồng thời chứng minh. Test này phải **thất bại** với code của bài 04 trước khi bạn sửa.

### 5. HikariCP

- Đo thời gian phản hồi khi 50 yêu cầu chạy đồng thời với pool 2, 10 và 50 kết nối.
- Tái hiện lỗi hết kết nối và ghi lại thông báo lỗi.
- Chọn cấu hình cho app và giải thích.

## Output cần đạt

- `docs/notes/05-query.md`: bảng 5 query gồm thời gian, số dòng phải quét, `EXPLAIN` trước và sau.
- `docs/notes/05-lock.md`: từng bước tái hiện isolation và deadlock, kèm cách sửa.
- Test đồng thời cho tồn kho.
- Bảng đo HikariCP và cấu hình đã chọn.

## Checklist tự kiểm tra

- [ ] Mỗi query đo ít nhất 3 lần, bỏ lần đầu.
- [ ] Mỗi index mới đều có query cần đến nó; bạn nêu được cái giá khi ghi dữ liệu.
- [ ] Kết quả trước và sau tối ưu giống nhau.
- [ ] Tồn kho 5, 20 người cùng đặt mỗi người 1: đúng 5 đơn thành công, tồn kho bằng 0.
- [ ] Hai đơn cùng chứa sản phẩm A và B nhưng ngược thứ tự, chạy lặp nhiều lần: không deadlock.
- [ ] Chạy test đồng thời 10 lần liên tiếp đều qua.
- [ ] Cách sửa vẫn đúng khi chạy nhiều instance app, không chỉ trong một JVM.
- [ ] Thay đổi schema của `order_hub` đi qua Flyway.
- [ ] Bạn giải thích được vì sao pool lớn hơn chưa chắc nhanh hơn.

## Thông tin kết nối

| Mục | Giá trị |
|---|---|
| MySQL | `localhost:3307`, database `employees` và `order_hub` |
| Tài khoản thường | `order_hub` / `order_hub` |
| Tài khoản quản trị | `root` / `root`, cần khi đọc trạng thái InnoDB |

Mở hai cửa sổ terminal, mỗi cửa sổ một phiên:

```powershell
docker compose exec mysql mysql -uroot -proot employees
```

## Repo tham khảo

- [datacharmer/test_db](https://github.com/datacharmer/test_db)
