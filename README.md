# CarRentalSystem - Hướng dẫn cài đặt và chạy dự án

Dự án hệ thống thuê xe xây dựng bằng **Spring Boot (3.2.5)**, **Java 21**, **MySQL**, và **JSP**.

## 1. Yêu cầu môi trường

* **Java JDK 21** (hoặc tương thích) và đã cấu hình biến môi trường `JAVA_HOME`
* **MySQL Server** đang chạy (mặc định cổng `3306`)

## 2. Cấu hình tên database và mật khẩu MySQL

Mở file cấu hình ứng dụng`src/main/resources/application.properties`và cập nhật thông tin MySQL của máy bạn:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/car_rental_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=Asia/Ho_Chi_Minh&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```
## 3. Khởi tạo database 
Mở file sql trong`src/main/resources/schema-and-seed.sql` copy và chạy trong MySQL

## 4. Khởi chạy dự án
Chạy lệnh `mvn spring-boot:run`
Sau đó mở vào url: http://localhost:8080/
