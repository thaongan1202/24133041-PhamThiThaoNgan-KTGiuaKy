<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="managerMode" value="${sessionScope.isAdmin == true}"/>
<c:set var="prefix" value="${managerMode ? '/admin' : ''}"/>
<c:set var="token"><input type="hidden" name="csrf" value="${sessionScope.csrf}"></c:set>
<html><head><title>Danh mục</title></head><body>
<section class="box editor">
<a class="back" href="${ctx}/admin/categories">← Danh sách danh mục</a>
<c:choose>
<c:when test="${empty item or fn:endsWith(route,'/edit')}">
<h1>${empty item?'Thêm danh mục':'Sửa danh mục'}</h1>
<form method="post"><%@ include file="category-fields.jspf" %><button>Lưu danh mục</button></form>
</c:when>
<c:otherwise>
<div class="eyebrow"><c:out value="${item.code}"/></div>
<div class="heading"><h1><c:out value="${item.name}"/></h1>
<c:set var="state" value="${item.status}"/><%@ include file="status.jspf" %></div>
<p>Người đề xuất · <c:out value="${item.proposer.fullName}"/></p><p><c:out value="${item.description}"/></p>
<a href="${ctx}/admin/categories/${item.id}/edit">Sửa danh mục</a>
<c:set var="entry" value="${item}"/><c:set var="kind" value="categories"/><%@ include file="review.jspf" %>
</c:otherwise></c:choose></section></body></html>
