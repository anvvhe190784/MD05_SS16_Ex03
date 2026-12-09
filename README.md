# MD05_SS16_Ex03 — Ghi Log định dạng JSON với LogstashEncoder

## 1. Mục tiêu & Giải pháp
Chuyển toàn bộ log từ plaintext sang định dạng JSON một dòng (JSON Lines) để tích hợp ELK Stack / Filebeat:
- Thêm thư viện `net.logstash.logback:logstash-logback-encoder:8.1` vào [`build.gradle`](./build.gradle).
- Thay `<encoder>` dạng pattern bằng `<encoder class="net.logstash.logback.encoder.LogstashEncoder" />` trong [`src/main/resources/logback-spring.xml`](./src/main/resources/logback-spring.xml).
- Tạo [`ErrorLogController`](./src/main/java/com/example/ss16ex03/ErrorLogController.java) (`GET /api/test-error`) và [`GlobalExceptionHandler`](./src/main/java/com/example/ss16ex03/GlobalExceptionHandler.java) để ghi nhận Exception vào trường `stack_trace` trên cùng một JSON object.

## 2. Hướng dẫn chạy & Kiểm thử
```bash
# Chạy test (parse toàn bộ dòng log bằng Jackson ObjectMapper và kiểm tra stack_trace)
./gradlew test

# Chạy ứng dụng
./gradlew bootRun

# Kích hoạt lỗi mẫu
curl -i http://localhost:8080/api/test-error
```

## 3. Kết quả kiểm chứng thực tế
Mỗi bản ghi log (kể cả Exception nhiều dòng) đều được đóng gói trên **1 dòng JSON duy nhất** với trường `stack_trace`:

```json
{"@timestamp":"2026-12-09T09:40:28.0852005+07:00","@version":"1","message":"Handling /api/test-error request","logger_name":"com.example.ss16ex03.ErrorLogController","thread_name":"Test worker","level":"INFO","level_value":20000}
{"@timestamp":"2026-12-09T09:40:28.0882271+07:00","@version":"1","message":"Unhandled exception occurred","logger_name":"com.example.ss16ex03.GlobalExceptionHandler","thread_name":"Test worker","level":"ERROR","level_value":40000,"stack_trace":"java.lang.IllegalStateException: Simulated payment gateway timeout\r\n\tat com.example.ss16ex03.ErrorLogController.testError(ErrorLogController.java:19)..."}
```
