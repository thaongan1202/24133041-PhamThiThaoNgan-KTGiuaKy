<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="managerMode" value="${sessionScope.isAdmin == true}"/>
<c:set var="prefix" value="${managerMode ? '/admin' : ''}"/>
<c:set var="token"><input type="hidden" name="csrf" value="${sessionScope.csrf}"></c:set>
<!doctype html><html lang="vi"><head>
<meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title><sitemesh:write property="title"/> · Sổ Quỹ</title>
<link rel="stylesheet" href="${ctx}/assets/main.css">
<link rel="icon" href="${ctx}/assets/wallet.svg">
<script defer src="${ctx}/assets/main.js"></script>
<sitemesh:write property="head"/>
</head><body class="admin">
<%@ include file="header.jspf" %>
<main>
<div class="tabs"><b>Quản trị</b>
<a class="${fn:startsWith(route,'/admin/projects')?'selected':''}" href="${ctx}/admin/projects">Nhiệm vụ</a>
<a class="${fn:startsWith(route,'/admin/categories')?'selected':''}" href="${ctx}/admin/categories">Danh mục</a>
<a class="${route=='/admin/campaigns'?'selected':''}" href="${ctx}/admin/campaigns">Đợt quỹ</a></div>
<%@ include file="notice.jspf" %>
<sitemesh:write property="body"/>
</main>
<footer><div><b>Phạm Thị Thảo Ngân</b><span>MSSV 24133041</span><span>Đề 03</span></div></footer>
</body></html>
