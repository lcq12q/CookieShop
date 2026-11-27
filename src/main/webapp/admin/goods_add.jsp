<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
	<title>商品添加</title>
	<meta charset="utf-8" />
	<link rel="stylesheet" href="css/bootstrap.css" />
</head>
<body>
<div class="container-fluid">
	<%@include file="nav.jsp"%>
	<br><br>
	<form class="form-horizontal" action="goods_add" method="post" enctype="multipart/form-data">
		<div class="form-group">
			<label for="input_name" class="col-sm-1 control-label">名称</label>
			<div class="col-sm-6">
				<input type="text" class="form-control" id="input_name" name="name"  required="required">
			</div>
		</div>
		<div class="form-group">
			<label for="input_price" class="col-sm-1 control-label">价格</label>
			<div class="col-sm-6">
				<input type="text" class="form-control" id="input_price" name="price" >
			</div>
		</div>
		<div class="form-group">
			<label for="input_intro" class="col-sm-1 control-label">介绍</label>
			<div class="col-sm-6">
				<input type="text" class="form-control" id="input_intro" name="intro" >
			</div>
		</div>
		<div class="form-group">
			<label for="input_stock" class="col-sm-1 control-label">库存</label>
			<div class="col-sm-6">
				<input type="text" class="form-control" id="input_stock" name="stock" >
			</div>
		</div>
		<div class="form-group">
			<label for="input_cover" class="col-sm-1 control-label">封面图片</label>
			<div class="col-sm-6">
				<input type="file" name="cover"  id="input_cover" required="required">推荐尺寸: 500 * 500
			</div>
		</div>
		<div class="form-group">
			<label for="input_image1" class="col-sm-1 control-label">详情图片1</label>
			<div class="col-sm-6">
				<input type="file" name="image1"  id="input_image1" required="required">推荐尺寸: 500 * 500
			</div>
		</div>
		<div class="form-group">
			<label for="input_image2" class="col-sm-1 control-label">详情图片2</label>
			<div class="col-sm-6">
				<input type="file" name="image2"  id="input_image2" required="required">推荐尺寸: 500 * 500
			</div>
		</div>
		<div class="form-group">
			<label for="select_topic" class="col-sm-1 control-label">类目</label>
			<div class="col-sm-6">
				<select class="form-control" id="select_topic" name="typeid">
					<c:forEach var="type" items="${types}">
						<option value="${type.id}">${type.name}</option>
					</c:forEach>
				</select>
			</div>
		</div>
		<div class="form-group">
			<div class="col-sm-offset-1 col-sm-10">
				<button type="submit" class="btn btn-success">提交保存</button>
			</div>
		</div>
	</form>
</div>
</body>
</html>