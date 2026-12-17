<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="managerMode" value="${sessionScope.isAdmin == true}"/>
<c:set var="prefix" value="${managerMode ? '/admin' : ''}"/>
<c:set var="token"><input type="hidden" name="csrf" value="${sessionScope.csrf}"></c:set>
<html><head><title>Tổng quan quỹ</title></head><body>
<div class="heading"><div><div class="eyebrow">Sổ cá nhân</div><h1>Tổng quan thu chi</h1></div>
<a class="btn" href="${ctx}/projects/new">＋ Khai báo nhiệm vụ</a></div>
<form class="box filters" method="get">
  <label>Từ ngày<input type="date" name="start" value="${fn:escapeXml(param.start)}"></label>
  <label>Đến ngày<input type="date" name="end" value="${fn:escapeXml(param.end)}"></label>
  <label>Đợt quỹ<select name="campaignId"><option value="">Tất cả các đợt</option>
  <c:forEach items="${campaigns}" var="c"><option value="${c.id}" ${c.id.toString()==param.campaignId?'selected':''}><c:out value="${c.title}"/></option></c:forEach>
  </select></label>
  <button>Lọc dữ liệu</button><a class="clear" href="${ctx}/dashboard">Bỏ lọc</a>
</form>
<c:if test="${not empty summary}">
<div class="grid">
  <section class="box metric balance"><span>Chênh lệch đã duyệt</span><b><fmt:formatNumber value="${summary.balance}"/> ₫</b><i>=</i></section>
  <section class="box metric"><span>Tổng thu đã duyệt</span><b><fmt:formatNumber value="${summary.income}"/> ₫</b><i>↙</i></section>
  <section class="box metric out"><span>Tổng chi đã duyệt</span><b><fmt:formatNumber value="${summary.expense}"/> ₫</b><i>↗</i></section>
</div>
<div class="box sheet">
<div class="bar"><h2>Nhiệm vụ của tôi (${fn:length(summary.tasks)})</h2>
<div class="legends"><span class="pill PENDING">Chờ duyệt · ${summary.pending}</span>
<span class="pill APPROVED">Đã duyệt · ${summary.approved}</span>
<span class="pill REJECTED">Từ chối · ${summary.rejected}</span></div></div>
<div class="scroll"><table><thead><tr><th>Nhiệm vụ</th><th>Danh mục</th><th>Ngày</th><th>Thu / Chi</th><th>Số tiền</th><th>Trạng thái</th><th>Chi tiết</th></tr></thead>
<tbody><c:forEach items="${summary.tasks}" var="task">
<tr><td><strong><c:out value="${task.name}"/></strong><small><c:out value="${task.code}"/></small></td>
<td><c:out value="${task.category.name}"/></td><td>${task.eventDate}</td>
<td class="${task.direction}">${task.direction=='THU'?'Thu':'Chi'}</td>
<td><b><fmt:formatNumber value="${task.amount}"/> ₫</b></td>
<td><c:set var="state" value="${task.status}"/><%@ include file="status.jspf" %></td>
<td><a href="${ctx}/projects/${task.id}">Xem →</a></td></tr>
</c:forEach></tbody></table></div>
<c:if test="${empty summary.tasks}"><p class="empty">Không có nhiệm vụ trong khoảng thời gian này.</p></c:if>
</div></c:if></body></html>
