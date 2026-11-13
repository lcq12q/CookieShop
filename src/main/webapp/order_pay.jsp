<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
	<title>订单支付</title>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<link type="text/css" rel="stylesheet" href="css/bootstrap.css">
	<link type="text/css" rel="stylesheet" href="css/style.css">
	<script type="text/javascript" src="js/jquery.min.js"></script>
	<script type="text/javascript" src="js/bootstrap.min.js"></script>
</head>
<body>
<%@include file="head.jsp"%>

<div class="container" style="padding:40px 0;">
	<h2>订单支付</h2>

	<c:if test="${empty order}">
		<div class="alert alert-warning" style="margin-top:20px;">
			订单不存在。<a href="order_list">返回我的订单</a>
		</div>
	</c:if>

	<c:if test="${not empty order}">
		<c:choose>
			<c:when test="${order.status != 1}">
				<div class="alert alert-info" style="margin-top:20px;">
					该订单当前状态为
					<c:choose>
						<c:when test="${order.status == 2}">已付款</c:when>
						<c:when test="${order.status == 3}">配送中</c:when>
						<c:when test="${order.status == 4}">已完成</c:when>
						<c:otherwise>不可支付</c:otherwise>
					</c:choose>
					，无需重复支付。<a href="order_list">返回我的订单</a>
				</div>
			</c:when>
			<c:otherwise>
				<div class="row" style="margin-top:20px;">
					<div class="col-md-6">
						<div class="panel panel-default">
							<div class="panel-heading">订单信息</div>
							<div class="panel-body">
								<p>订单编号：<b>#${order.id}</b></p>
								<p>收货人：${order.name}</p>
								<p>电话：${order.phone}</p>
								<p>地址：${order.address}</p>
								<p style="font-size:18px;">
									应付金额：<b style="color:#e74c3c;">¥ ${order.totalText}</b>
								</p>
							</div>
						</div>
					</div>
					<div class="col-md-6">
						<div class="panel panel-default">
							<div class="panel-heading">选择支付方式</div>
							<div class="panel-body">
								<c:if test="${not empty errorMsg}">
									<div class="alert alert-danger" style="margin-bottom:15px;">${errorMsg}</div>
								</c:if>
								<form id="payForm" action="order_pay_submit" method="post">
									<input type="hidden" name="orderId" value="${order.id}">
									<div class="radio">
										<label>
											<input type="radio" name="paytype" value="1" ${order.paytype == 1 ? 'checked' : ''}> 支付宝
											<img src="./order_submit_files/alipay.jpg" alt="支付宝支付">
										</label>
									</div>
									<div class="radio">
										<label>
											<input type="radio" name="paytype" value="2" ${order.paytype == 2 ? 'checked' : ''}> 微信支付
											<img src="./order_submit_files/wechat.jpg" alt="微信支付">
										</label>
									</div>
									<button type="submit" class="btn btn-danger btn-lg" style="margin-top:10px;">
										模拟支付 ¥ ${order.totalText}
									</button>
								</form>
								<p class="text-muted" style="margin-top:15px;font-size:12px;">
									提示：当前为模拟支付环境，点击后将直接判定支付成功，不会产生任何真实扣款。
								</p>
							</div>
						</div>
					</div>
				</div>
			</c:otherwise>
		</c:choose>
	</c:if>
</div>
<%@include file="foot.jsp"%>
</body>
</html>
