<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
	<title>订单管理</title>
	<%-- 用绝对路径指向根目录的 bootstrap.css：admin/css 那份配套字体目录不存在，
	     图标字体会 404；根目录版本能正确加载 ../fonts 下的字体 --%>
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.css"/>
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery.min.js"></script>
	<script type="text/javascript" src="${pageContext.request.contextPath}/js/bootstrap.min.js"></script>
	<style type="text/css">
		/* ===== 订单状态视觉系统 ===== */
		.status-badge {
			display: inline-block;
			padding: 4px 10px;
			border-radius: 12px;
			font-size: 12px;
			font-weight: 600;
			line-height: 1;
			color: #fff;
			white-space: nowrap;
		}
		.status-badge.s1 { background: #f39c12; }  /* 未付款 · 橙 */
		.status-badge.s2 { background: #3498db; }  /* 已付款 · 蓝 */
		.status-badge.s3 { background: #9b59b6; }  /* 配送中 · 紫 */
		.status-badge.s4 { background: #27ae60; }  /* 已完成 · 绿 */
		.status-badge.s0 { background: #95a5a6; }  /* 未知 · 灰 */

		/* Bootstrap 3 无内置紫色按钮，手工补一个，与配送中徽章同色系 */
		.btn-purple { color: #fff; background-color: #9b59b6; border-color: #8e44ad; }
		.btn-purple:hover, .btn-purple:focus,
		.btn-purple:active, .btn-purple.active {
			color: #fff; background-color: #8e44ad; border-color: #7d3c98;
		}

		/* 状态切换按钮：宽度统一、文字左对齐 */
		.btn-status-btn { min-width: 88px; text-align: left; }

		/* 下拉菜单：彩色圆点 + 当前项打勾 */
		.status-menu > li > a { font-size: 12px; line-height: 22px; }
		.status-dot {
			display: inline-block;
			width: 9px; height: 9px;
			border-radius: 50%;
			margin-right: 8px;
			vertical-align: middle;
		}
		/* 对勾：纯 CSS 绘制（两条边旋转 45°），不依赖图标字体，杜绝 404 变叉 */
		.check-mark {
			display: inline-block;
			width: 5px; height: 9px;
			border: solid #27ae60;
			border-width: 0 2px 2px 0;
			transform: rotate(45deg);
			margin-bottom: 2px;
		}
		.status-menu > li.disabled > a { opacity: .65; }
		/* Bootstrap 3 表格内下拉菜单防遮挡：展开时提到最上层 */
		.table .btn-group.open { z-index: 1000; }
	</style>
</head>
<body>
<div class="container-fluid">
	<%@include file="nav.jsp"%>
	<br>
	<%-- 状态修改结果提示 --%>
	<c:if test="${not empty param.msg}">
		<div class="alert alert-success"><c:out value="${param.msg}"/></div>
	</c:if>
	<c:if test="${not empty param.error}">
		<div class="alert alert-danger"><c:out value="${param.error}"/></div>
	</c:if>
	<%-- 状态筛选 Tab --%>
	<ul role="tablist" class="nav nav-tabs">
		<li role="presentation" class="${empty param.status || param.status == '0' ? 'active' : ''}">
			<a href="order_list">全部订单</a></li>
		<li role="presentation" class="${param.status == '1' ? 'active' : ''}">
			<a href="order_list?status=1">未付款</a></li>
		<li role="presentation" class="${param.status == '2' ? 'active' : ''}">
			<a href="order_list?status=2">已付款</a></li>
		<li role="presentation" class="${param.status == '3' ? 'active' : ''}">
			<a href="order_list?status=3">配送中</a></li>
		<li role="presentation" class="${param.status == '4' ? 'active' : ''}">
			<a href="order_list?status=4">已完成</a></li>
	</ul>
	<br>

	<c:if test="${empty p.list}">
		<div class="alert alert-info">暂无订单数据。</div>
	</c:if>

	<c:if test="${not empty p.list}">
	<table class="table table-bordered table-hover">
		<tr>
			<th width="5%">ID</th>
			<th width="7%">总价</th>
			<th width="16%">商品详情</th>
			<th width="15%">收货信息</th>
			<th width="9%">订单状态</th>
			<th width="7%">支付方式</th>
			<th width="7%">下单用户</th>
			<th width="11%">下单时间</th>
			<th width="23%">操作</th>
		</tr>
		<c:forEach items="${p.list}" var="order">
		<tr>
			<td>${order.id}</td>
			<td>¥ ${order.totalText}</td>
			<td>
				<c:forEach items="${order.orderItems}" var="item">
					<p>
						<c:out value="${item.goods.name}" default="（商品已下架）"/>
						(¥${item.priceText}) x ${item.amount}
					</p>
				</c:forEach>
				<c:if test="${empty order.orderItems}"><span class="text-muted">无明细</span></c:if>
			</td>
			<td>
				<p><c:out value="${order.name}"/></p>
				<p><c:out value="${order.phone}"/></p>
				<p><c:out value="${order.address}"/></p>
			</td>
			<%-- 状态列：彩色药丸徽章，一眼识别 --%>
			<td>
				<span class="status-badge s${order.status}">
					<c:choose>
						<c:when test="${order.status == 1}">未付款</c:when>
						<c:when test="${order.status == 2}">已付款</c:when>
						<c:when test="${order.status == 3}">配送中</c:when>
						<c:when test="${order.status == 4}">已完成</c:when>
						<c:otherwise>未知</c:otherwise>
					</c:choose>
				</span>
			</td>
			<td>
				<c:choose>
					<c:when test="${order.paytype == 1}">支付宝</c:when>
					<c:when test="${order.paytype == 2}">微信支付</c:when>
					<c:otherwise>-</c:otherwise>
				</c:choose>
			</td>
			<td><c:out value="${order.user.username}" default="-"/></td>
			<td>${order.datetimeText}</td>
			<td>
				<%-- 按钮颜色与文字跟随当前状态 --%>
				<c:set var="statusBtn" value="btn-warning"/>
				<c:set var="statusLabel" value="未付款"/>
				<c:choose>
					<c:when test="${order.status == 2}">
						<c:set var="statusBtn" value="btn-primary"/><c:set var="statusLabel" value="已付款"/>
					</c:when>
					<c:when test="${order.status == 3}">
						<c:set var="statusBtn" value="btn-purple"/><c:set var="statusLabel" value="配送中"/>
					</c:when>
					<c:when test="${order.status == 4}">
						<c:set var="statusBtn" value="btn-success"/><c:set var="statusLabel" value="已完成"/>
					</c:when>
				</c:choose>
				<div class="btn-group">
					<button type="button" class="btn btn-xs ${statusBtn} btn-status-btn dropdown-toggle"
					        data-toggle="dropdown" title="修改订单状态">
						${statusLabel} <span class="caret"></span>
					</button>
					<ul class="dropdown-menu status-menu" role="menu">
						<li class="${order.status == 1 ? 'disabled' : ''}">
							<a href="javascript:void(0)" onclick="doChangeStatus(${order.id}, 1, ${order.status})">
								<span class="status-dot" style="background:#f39c12;"></span>未付款
								<c:if test="${order.status == 1}"><span class="check-mark pull-right"></span></c:if>
							</a>
						</li>
						<li class="${order.status == 2 ? 'disabled' : ''}">
							<a href="javascript:void(0)" onclick="doChangeStatus(${order.id}, 2, ${order.status})">
								<span class="status-dot" style="background:#3498db;"></span>已付款
								<c:if test="${order.status == 2}"><span class="check-mark pull-right"></span></c:if>
							</a>
						</li>
						<li class="${order.status == 3 ? 'disabled' : ''}">
							<a href="javascript:void(0)" onclick="doChangeStatus(${order.id}, 3, ${order.status})">
								<span class="status-dot" style="background:#9b59b6;"></span>配送中
								<c:if test="${order.status == 3}"><span class="check-mark pull-right"></span></c:if>
							</a>
						</li>
						<li class="${order.status == 4 ? 'disabled' : ''}">
							<a href="javascript:void(0)" onclick="doChangeStatus(${order.id}, 4, ${order.status})">
								<span class="status-dot" style="background:#27ae60;"></span>已完成
								<c:if test="${order.status == 4}"><span class="check-mark pull-right"></span></c:if>
							</a>
						</li>
					</ul>
				</div>
				<a class="btn btn-info btn-xs" href="order_detail?id=${order.id}">详情</a>
				<a class="btn btn-danger btn-xs" href="javascript:void(0)"
				   onclick="if(confirm('确定删除订单 #${order.id} 吗？删除后不可恢复！'))location.href='order_delete?id=${order.id}'">删除</a>
			</td>
		</tr>
		</c:forEach>
	</table>
	<br>
	<%-- 分页组件：url 用绝对路径，status 参数透传 --%>
	<jsp:include page="/page.jsp">
		<jsp:param name="url" value="${pageContext.request.contextPath}/admin/order_list"/>
		<jsp:param name="param" value="&amp;status=${status}"/>
	</jsp:include>
	</c:if>
	<br>
</div>
<script type="text/javascript">
	// 状态切换：二次确认；确认后跳回原筛选页
	function doChangeStatus(id, newStatus, oldStatus) {
		if (newStatus === oldStatus) return;   // 当前状态项已禁用，双保险
		var names = {1: '未付款', 2: '已付款', 3: '配送中', 4: '已完成'};
		if (!confirm('确定将订单 #' + id + ' 状态改为【' + names[newStatus] + '】吗？')) return;
		location.href = 'order_status?id=' + id + '&newStatus=' + newStatus
			+ '&status=${status}&pageNumber=${p.pageNumber}';
	}
</script>
</body>
</html>
