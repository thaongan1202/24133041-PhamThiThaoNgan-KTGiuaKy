<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="managerMode" value="${sessionScope.isAdmin == true}"/>
<c:set var="prefix" value="${managerMode ? '/admin' : ''}"/>
<c:set var="token"><input type="hidden" name="csrf" value="${sessionScope.csrf}"></c:set>
<html><head><title>Chi tiết nhiệm vụ</title></head><body>
<a class="back" href="${ctx}/">← Về danh sách</a>
<div class="heading"><div><div class="eyebrow"><c:out value="${task.code}"/></div>
<h1><c:out value="${task.name}"/></h1></div>
<c:if test="${managerMode or task.status!='APPROVED'}"><a class="btn outline" href="${ctx}${prefix}/projects/${task.id}/edit">Sửa nhiệm vụ</a></c:if>
</div>
<div class="split"><section class="box">
<div class="bar"><h2 class="${task.direction}">${task.direction=='THU'?'Thu':'Chi'} · <fmt:formatNumber value="${task.amount}"/> ₫</h2>
<c:set var="state" value="${task.status}"/><%@ include file="status.jspf" %></div>
<dl><dt>Thành viên</dt><dd><c:out value="${task.owner.fullName}"/></dd>
<dt>Ngày thực hiện</dt><dd>${task.eventDate}</dd>
<dt>Đợt quỹ</dt><dd><c:out value="${task.campaign.title}" default="Sinh hoạt chung"/></dd>
<dt>Danh mục</dt><dd><c:out value="${task.category.name}"/></dd>
<c:if test="${not empty task.reviewer}"><dt>Người xử lý</dt><dd><c:out value="${task.reviewer.fullName}"/></dd>
<dt>Thời điểm</dt><dd>${fn:replace(fn:substring(task.reviewedAt,0,16),'T',' ')}</dd></c:if>
</dl>
<h3>Nội dung</h3><p class="desc"><c:out value="${task.description}"/></p>
<c:choose><c:when test="${managerMode}">
<c:set var="entry" value="${task}"/><c:set var="kind" value="projects"/><%@ include file="review.jspf" %>
</c:when><c:when test="${state=='REJECTED'}"><p class="message bad">Lý do từ chối · <c:out value="${task.reason}"/></p></c:when></c:choose>
</section><section class="box">
<div class="bar"><h2>Ảnh minh chứng</h2><a href="${ctx}/proof/${task.id}" target="_blank" rel="noopener">Mở ảnh ↗</a></div>
<img class="proof" alt="Minh chứng của nhiệm vụ" src="${ctx}/proof/${task.id}">
</section></div></body></html>
