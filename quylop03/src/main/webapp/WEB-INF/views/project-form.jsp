<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="managerMode" value="${sessionScope.isAdmin == true}"/>
<c:set var="prefix" value="${managerMode ? '/admin' : ''}"/>
<c:set var="token"><input type="hidden" name="csrf" value="${sessionScope.csrf}"></c:set>
<c:set var="title" value="${empty task?'Khai báo nhiệm vụ':'Sửa nhiệm vụ'}"/>
<c:set var="cat" value="${empty error ? task.category.id : param.categoryId}"/>
<html><head><title>${title}</title></head><body>
<div class="box editor">
<a href="${ctx}/" class="back">← Về danh sách</a>
<h1>${title}</h1>
<form method="post" enctype="multipart/form-data">${token}
<c:if test="${managerMode and empty task}">
<label>Thành viên<select name="ownerId" required>
<c:forEach var="member" items="${members}"><option value="${member.id}"><c:out value="${member.fullName}"/> (${member.username})</option></c:forEach>
</select></label>
</c:if>
<div class="pair">
<label>Mã nhiệm vụ<input name="code" required maxlength="25" pattern="[A-Za-z0-9_\-]{2,25}" placeholder="Ví dụ QL-2026-01" value="${fn:escapeXml(empty error?task.code:param.code)}"></label>
<label>Tên nhiệm vụ<input name="name" required maxlength="150" value="${fn:escapeXml(empty error?task.name:param.name)}"></label>
<label>Danh mục<select name="categoryId" required><option value="">Chọn danh mục</option>
<c:forEach var="c" items="${categories}">
<option value="${c.id}" ${not empty cat and c.id.toString()==cat.toString()?'selected':''}><c:out value="${c.name}"/></option>
</c:forEach></select></label>
<label>Ngày thực hiện<input type="date" name="eventDate" required value="${fn:escapeXml(empty error?(empty task?today:task.eventDate):param.eventDate)}"></label>
<label>Loại khoản<select name="direction"><option value="THU">Thu</option><option value="CHI" ${(empty error?task.direction:param.direction)=='CHI'?'selected':''}>Chi</option></select></label>
<label>Số tiền (đồng)<input name="amount" type="number" min="1" max="999999999999" required value="${fn:escapeXml(empty error?task.amount:param.amount)}"></label>
</div>
<c:set var="roundId" value="${not empty error or empty task ? param.campaignId : task.campaign.id}"/>
<label>Đợt quỹ<select name="campaignId">
<option value="">Sinh hoạt chung · ngoài đợt</option>
<c:forEach items="${campaigns}" var="c">
<option value="${c.id}" ${c.id.toString()==roundId.toString()?'selected':''}><c:out value="${c.title}"/> · ${c.startsOn} → ${c.endsOn}</option>
</c:forEach></select></label>
<label>Nội dung<textarea name="description" rows="2" maxlength="800"><c:out value="${empty error?task.description:param.description}"/></textarea></label>
<label class="upload">Ảnh minh chứng · JPG hoặc PNG, tối đa 5 MB
<input name="proof" type="file" accept="image/jpeg,image/png" ${empty task?'required':''}></label>
<c:if test="${not empty task}"><small>Để trống để giữ ảnh cũ. Sau khi lưu, nhiệm vụ sẽ được xét duyệt lại.</small></c:if>
<img id="preview" alt="Xem trước ảnh" hidden>
<div class="actions"><button>Lưu nhiệm vụ</button><a class="btn outline" href="${ctx}/">Hủy</a></div>
</form></div></body></html>
