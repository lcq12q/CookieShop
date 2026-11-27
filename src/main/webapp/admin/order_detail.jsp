<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
	<title>订单详情</title>
	<link rel="stylesheet" href="css/bootstrap.css"/>
</head>
<body>
<div class="container-fluid" style="padding:20px;">
	<div class="page-header">
		<h3>订单详情
			<a href="javascript:history.back();" class="btn btn-default btn-sm pull-right">返回列表</a>
		</h3>
	</div>
	<c:if test="${not empty errorMsg}">
		<div class="alert alert-warning">${errorMsg} <a href="order_list">返回订单列表</a></div>
	</c:if>
	<c:if test="${not empty order}">
		<div class="row">
			<div class="col-md-6">
				<div class="panel panel-default">
					<div class="panel-heading">订单信息</div>
					<div class="panel-body">
						<p>订单编号：<b>#${order.id}</b></p>
						<p>订单状态：
							<c:choose>
								<c:when test="${order.status == 1}"><span style="color:#e67e22;">未付款</span></c:when>
								<c:when test="${order.status == 2}"><span style="color:#2980b9;">已付款</span></c:when>
								<c:when test="${order.status == 3}"><span style="color:#8e44ad;">配送中</span></c:when>
								<c:when test="${order.status == 4}"><span style="color:#27ae60;">已完成</span></c:when>
								<c:otherwise><span class="text-muted">未知</span></c:otherwise>
							</c:choose>
						</p>
						<p>支付方式：
							<c:choose>
								<c:when test="${order.paytype == 1}">支付宝</c:when>
								<c:when test="${order.paytype == 2}">微信支付</c:when>
								<c:otherwise>-</c:otherwise>
							</c:choose>
						</p>
						<p>下单时间：${order.datetimeText}</p>
						<p>下单用户：<c:out value="${order.user.username}" default="-"/></p>
						<p>商品总数：${order.amount} 件</p>
					</div>
				</div>
			</div>
			<div class="col-md-6">
				<div class="panel panel-default">
					<div class="panel-heading">收货信息</div>
					<div class="panel-body">
						<p>收货人：<c:out value="${order.name}"/></p>
						<p>电话：<c:out value="${order.phone}"/></p>
						<p>地址：<c:out value="${order.address}"/></p>
					</div>
				</div>
			</div>
		</div>
		<div class="panel panel-default">
			<div class="panel-heading">商品明细</div>
			<table class="table table-bordered">
				<tr>
					<th>商品名称</th>
					<th width="15%">单价</th>
					<th width="12%">数量</th>
					<th width="18%">小计</th>
				</tr>
				<c:forEach items="${order.orderItems}" var="item">
					<tr>
						<td><c:out value="${item.goods.name}" default="（商品已下架）"/></td>
						<td>¥ ${item.priceText}</td>
						<td>${item.amount}</td>
						<td>¥ ${item.subtotalText}</td>
					</tr>
				</c:forEach>
				<c:if test="${empty order.orderItems}">
					<tr>
						<td colspan="4" class="text-center text-muted">无商品明细</td>
					</tr>
				</c:if>
				<tr>
					<th colspan="3" class="text-right">订单总额</th>
					<th>¥ <span style="color:#e74c3c;">${order.totalText}</span></th>
				</tr>
			</table>
		</div>
	</c:if>
</div>
</body>
</html>