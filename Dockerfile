# ===== GIAI ĐOẠN 1: BUILD - biến source code thành file .jar =====

# Dùng image có sẵn JDK 21 (có trình biên dịch), đặt tên giai đoạn này là "build"
FROM eclipse-temurin:21-jdk AS build

# Mọi lệnh bên dưới chạy trong thư mục /app của image (chưa có thì tự tạo)
WORKDIR /app

# Chép Maven Wrapper và pom.xml vào trước, chưa chép source code
COPY .mvn .mvn
COPY mvnw pom.xml ./

# Cấp quyền chạy cho mvnw, vì Windows không lưu quyền này
RUN chmod +x mvnw

# Tải thư viện về trước; lần build sau nếu pom.xml không đổi thì Docker dùng lại bước này
RUN ./mvnw -B -ntp dependency:go-offline

# Chép source code vào; để sau cùng vì đây là phần hay thay đổi nhất
COPY src src

# Đóng gói thành file .jar; bỏ qua test vì test cần Docker, mà trong lúc build không có
RUN ./mvnw -B -ntp package -DskipTests


# ===== GIAI ĐOẠN 2: CHẠY - image cuối cùng, chỉ chứa những gì cần để chạy =====

# Bắt đầu lại từ image nhỏ, chỉ có JRE (chạy được Java, không biên dịch được)
FROM eclipse-temurin:21-jre-alpine

# Thư mục làm việc trong image cuối
WORKDIR /app

# Tạo nhóm và tài khoản thường tên "app", để không chạy app bằng quyền root
RUN addgroup -S app && adduser -S app -G app

# Lấy file .jar từ giai đoạn "build" và đổi tên thành app.jar; source code không đi theo
COPY --from=build /app/target/*.jar app.jar

# Từ đây trở đi chạy bằng tài khoản "app"
USER app

# Ghi chú rằng app nghe ở port 8080; muốn truy cập từ máy vẫn phải mở port bằng -p hoặc compose
EXPOSE 8080

# Lệnh chạy khi bật container
ENTRYPOINT ["java", "-jar", "app.jar"]
