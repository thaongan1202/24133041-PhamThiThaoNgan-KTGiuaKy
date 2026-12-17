<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="managerMode" value="${sessionScope.isAdmin == true}"/>
<c:set var="prefix" value="${managerMode ? '/admin' : ''}"/>
<c:set var="token"><input type="hidden" name="csrf" value="${sessionScope.csrf}"></c:set>
<html><head><title>Thông báo</title></head><body><div class="box"><h1>Không thể thực hiện yêu cầu</h1><a href="${ctx}/">Về trang chủ</a></div></body></html>
