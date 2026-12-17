<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="managerMode" value="${sessionScope.isAdmin == true}"/>
<c:set var="prefix" value="${managerMode ? '/admin' : ''}"/>
<c:set var="token"><input type="hidden" name="csrf" value="${sessionScope.csrf}"></c:set>
<html><head><title>Hồ sơ cá nhân</title></head><body>
<div class="box narrow"><div class="eyebrow">Hồ sơ cá nhân</div>
<h1><c:out value="${account.fullName}"/></h1>
<dl><dt>Tài khoản</dt><dd><c:out value="${account.username}"/></dd>
<dt>Email</dt><dd><c:out value="${account.email}"/></dd>
<dt>Vai trò</dt><dd>${managerMode?'Quản trị viên':'Thành viên'}</dd></dl>
<a href="${ctx}/">← Về trang chủ</a></div></body></html>
