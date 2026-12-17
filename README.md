# Sổ Quỹ · Quản lý quỹ lớp theo mốc

**Phạm Thị Thảo Ngân · MSSV 24133041 · Đề 03**  
Lập trình Web · Học kỳ 1 năm học 2026–2027

Thành viên khai báo khoản thu chi, đính kèm ảnh minh chứng và theo dõi kết quả xét duyệt. Quản trị viên quản lý nhiệm vụ, danh mục và các đợt quỹ. Mỗi đợt có hai mốc huy động. Trang tiến độ tính theo tổng thu đã duyệt và hiển thị riêng số dư sau chi.

## Chạy trên máy cá nhân

Cài JDK 17 trở lên và Maven. Từ thư mục gốc của kho mã nguồn, chạy lần lượt

```bash
cd quylop03
mvn clean verify
java -jar target/quylop03.war
```

Trên macOS có thể chạy `bash CHAY_WEB.command` từ thư mục gốc. Mở [Sổ Quỹ trên máy](http://127.0.0.1:18095/). Lần chạy đầu, ứng dụng tự khởi tạo cơ sở dữ liệu H2 và dữ liệu minh họa. Xem [hướng dẫn chi tiết và tài khoản thử](quylop03/README.md).

## Tài liệu và bài nộp

- [Cấu trúc năm bảng](quylop03/src/main/resources/schema.sql)
- [Kiểm thử nghiệp vụ](quylop03/src/test/java/vn/quylop/FundTest_24133041.java)
- [Báo cáo Word](SUBMISSION/24133041.docx)
- [Mã nguồn đóng gói](SUBMISSION/24133041_03.zip)
