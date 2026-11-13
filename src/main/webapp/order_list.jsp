<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
	<title>我的订单</title>
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
	<link type="text/css" rel="stylesheet" href="css/bootstrap.css">
	<link type="text/css" rel="stylesheet" href="css/style.css">
	<script type="text/javascript" src="js/jquery.min.js"></script>
	<script type="text/javascript" src="js/bootstrap.min.js"></script>
</head>
<body>
<!--header-->
<%@include file="head.jsp"%>
<!--//header-->

<div class="container" style="padding:40px 0;">
	<h2>我的订单</h2>

	<c:if test="${empty orderList}">
		<div class="cart-header col-md-12" style="text-align:center;padding:50px 0;">
			<h3>你还没有任何订单～</h3>
			<p style="margin-top:20px;">
				<a class="btn btn-primary" href="index.jsp">去逛逛</a>
			</p>
		</div>
	</c:if>

	<c:forEach var="order" items="${orderList}">
	<div class="cart-header col-md-12" style="margin-bottom:30px;">
		<hr>
		<div class="row">
			<div class="col-md-3">
				<h3 style="margin:0;">订单编号：#${order.id}</h3>
				<p style="margin:5px 0 0;">下单时间：${order.datetimeText}</p>
			</div>
			<div class="col-md-3">
				<p style="margin:0;">收货人：${order.name}</p>
				<p style="margin:5px 0 0;">电话：${order.phone}</p>
				<p style="margin:5px 0 0;">地址：${order.address}</p>
			</div>
			<div class="col-md-3">
				<p style="margin:0;">
					状态：
					<c:choose>
						<c:when test="${order.status == 1}"><span class="label label-warning">未付款</span></c:when>
						<c:when test="${order.status == 2}"><span class="label label-success">已付款</span></c:when>
						<c:when test="${order.status == 3}"><span class="label label-info">配送中</span></c:when>
						<c:when test="${order.status == 4}"><span class="label label-default">已完成</span></c:when>
						<c:otherwise><span class="label label-default">未知</span></c:otherwise>
					</c:choose>
				</p>
				<p style="margin:5px 0 0;">
					支付方式：
					<c:choose>
						<c:when test="${order.paytype == 1}">支付宝</c:when>
						<c:when test="${order.paytype == 2}">微信支付</c:when>
						<c:otherwise>其他</c:otherwise>
					</c:choose>
				</p>
			</div>
			<div class="col-md-3" style="text-align:right;">
				<p style="margin:0;">共 <b>${order.amount}</b> 件商品</p>
				<p style="margin:5px 0 0;font-size:16px;">
					订单金额：<b style="color:#e74c3c;">¥ ${order.totalText}</b>
				</p>
			</div>
		</div>

		<%-- 订单操作区：仅未付款订单显示「去支付」 --%>
		<div class="col-md-12 text-right" style="margin-top:10px;">
			<c:choose>
				<c:when test="${order.status == 1}">
					<a class="btn btn-danger" href="order_pay?orderId=${order.id}">去支付 ¥ ${order.totalText}</a>
				</c:when>
				<c:when test="${order.status == 2}">
					<span class="label label-success" style="font-size:14px;">已付款，等待发货</span>
				</c:when>
			</c:choose>
		</div>

		<%-- 订单商品明细 --%>
		<div class="col-md-12">
			<table class="table table-bordered" style="margin-top:15px;">
				<thead>
					<tr>
						<th style="width:80px;">商品</th>
						<th>商品名称</th>
						<th style="width:120px;">单价</th>
						<th style="width:80px;">数量</th>
						<th style="width:140px;">小计</th>
					</tr>
				</thead>
				<tbody>
					<c:forEach var="item" items="${order.orderItems}">
					<tr>
						<td>
							<a href="goods_detail?id=${item.goods.id}">
								<img src="${pageContext.request.contextPath}${item.goods.cover}" class="img-responsive" alt="${item.goods.name}" width="60" height="60">
							</a>
						</td>
						<td>
							<a href="goods_detail?id=${item.goods.id}">${item.goods.name}</a>
						</td>
						<td>¥ ${item.priceText}</td>
						<td>${item.amount}</td>
						<td>¥ ${item.subtotalText}</td>
					</tr>
					</c:forEach>
				</tbody>
			</table>
		</div>
		<div class="clearfix"></div>
	</div>
	</c:forEach>
</div>

<!--footer-->
<%@include file="foot.jsp"%>
<!--//footer-->
</body>
</html>
