# Sổ Quỹ • Quản lý quỹ lớp theo mốc

**Phạm Thị Thảo Ngân · 24133041 · Đề 03**  
Lập Trình Web · HK1 2026–2027 · 17/12/2026

## Chạy bằng Terminal

Yêu cầu JDK 17 trở lên và Maven. Mở Terminal tại thư mục quylop03 chứa pom.xml, sau đó chạy lần lượt

```bash
mvn clean verify
java -jar target/quylop03.war
```

Đợi dòng Started QuyLopApplication_24133041. Mở http://127.0.0.1:18095/ và giữ cửa sổ Terminal mở. Khi cần dừng, nhấn Ctrl+C trong cửa sổ đang chạy. Bản đã build có thể chạy lại bằng lệnh java phía trên. Sau khi sửa source, dừng ứng dụng rồi build lại. Có thể đổi cổng bằng tham số --server.port=18095.

Đã thử trên macOS arm64, JDK 21.0.8, Maven 3.8.7. Spring Boot 3.5.16 đóng gói WAR thực thi với Tomcat nhúng 10.1.55 và Jasper. Spring MVC, Spring Data JPA, Hibernate 6.6.53.Final, H2 2.3.232, JSP, JSTL 3, SiteMesh 3.2.2 và BCrypt. Không cần IDE, Tomcat ngoài, Docker hay dịch vụ cơ sở dữ liệu riêng.

| Tài khoản mẫu | Mật khẩu | Vai trò |
|---|---|---|
| ngan | QuyLop03! | Thành viên có 18 nhiệm vụ |
| minhanh | QuyLop03! | Thành viên khác, có 6 nhiệm vụ |
| admin | QuyLop03! | Quản trị nhiệm vụ và danh mục |

Chỉ dùng các tài khoản mẫu để thử trên máy cục bộ. Đăng ký mới tạo tài khoản thành viên với Dashboard ban đầu rỗng. Người đăng ký không thể chọn vai trò. Tên đăng nhập và email không được trùng.

## Tổ chức mã nguồn

- src/main/java/vn/quylop/controller nhận request, trả Model và tên JSP. SessionInterceptor kiểm tra phiên, vai trò và token cho POST.
- service kiểm tra nghiệp vụ, giới hạn truy cập và thực hiện giao dịch. dto chứa dữ liệu biểu mẫu và tổng hợp.
- repository truy vấn JPA. entity ánh xạ năm bảng.
- src/main/webapp/WEB-INF/views chứa JSP. sitemesh3.xml chọn bố cục user.jsp và admin.jsp trong decorators. Cả hai dùng chung thanh điều hướng, hiển thị tên tài khoản để vào hồ sơ.
- src/main/resources/static/assets chứa CSS, JavaScript và SVG cục bộ. Tệp application.properties cấu hình cổng, H2 và ảnh.
- src/test chứa các kiểm thử JUnit. Test chạy bằng H2 trong bộ nhớ và lưu ảnh vào target/test-proofs.

## Thiết kế dữ liệu

Spring Boot tự chạy src/main/resources/schema.sql khi khởi động. Các lệnh CREATE IF NOT EXISTS giữ nguyên dữ liệu đang có. Khi bảng tài khoản trống, DemoData tạo tài khoản, 12 danh mục và 24 nhiệm vụ có phiếu minh họa. Đặt --fund.seed=false nếu cần tắt dữ liệu mẫu. Cơ sở dữ liệu H2 lưu tại ./data/quylop03.mv.db, tính từ nơi chạy lệnh java. Luôn chạy từ cùng thư mục để dùng lại dữ liệu. Không đưa thư mục data lên nơi công khai.

- member_account lưu họ tên, email, tên đăng nhập, mật khẩu băm BCrypt và quyền quản trị.
- category có mã duy nhất, tên, mô tả, người đề xuất, trạng thái và lý do. Chỉ danh mục đã duyệt được chọn khi khai báo nhiệm vụ. Không xóa danh mục còn nhiệm vụ.
- project là một nhiệm vụ thu hoặc chi. Mỗi dòng thuộc một thành viên và một danh mục, kèm mã duy nhất, tên, số tiền nguyên VND, ngày thực hiện, nội dung, tên tệp ảnh, kết quả duyệt, người xử lý, thời gian và lý do. Các trường version hỗ trợ tránh ghi đè khi có cập nhật đồng thời.

## Đợt quỹ và mốc sử dụng

Đăng nhập ngan, mở /campaigns để xem tổng cộng của lớp. Quản trị viên dùng /admin/campaigns để mở đợt mới với hai ngưỡng thu lũy kế. Các trang tiến độ chỉ hiển thị số liệu chung và số người khai thu khác nhau. Ảnh và nhiệm vụ cá nhân vẫn được kiểm tra quyền.

- fund_campaign lưu tên, thời gian, người mở đợt (organizer_id liên kết member_account). Một đợt có nhiều nhiệm vụ, mỗi project có tối đa một campaign_id. Nhiệm vụ sinh hoạt chung để trống liên kết này.
- fund_milestone liên kết với fund_campaign theo quan hệ nhiều – một. Mỗi mốc có ngưỡng tiền nguyên dương và kế hoạch sử dụng. Cùng một đợt không được trùng ngưỡng. Mốc cuối là mục tiêu chung, do đó không lưu mục tiêu lần thứ hai.
- Category trả lời câu hỏi khoản này thuộc loại chi phí nào. Đợt quỹ xác định mục tiêu và thời gian của hoạt động. Một danh mục có thể xuất hiện trong nhiều đợt.
- Tổng thu đã duyệt chia cho ngưỡng cao nhất cho ra tiến độ, làm tròn xuống theo phần trăm và tối đa 100%. Mốc kế tiếp là ngưỡng nhỏ nhất lớn hơn tổng thu. Số dư bằng tổng thu trừ tổng chi. Có thể đạt mốc huy động nhưng số dư thấp hơn ngưỡng sau khi chi.
- CampaignRepository tổng hợp ngay trên các nhiệm vụ đã duyệt, không lưu thêm cột tổng hoặc trạng thái mốc. Khi sửa, xóa hoặc duyệt lại, tải lại trang để xem kết quả tính mới. Ngày thực hiện phải thuộc đợt đã chọn, kể cả hai ngày biên. Dashboard cá nhân lọc đồng thời theo đợt và khoảng ngày.

### Minh họa với dữ liệu ban đầu

| Đợt | Tổng thu đã duyệt | Mục tiêu | Tiến độ |
|---|---:|---:|---:|
| Tủ sách chuyền tay | 600.000 | 600.000 | 100% |
| Góc học đêm | 400.000 | 450.000 | 88% |
| Sân chơi cuối kỳ | 200.000 | 500.000 | 40% |

Mở Sân chơi cuối kỳ và chọn Khai báo. Dùng ngày 15/12/2026, loại Thu, số tiền 50000, chọn Thể thao, mã MOC-50 và đính kèm một ảnh thử. Dùng tài khoản admin xét duyệt. Trước khi duyệt, quỹ còn thiếu 50.000 đồng để mua cầu và lưới tập. Sau khi duyệt, tiến độ tăng lên 50% và quỹ còn thiếu 250.000 đồng cho mốc thuê sân. Hãy làm sau phần kiểm tra số liệu gốc.

## Chạy thử theo đề

1. Mở /, /products, /register và /login. Sản phẩm hiển thị các danh mục quỹ, thành viên có thể gửi đề xuất mới. Bấm tên tài khoản để xem Profile. Dùng POST để đăng xuất.
2. Đăng nhập ngan. Dashboard ở /dashboard hiển thị riêng nhiệm vụ của người đăng nhập. Chỉ nhiệm vụ đã duyệt được tính vào tổng thu, tổng chi và chênh lệch. Khoản chờ duyệt hoặc bị từ chối được đếm riêng. Chênh lệch cá nhân bằng thu trừ chi trong khoảng lọc, không phải số dư cả lớp.
3. Thử /dashboard?start=2026-01-01&end=2026-03-31. Cả hai mốc được tính theo ngày thực hiện. Có thể để trống một hoặc hai mốc. Dữ liệu gốc của ngan có 4 nhiệm vụ trong quý I.
4. Bấm Xem hoặc mở /projects/24. Vào /projects/new để khai báo khoản mới, chọn ảnh JPEG hoặc PNG tối đa 5 MB và 16 triệu điểm ảnh. Ứng dụng đọc và ghi lại ảnh PNG với tên UUID vào ./data/uploads. Cột proof lưu tên tệp. Đường dẫn /proof/{id} chỉ phục vụ chủ nhiệm vụ hoặc admin. Các phiếu có sẵn chỉ là hình minh họa phục vụ học tập.
5. Đăng nhập admin để vào /admin/projects và /admin/categories. Tìm theo tên hoặc mã, lọc trạng thái, phân trang 10 dòng. Chọn Xét duyệt để xem và duyệt hoặc từ chối có lý do. Admin có quyền thêm, xem, sửa, xóa cả hai loại bản ghi. Danh mục do admin tạo được dùng ngay. Đề xuất của thành viên chờ duyệt. Sau khi sửa nhiệm vụ, trạng thái trở về chờ duyệt để tính lại tổng sau khi được kiểm tra. Thành viên không tự sửa nhiệm vụ đã duyệt.
6. Dữ liệu mẫu có các mã QL-26-024, QL-26-023, DM-20 và DM-21 ở trạng thái chờ duyệt. Dùng hai bản ghi khác nhau nếu muốn thử cả duyệt và từ chối liên tiếp. Có thể dùng hai cửa sổ trình duyệt tách biệt phiên cho User và Admin.
