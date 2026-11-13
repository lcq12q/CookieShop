<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%
	// 未登录则跳转到登录页
	Object loginUser = session.getAttribute("loginUser");
	if (loginUser == null) {
		response.sendRedirect(request.getContextPath() + "/user_login.jsp");
		return;
	}
%>
<!DOCTYPE html>
<html>
<head>
	<title>个人中心</title>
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
	<h2>个人中心</h2>

	<div class="row" style="margin-top:20px;">
		<!-- 左侧：账户信息概览 -->
		<div class="col-md-5">
			<div class="panel panel-default">
				<div class="panel-heading">账户信息</div>
				<div class="panel-body">
					<p>用户名：<b>${loginUser.username}</b></p>
					<p>邮箱：<span id="viewEmail">${loginUser.email}</span></p>
					<p>收货人：<span id="viewName">${loginUser.name}</span></p>
					<p>联系电话：<span id="viewPhone">${loginUser.phone}</span></p>
					<p>收货地址：<span id="viewAddress">${loginUser.address}</span></p>
				</div>
			</div>
			<!-- 修改密码 -->
			<div class="panel panel-default" style="margin-top:20px;">
				<div class="panel-heading">
					修改密码<span id="pwdMsg" class="pull-right" style="font-weight:normal;"></span>
				</div>
				<div class="panel-body">
					<form id="pwdForm">
						<div class="form-group">
							<label>原密码</label>
							<input type="password" class="form-control" name="oldPassword" id="oldPassword" placeholder="请输入当前密码" required>
						</div>
						<div class="form-group">
							<label>新密码</label>
							<input type="password" class="form-control" name="newPassword" id="newPassword" placeholder="请输入新密码" required>
						</div>
						<div class="form-group">
							<label>确认新密码</label>
							<input type="password" class="form-control" name="confirmPassword" id="confirmPassword" placeholder="请再次输入新密码" required>
						</div>
						<button type="button" id="savePwdBtn" class="btn btn-primary btn-lg">修改密码</button>
					</form>
				</div>
			</div>
		</div>

		<!-- 右侧：编辑资料 + 修改密码（同处一个栅格列内，上下堆叠） -->
		<div class="col-md-7">
			<!-- 资料编辑 -->
			<div class="panel panel-default">
				<div class="panel-heading">
					编辑资料 / 收货地址
					<span id="infoMsg" class="pull-right" style="font-weight:normal;"></span>
				</div>
				<div class="panel-body">
					<form id="infoForm">
						<div class="form-group">
							<label>邮箱</label>
							<input type="text" class="form-control" name="email" id="email" value="${loginUser.email}">
						</div>
						<div class="form-group">
							<label>收货人</label>
							<input type="text" class="form-control" name="name" id="name" value="${loginUser.name}" required>
						</div>
						<div class="form-group">
							<label>联系电话</label>
							<input type="text" class="form-control" name="phone" id="phone" value="${loginUser.phone}" required>
						</div>
						<div class="form-group">
							<label>收货地址</label>
							<textarea class="form-control" name="address" id="address" rows="3" required>${loginUser.address}</textarea>
						</div>
						<button type="button" id="saveInfoBtn" class="btn btn-danger btn-lg">保存修改</button>
					</form>
				</div>
			</div>
			<div style="margin-top:15px;">
				<a class="btn btn-primary btn-lg" style="margin-right: 10px;" href="order_list">我的订单</a>
				<a class="btn btn-default btn-lg" href="user_logout">退出登录</a>
			</div>
		</div>
	</div>
</div>
<%@include file="foot.jsp"%>
</body>
</html>
<script type="text/javascript">
	// 资料异步保存
	$('#saveInfoBtn').click(function () {
		var $btn = $(this)
		var $msg = $('#infoMsg')
		$msg.text('保存中...').css('color', '#999')
		$btn.prop('disabled', true)
		$.ajax({
			url: 'user_update',
			type: 'post',
			dataType: 'json',
			data: $('#infoForm').serialize(),
			success: function (res) {
				$btn.prop('disabled', false)
				if (res.success) {
					$msg.text(res.msg).css('color', '#5cb85c')
					// 同步左侧展示
					$('#viewEmail').text($('#email').val())
					$('#viewName').text($('#name').val())
					$('#viewPhone').text($('#phone').val())
					$('#viewAddress').text($('#address').val())
				} else {
					$msg.text(res.msg).css('color', '#d9534f')
				}
			},
			error: function () {
				$btn.prop('disabled', false)
				$msg.text('网络异常，请重试').css('color', '#d9534f')
			}
		})
	})

	// 密码异步修改
	$('#savePwdBtn').click(function () {
		var $btn = $(this)
		var $msg = $('#pwdMsg')
		$msg.text('提交中...').css('color', '#999')
		$btn.prop('disabled', true)
		$.ajax({
			url: 'user_pwd_ajax',
			type: 'post',
			dataType: 'json',
			data: $('#pwdForm').serialize(),
			success: function (res) {
				$btn.prop('disabled', false)
				if (res.success) {
					$msg.text(res.msg).css('color', '#5cb85c')
					$('#pwdForm')[0].reset()    // 清空密码输入框
				} else {
					$msg.text(res.msg).css('color', '#d9534f')
				}
			},
			error: function () {
				$btn.prop('disabled', false)
				$msg.text('网络异常，请重试').css('color', '#d9534f')
			}
		})
	})
</script>