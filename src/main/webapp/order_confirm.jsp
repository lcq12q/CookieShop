<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%
	// 进入确认页前先校验登录与购物车
	Object loginUser = session.getAttribute("loginUser");
	Object cart = session.getAttribute("cart");
	if (loginUser == null) {
		response.sendRedirect(request.getContextPath() + "/user_login.jsp");
		return;
	}
	if (cart == null) {
		response.sendRedirect(request.getContextPath() + "/goods_cart.jsp");
		return;
	}
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
	<title>确认订单</title>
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
	<h2>确认订单</h2>
	<p class="text-muted">请核对商品与收货信息，可在此修改本次订单的收货地址。</p>

	<div class="row" style="margin-top:20px;">
		<!-- 左侧：商品清单 -->
		<div class="col-md-7">
			<div class="panel panel-default">
				<div class="panel-heading">商品清单</div>
				<div class="panel-body">
					<c:forEach var="item" items="${cart.items}">
						<div class="row" style="margin-bottom:12px;border-bottom:1px solid #f0f0f0;padding-bottom:10px;">
							<div class="col-xs-3">
								<a href="/goods_detail?id=${item.goods.id}">
									<img src="${pageContext.request.contextPath}${item.goods.cover}" class="img-responsive" style="max-height:60px;">
								</a>
							</div>
							<div class="col-xs-6">
								<a href="/goods_detail?id=${item.goods.id}"><b>${item.goods.name}</b></a><br>
								<span class="text-muted">单价: ¥ ${item.goods.price}</span><br>
								<span class="text-muted">数量: ${item.quantity}</span>
							</div>
							<div class="col-xs-3 text-right">
								<b style="color:#e74c3c;">小计: ¥ ${item.goods.price * item.quantity}</b>
							</div>
						</div>
					</c:forEach>
					<hr>
					<h4 class="text-right">
						订单总金额: <span style="color:#e74c3c;">¥ ${cart.totalPrice}</span>
					</h4>
				</div>
			</div>
		</div>

		<!-- 右侧：收货信息（可编辑） -->
		<div class="col-md-5">
			<div class="panel panel-default">
				<div class="panel-heading">收货信息</div>
				<div class="panel-body">
					<form action="order_submit" method="post">
						<div class="form-group">
							<label>收货人</label>
							<input type="text" class="form-control" name="name"
								   value="${loginUser.name}" required>
						</div>
						<div class="form-group">
							<label>联系电话</label>
							<input type="text" class="form-control" name="phone"
								   value="${loginUser.phone}" required>
						</div>
						<div class="form-group">
							<label>收货地址</label>
							<textarea class="form-control" name="address" rows="3" required>${loginUser.address}</textarea>
						</div>
						<div class="checkbox">
							<label>
								<input type="checkbox" name="saveAddress" value="on" checked>
								保存为我的默认收货地址
							</label>
						</div>
						<button type="submit" class="btn btn-danger btn-lg btn-block">提交订单</button>
						<a href="goods_cart.jsp" class="btn btn-default btn-block" style="margin-top:8px;">返回购物车</a>
					</form>
				</div>
			</div>
		</div>
	</div>
</div>

<%@include file="foot.jsp"%>
</body>
</html>
