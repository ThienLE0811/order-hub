# order-hub

Khung dự án đặt hàng để tự học backend theo 13 bài trong [docs/](docs/).
Hạ tầng đã sẵn sàng; phần nghiệp vụ để trống cho bạn tự viết.

**Yêu cầu:** JDK 21, Docker đang chạy, Git.

## Chạy lần đầu (Windows PowerShell)

```powershell
java -version                 # phải là 21, xem mục "Chọn JDK 21" nếu không phải
docker compose up -d --wait   # bật MySQL
.\mvnw.cmd spring-boot:run    # chạy app, Ctrl+C để dừng
```

macOS / Linux: thay `.\mvnw.cmd` bằng `./mvnw`.

Kiểm tra: <http://localhost:8080/actuator/health> trả `"status":"UP"`, <http://localhost:8080/swagger-ui.html> mở được (chưa có API nào).

Chạy test: `.\mvnw.cmd test`. Test tự bật một MySQL riêng bằng Testcontainers, chỉ cần Docker đang chạy.

### Chọn JDK 21

`mvnw` dùng JDK ở `JAVA_HOME`. Đổi cho cửa sổ PowerShell hiện tại (sửa đường dẫn theo máy bạn):

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
```

Trong IntelliJ: File > Project Structure > Project SDK, và Settings > Build Tools > Maven > Runner > JRE.

## Cấu hình

Mọi giá trị đều có mặc định nên không bắt buộc tạo `.env`. Khi muốn đổi port hoặc mật khẩu:

```powershell
Copy-Item .env.example .env
```

App và docker compose cùng đọc file `.env` ở thư mục gốc. Mật khẩu MySQL, RabbitMQ và Grafana chỉ có tác dụng khi volume được tạo lần đầu; muốn đổi sau đó thì phải xóa dữ liệu.

## Bật service theo bài học

| Lệnh | Bật thêm | Dùng ở bài |
|---|---|---|
| `docker compose up -d --wait` | MySQL | tất cả |
| `docker compose --profile security up -d --wait` | WebGoat | 06 |
| `docker compose --profile cache up -d --wait` | Redis | 07, 09 |
| `docker compose --profile mq up -d --wait` | RabbitMQ, Mailpit | 08 |
| `docker compose --profile kafka up -d --wait` | Kafka, Kafka UI | 12 |
| `docker compose --profile monitor up -d --wait` | Prometheus, Grafana | 11 |

Có thể ghép: `docker compose --profile cache --profile mq up -d --wait`. Chỉ bật profile đang cần để đỡ tốn RAM.

## Dừng và xóa dữ liệu

| Việc | Lệnh |
|---|---|
| Xem trạng thái | `docker compose --profile "*" ps` |
| Xem log | `docker compose logs -f mysql` |
| Dừng tất cả, giữ dữ liệu | `docker compose --profile "*" down` |
| Dừng riêng vài service | `docker compose stop rabbitmq mailpit` |
| **Xóa toàn bộ dữ liệu**, gồm cả DB employees | `docker compose --profile "*" down -v` |

## DB mẫu employees

```powershell
powershell -ExecutionPolicy Bypass -File scripts\load-employees.ps1
```

macOS / Linux / Git Bash: `bash scripts/load-employees.sh`.

Script tải [datacharmer/test_db](https://github.com/datacharmer/test_db) và nạp vào database `employees`; cần Internet và mất vài phút. Nếu database đã có, script sẽ dừng. Thêm `-Force` (hoặc `--force` với bản bash) để **xóa mọi thứ trong `employees`** rồi nạp lại.

## Port và tài khoản

Tất cả chỉ mở trên máy bạn (`127.0.0.1`). Đây là tài khoản giả, không dùng ở nơi khác.

| Service | Địa chỉ | Tài khoản / mật khẩu |
|---|---|---|
| App | <http://localhost:8080> | |
| Swagger UI | <http://localhost:8080/swagger-ui.html> | |
| MySQL | `localhost:3307`, database `order_hub`, `employees` | `order_hub` / `order_hub`, quản trị: `root` / `root` |
| WebGoat | <http://localhost:8081/WebGoat> | tự đăng ký |
| WebWolf | <http://localhost:8082/WebWolf> | dùng tài khoản WebGoat |
| Redis | `localhost:6379` | không mật khẩu |
| RabbitMQ | `localhost:5672` | `order_hub` / `order_hub` |
| RabbitMQ UI | <http://localhost:15672> | `order_hub` / `order_hub` |
| Mailpit SMTP | `localhost:1025` | không mật khẩu |
| Mailpit UI | <http://localhost:8025> | |
| Kafka | `localhost:9094` | không mật khẩu |
| Kafka UI | <http://localhost:8086> | |
| Prometheus | <http://localhost:9091> | |
| Grafana | <http://localhost:3001> | `admin` / `admin` |

Từ **container khác** trong cùng compose, dùng tên service và port gốc: `mysql:3306`, `redis:6379`, `rabbitmq:5672`, `mailpit:1025`, `kafka:9092`, `prometheus:9090`.

## Lộ trình

| Bài | Nội dung | Số ngày |
|---|---|---|
| [01](docs/01-rest-api-docker.md) | REST API & Docker | 4 |
| [02](docs/02-design-pattern.md) | Design Pattern | 4 |
| [03](docs/03-query.md) | Query | 4 |
| [04](docs/04-orm.md) | ORM | 3 |
| [05](docs/05-toi-uu-db.md) | Tối ưu DB | 5 |
| [06](docs/06-security.md) | Security | 5 |
| [07](docs/07-redis.md) | Redis | 4 |
| [08](docs/08-rabbitmq.md) | RabbitMQ | 5 |
| [09](docs/09-api-gateway.md) | API Gateway | 3 |
| [10](docs/10-load-balancer.md) | Load Balancer | 2 |
| [11](docs/11-high-availability.md) | High Availability | 4 |
| [12](docs/12-kafka.md) | Kafka | 4 |
| [13](docs/13-cicd-demo.md) | CI/CD & Demo | 2 |

Ghi chú và kết quả đo của bạn đặt trong `docs/notes/`.

Trước bài 01, hãy đưa khung này lên nhánh `main`. Windows không lưu quyền chạy của file, nên cần đánh dấu `mvnw` để nó chạy được trên Linux và GitHub Actions:

```powershell
git add .
git update-index --chmod=+x mvnw
git commit -m "Khung dự án order-hub"
git push -u origin main
```
