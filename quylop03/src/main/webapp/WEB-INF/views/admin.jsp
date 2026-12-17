<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="managerMode" value="${sessionScope.isAdmin == true}"/>
<c:set var="prefix" value="${managerMode ? '/admin' : ''}"/>
<c:set var="token"><input type="hidden" name="csrf" value="${sessionScope.csrf}"></c:set>
<c:set var="title" value="${tasks?'Quản lý nhiệm vụ':'Quản lý danh mục'}"/>
<c:set var="path" value="${ctx}/admin/${kind}"/>
<html><head><title>${title}</title></head><body>
<div class="heading"><h1>${title} <small>(${results.totalElements})</small></h1>
<a class="btn" href="${path}/new">＋ Thêm mới</a></div>
<form class="box filters" method="get">
<label class="search">Tìm theo tên hoặc mã<input type="search" name="q" maxlength="150" placeholder="Nhập tên hoặc mã" value="${fn:escapeXml(param.q)}"></label>
<label>Trạng thái<select name="status">
<option value="">Tất cả</option>
<option value="PENDING" ${param.status=='PENDING'?'selected':''}>Chờ duyệt</option>
<option value="APPROVED" ${param.status=='APPROVED'?'selected':''}>Đã duyệt</option>
<option value="REJECTED" ${param.status=='REJECTED'?'selected':''}>Từ chối</option>
</select></label>
<button>Tìm kiếm</button><a class="clear" href="${path}">Bỏ lọc</a>
</form>
<div class="box sheet"><div class="scroll">
<table><thead><tr><th>STT</th><th>${tasks?'Nhiệm vụ':'Danh mục'}</th><th>Thành viên</th>
<c:if test="${tasks}"><th>Ngày</th><th>Số tiền</th></c:if>
<th>Trạng thái</th><th>Thao tác</th></tr></thead>
<tbody><c:forEach items="${results.content}" var="row" varStatus="loop">
<tr><td>${results.number*results.size+loop.count}</td>
<td><b><c:out value="${row.name}"/></b><small><c:out value="${row.code}"/></small></td>
<c:choose><c:when test="${tasks}">
<td><c:out value="${row.owner.fullName}"/></td><td>${row.eventDate}</td>
<td class="${row.direction}">${row.direction=='THU'?'+':'−'}<fmt:formatNumber value="${row.amount}"/> ₫</td>
</c:when><c:otherwise><td><c:out value="${row.proposer.fullName}"/></td></c:otherwise></c:choose>
<td><c:set var="state" value="${row.status}"/><%@ include file="status.jspf" %></td>
<td><div class="actions"><a href="${path}/${row.id}">${row.status=='PENDING'?'Xét duyệt':'Xem'}</a>
<a href="${path}/${row.id}/edit">Sửa</a>
<form method="post" class="delete" action="${path}/${row.id}/delete">${token}
<button class="remove" data-code="${fn:escapeXml(row.code)}">Xóa</button></form>
</div></td></tr>
</c:forEach></tbody></table></div>
<c:if test="${empty results.content}"><p class="empty">Không có kết quả phù hợp.</p></c:if>
<c:if test="${results.totalPages>1}">
<nav class="pager">
<c:forEach var="n" begin="1" end="${results.totalPages}">
 <c:url var="link" value="/admin/${kind}"><c:param name="page" value="${n}"/><c:param name="q" value="${param.q}"/><c:param name="status" value="${param.status}"/></c:url>
 <a class="${results.number+1==n?'active':''}" href="${fn:escapeXml(link)}">${n}</a>
</c:forEach>
</nav></c:if></div></body></html>
