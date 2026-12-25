# Hướng dẫn làm trên GitHub & cấu trúc code — Kavel Motion 0.3.5

## 1. Đưa mã nguồn lên GitHub và build APK
1. Giải nén file `kavel_motion_0_3_5.zip` ra một thư mục trên máy tính.
2. Tạo một repository mới trên GitHub (ví dụ `kavel-motion-0.3.5`), chọn nhánh chính là `main`.
3. Upload toàn bộ thư mục bên trong `kavel_motion_0_3_5/` lên nhánh `main` (đảm bảo giữ nguyên thư mục `.github/workflows/apk.yml`, `gradle/wrapper/gradle-wrapper.properties`, `app/` và `build.gradle`).
4. Vào tab **Actions** trên GitHub -> chọn workflow **Build Kavel Motion 0.3.5 APK** -> chờ chạy xong dấu tích xanh.
5. Kéo xuống mục **Artifacts** -> tải `KavelMotion-0.3.5-debug-apk` -> giải nén lấy file `app-debug.apk` cài lên điện thoại hoặc trình giả lập Android.

## 2. Lưu ý quan trọng khi sửa hoặc ghép code
* Workflow dùng `gradle wrapper --gradle-version 8.9 --distribution-type all` nếu chưa có `gradlew`, và chạy `./gradlew assembleDebug --stacktrace` trên `ubuntu-latest` với JDK 17.
* Màn hình chính (`MainActivity`) có nút **3 gạch** mở ngăn kéo **Cài đặt** (`SettingsActivity`), nút **Tạo Dự Án**, và **Danh Sách Dự Án** (hiển thị *"Hiện Tại bạn chưa có dự án nào"* khi trống, hoặc danh sách có ảnh thumbnail 1:1 bên trái, tên dự án, và nút **3 chấm** với *Coppy Dự Án*, *Xoá Dự Án*, *Xuất Dự Án*, *Đổi tên dự án*).
* Màn hình dựng (`EditorActivity`) khởi tạo **trống**, thêm lớp qua **Media / Overlay / Text**, kéo tay cầm 2 đầu trên Timeline để đổi thời lượng, dùng **Keyframe + Skill tứ giác dọc**, **Giật / Chớp CapCut**, kho **>100 hiệu ứng** (`EffectsCatalog`), và xuất từ **360p đến 4K**, **5–60 FPS**.
