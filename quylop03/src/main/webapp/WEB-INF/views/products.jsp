<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="managerMode" value="${sessionScope.isAdmin == true}"/>
<c:set var="prefix" value="${managerMode ? '/admin' : ''}"/>
<c:set var="token"><input type="hidden" name="csrf" value="${sessionScope.csrf}"></c:set>
<html><head><title>Sản phẩm</title></head><body>
<div class="heading"><div><div class="eyebrow">Sản phẩm</div><h1>Danh mục quỹ lớp</h1></div>
<c:if test="${not empty account and not managerMode}"><a class="btn" href="#propose">＋ Đề xuất danh mục</a></c:if></div>
<div class="grid"><c:forEach items="${categories}" var="c">
<section class="box"><div class="eyebrow"><c:out value="${c.code}"/></div>
<h2><c:out value="${c.name}"/></h2><p><c:out value="${c.description}"/></p></section>
</c:forEach></div>
<c:if test="${not empty account and not managerMode}">
<div class="split" id="propose"><section class="box"><h2>Đề xuất danh mục</h2>
<form method="post" action="${ctx}/categories/propose"><%@ include file="category-fields.jspf" %><button>Gửi đề xuất</button></form></section>
<section class="box"><h2>Đề xuất của tôi</h2><c:if test="${empty proposals}"><p>Chưa có đề xuất.</p></c:if>
<c:forEach items="${proposals}" var="proposal">
<div class="bar"><b><c:out value="${proposal.name}"/></b>
<c:set var="state" value="${proposal.status}"/><%@ include file="status.jspf" %></div>
<p><c:out value="${proposal.reason}"/></p>
</c:forEach></section></div></c:if></body></html>
