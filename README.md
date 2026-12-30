# Library-Management-App

## Cấu hình API key cho trợ lý AI

1. Mở (hoặc tạo) file `local.properties` ở thư mục gốc của project. File này đã nằm trong `.gitignore`, không commit lên GitHub.
2. Thêm một dòng: `GROQ_API_KEY=<key của bạn>`
3. Sync Gradle rồi chạy bản **debug**.

Key chỉ được đưa vào bản debug để chạy trên máy phát triển. Bản release không chứa key nên trợ lý AI sẽ báo chưa cấu hình. Không chia sẻ APK debug, vì key trong APK có thể bị trích xuất.

Muốn phát hành trợ lý AI cho người dùng, cần một backend/proxy giữ key ở phía máy chủ và app chỉ gọi tới backend đó.
