<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="managerMode" value="${sessionScope.isAdmin == true}"/>
<c:set var="prefix" value="${managerMode ? '/admin' : ''}"/>
<c:set var="token"><input type="hidden" name="csrf" value="${sessionScope.csrf}"></c:set>
<html><head><title>Quản lý quỹ lớp</title></head><body>
<section class="hero"><div><div class="eyebrow">Sổ thu chi của lớp</div>
<h1>Quỹ lớp trong<br>tầm tay bạn</h1>
<p>Ghi lại từng khoản thu chi, đính kèm minh chứng và theo dõi kết quả duyệt của ban cán sự.</p>
<div class="actions"><a class="btn" href="${ctx}/login">Đăng nhập →</a>
<a class="btn outline" href="${ctx}/register">Tạo tài khoản</a></div></div>
<img src="${ctx}/assets/book.svg" alt="Sổ thu chi, bút và phiếu xác nhận"></section>
<div class="grid"><section class="box"><h2>01 · Ghi nhận</h2><p>Chọn danh mục, điền số tiền và ngày thực hiện.</p></section>
<section class="box"><h2>02 · Đối chiếu</h2><p>Gửi ảnh kèm nhiệm vụ để ban cán sự kiểm tra.</p></section>
<section class="box"><h2>03 · Theo dõi</h2><p>Tra cứu khoản đã duyệt và khoản cần bổ sung.</p></section></div>
</body></html>
