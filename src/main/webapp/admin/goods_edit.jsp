<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
	<title>商品编辑</title>
	<meta charset="utf-8"/>
	<link rel="stylesheet" href="css/bootstrap.css">
</head>
<body>
<div class="container-fluid">
	<%@include file="nav.jsp"%>
	<br>
	<c:if test="${msg != null}">
		<div class="alert alert-danger" role="alert">${msg}</div>
	</c:if>
	<br>
	<form class="form-horizontal" action="goods_edit_submit" method="post" enctype="multipart/form-data">
		<input type="hidden" name="id" value="${goods.id}">
		<div class="form-group">
			<label class="col-sm-1 control-label">名称</label>
			<div class="col-sm-6">
				<input type="text" class="form-control" name="name" value="${goods.name}" required="required">
			</div>
		</div>
		<div class="form-group">
			<label class="col-sm-1 control-label">价格</label>
			<div class="col-sm-6">
				<input type="text" class="form-control" name="price" value="${goods.price}" required="required">
			</div>
		</div>
		<div class="form-group">
			<label class="col-sm-1 control-label">介绍</label>
			<div class="col-sm-6">
				<input type="text" class="form-control" name="intro" value="${goods.intro}">
			</div>
		</div>
		<div class="form-group">
			<label class="col-sm-1 control-label">库存</label>
			<div class="col-sm-6">
				<input type="text" class="form-control" name="stock" value="${goods.stock}" required="required">
			</div>
		</div>
		<div class="form-group">
			<label class="col-sm-1 control-label">类目</label>
			<div class="col-sm-6">
				<select class="form-control" name="typeid">
					<c:forEach var="type" items="${types}">
						<option value="${type.id}" ${type.id == goods.type.id ? 'selected' : ''}>${type.name}</option>
					</c:forEach>
				</select>
			</div>
		</div>
		<div class="form-group">
			<label class="col-sm-1 control-label">封面图</label>
			<div class="col-sm-6">
				<img src="${pageContext.request.contextPath}${goods.cover}" width="80" height="80">
				<input type="file" name="cover">（不选则保留原图）
			</div>
		</div>
		<div class="form-group">
			<label class="col-sm-1 control-label">详情图1</label>
			<div class="col-sm-6">
				<img src="${pageContext.request.contextPath}${goods.image1}" width="80" height="80">
				<input type="file" name="image1">（不选则保留原图）
			</div>
		</div>
		<div class="form-group">
			<label class="col-sm-1 control-label">详情图2</label>
			<div class="col-sm-6">
				<img src="${pageContext.request.contextPath}${goods.image2}" width="80" height="80">
				<input type="file" name="image2">（不选则保留原图）
			</div>
		</div>
		<div class="form-group">
			<div class="col-sm-offset-1 col-sm-10">
				<button type="submit" class="btn btn-success">保存修改</button>
				<a class="btn btn-default" href="goods_list">返回列表</a>
			</div>
		</div>
	</form>
</div>
</body>
</html>