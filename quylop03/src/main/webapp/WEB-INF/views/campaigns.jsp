<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="managerMode" value="${sessionScope.isAdmin == true}"/>
<c:set var="prefix" value="${managerMode ? '/admin' : ''}"/>
<c:set var="token"><input type="hidden" name="csrf" value="${sessionScope.csrf}"></c:set>
<html><head><title>Đợt quỹ</title></head><body>
<div class="heading"><div><div class="eyebrow">Sổ chung của lớp</div><h1>Quỹ theo mốc</h1></div>
<c:if test="${!managerMode}"><a class="btn" href="${ctx}/dashboard">Sổ cá nhân →</a></c:if></div>
<c:if test="${managerMode}">
<details class="box launch" ${not empty error?'open':''}><summary>＋ Mở đợt quỹ</summary>
<form method="post" action="${ctx}/admin/campaigns">${token}
<label>Tên đợt quỹ<input required maxlength="90" name="title" value="${fn:escapeXml(param.title)}" placeholder="Ví dụ Tủ sách chuyền tay"></label>
<div class="pair">
<label>Từ ngày<input type="date" required name="start" value="${fn:escapeXml(param.start)}"></label>
<label>Đến ngày<input type="date" required name="end" value="${fn:escapeXml(param.end)}"></label>
<label>Mốc đầu (đồng)<input required type="number" min="1" max="999999999998" name="first" value="${fn:escapeXml(param.first)}"></label>
<label>Kế hoạch mốc đầu<input required maxlength="100" name="initialPurpose" value="${fn:escapeXml(param.initialPurpose)}"></label>
<label>Mục tiêu tổng cộng (đồng)<input required type="number" min="2" max="999999999999" name="goal" value="${fn:escapeXml(param.goal)}"></label>
<label>Kế hoạch khi đạt mục tiêu<input required maxlength="100" name="finalPurpose" value="${fn:escapeXml(param.finalPurpose)}"></label>
</div><p>Nhập tổng số tiền cần huy động cho cả hai mốc vào ô mục tiêu. Số này phải cao hơn mốc đầu.</p>
<button>Tạo đợt quỹ</button></form></details></c:if>
<p class="round-info">Mốc tính theo tổng thu đã duyệt của cả lớp. Khoản chi làm giảm số dư, không làm mất mốc đã đạt.</p>
<c:if test="${empty progress}"><p class="box empty">Chưa có đợt quỹ nào.</p></c:if>
<div class="grid rounds">
<c:forEach items="${progress}" var="item">
<c:set var="c" value="${item.campaign}"/>
<section class="box round">
<div class="round-dates"><fmt:parseDate value="${c.startsOn}" pattern="yyyy-MM-dd" var="startDay"/><fmt:parseDate value="${c.endsOn}" pattern="yyyy-MM-dd" var="endDay"/>
<fmt:formatDate value="${startDay}" pattern="dd/MM/yyyy"/> – <fmt:formatDate value="${endDay}" pattern="dd/MM/yyyy"/></div>
<h2><c:out value="${c.title}"/></h2>
<div class="round-sum"><strong><fmt:formatNumber value="${item.income}"/> ₫</strong><b>${item.percent}%</b></div>
<progress value="${item.percent}" max="100" aria-label="Phần trăm mục tiêu đã thu"></progress>
<small>Mục tiêu <fmt:formatNumber value="${item.goal}"/> ₫ · ${item.contributors} người khai thu</small>
<ul class="steps">
<c:forEach items="${c.milestones}" var="m">
<c:set var="done" value="${item.income ge m.thresholdAmount}"/>
<li class="${done?'complete':''}"><span aria-hidden="true">${done?'✓':'○'}</span>
<div><b><fmt:formatNumber value="${m.thresholdAmount}"/> ₫</b> <small><c:out value="${m.purpose}"/></small></div></li>
</c:forEach></ul>
<div class="round-note"><c:choose><c:when test="${empty item.next}">Đã đạt cả hai mốc</c:when>
<c:otherwise>Còn <fmt:formatNumber value="${item.missing}"/> ₫ đến mốc tiếp theo</c:otherwise></c:choose></div>
<dl><dt>Đã chi</dt><dd><fmt:formatNumber value="${item.expense}"/> ₫</dd>
<dt>Số dư</dt><dd class="${item.balance lt 0?'CHI':'THU'}"><fmt:formatNumber value="${item.balance}"/> ₫</dd></dl>
<div class="actions"><a href="${ctx}${prefix}/projects/new?campaignId=${c.id}">＋ Khai báo</a>
<c:if test="${!managerMode}"><a href="${ctx}/dashboard?campaignId=${c.id}">Nhiệm vụ của tôi →</a></c:if></div>
</section></c:forEach></div></body></html>
