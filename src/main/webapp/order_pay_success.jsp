<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
	<title>支付成功</title>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<link type="text/css" rel="stylesheet" href="css/bootstrap.css">
	<link type="text/css" rel="stylesheet" href="css/style.css">
</head>
<body>
<%@include file="head.jsp"%>

<div class="container" style="padding:70px 0;text-align:center;">
	<h2>💰 支付成功！</h2>
	<p style="margin-top:20px;">订单编号：<b>#${orderId}</b></p>
	<p>支付金额：<b style="color:#e74c3c;">¥ ${amountText}</b></p>
	<p>支付方式：
		<c:choose>
			<c:when test="${paytype == 2}">微信支付</c:when>
			<c:otherwise>支付宝</c:otherwise>
		</c:choose>
	</p>
	<p>交易流水号：<code>${tradeNo}</code></p>
	<p style="margin-top:30px;">
		<a class="btn btn-primary" href="index">继续购物</a>
		<a class="btn btn-default" href="order_list">查看我的订单</a>
	</p>
</div>

<%@include file="foot.jsp"%>
</body>
</html>
