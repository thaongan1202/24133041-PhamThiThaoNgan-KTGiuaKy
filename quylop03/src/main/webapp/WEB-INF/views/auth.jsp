<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="managerMode" value="${sessionScope.isAdmin == true}"/>
<c:set var="prefix" value="${managerMode ? '/admin' : ''}"/>
<c:set var="token"><input type="hidden" name="csrf" value="${sessionScope.csrf}"></c:set>
<c:set var="signup" value="${route=='/register'}"/>
<c:set var="title" value="${signup?'Đăng ký':'Đăng nhập'}"/>
<html><head><title>${title}</title></head><body>
<div class="box narrow"><div class="eyebrow">Tài khoản Sổ Quỹ</div><h1>${title}</h1>
<form method="post">${token}
<label>Tên đăng nhập<input name="username" autocomplete="username" maxlength="40" required value="${fn:escapeXml(param.username)}"></label>
<c:if test="${signup}">
<label>Họ và tên<input name="fullName" required maxlength="80" value="${fn:escapeXml(param.fullName)}"></label>
<label>Email<input type="email" name="email" required maxlength="150" value="${fn:escapeXml(param.email)}"></label>
</c:if>
<label>Mật khẩu<input type="password" name="password" required autocomplete="${signup?'new-password':'current-password'}" placeholder="${signup?'Ít nhất 8 ký tự':''}"></label>
<c:if test="${signup}"><label>Nhập lại mật khẩu<input name="confirm" type="password" autocomplete="new-password" required></label></c:if>
<button>${title}</button></form>
<p>${signup?'Đã có tài khoản?':'Chưa có tài khoản?'} <a href="${ctx}${signup?'/login':'/register'}">${signup?'Đăng nhập':'Đăng ký'}</a></p>
</div></body></html>
