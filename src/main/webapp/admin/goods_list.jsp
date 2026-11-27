<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
	<title>商品列表</title>
	<meta charset="utf-8"/>
	<link rel="stylesheet" href="css/bootstrap.css">
	<script type="text/javascript" src="../js/jquery.min.js"></script>
</head>
<body>
<div class="container-fluid">
	<%@include file="nav.jsp"%>
	<div class="text-right">
		<a class="btn btn-warning" href="goods_add.jsp">添加商品</a>
	</div>
	<br>
	<ul role="tablist" class="nav nav-tabs">
		<li role="presentation" class="${type == 0 ? 'active' : ''}">
			<a href="goods_list?type=0">全部商品</a>
		</li>
		<li role="presentation" class="${type == 1 ? 'active' : ''}">
			<a href="goods_list?type=1">条幅推荐</a>
		</li>
		<li role="presentation" class="${type == 2 ? 'active' : ''}">
			<a href="goods_list?type=2">热销推荐</a>
		</li>
		<li role="presentation" class="${type == 3 ? 'active' : ''}">
			<a href="goods_list?type=3">新品推荐</a>
		</li>
	</ul>
	<br>

	<table class="table table-bordered table-hover">
		<tr>
			<th width="5%">ID</th>
			<th width="10%">图片</th>
			<th width="10%">名称</th>
			<th width="20%">介绍</th>
			<th width="10%">价格</th>
			<th width="10%">类目</th>
			<th width="25%">操作</th>
		</tr>
		<c:forEach var="goods" items="${p.list}">
			<tr>
				<td>${goods.id}</td>
				<td>
					<a href="${pageContext.request.contextPath}/goods_detail?id=${goods.id}" target="_blank">
						<img src="${pageContext.request.contextPath}${goods.cover}" width="100" height="100"
						     onerror="this.src='${pageContext.request.contextPath}/picture/default.jpg'">
					</a>
				</td>
				<td>
					<a href="${pageContext.request.contextPath}/goods_detail?id=${goods.id}" target="_blank">${goods.name}</a>
				</td>
				<td>${goods.intro}</td>
				<td>¥ ${goods.price}</td>
				<td>${goods.type.name}</td>
				<td>
					<a class="btn btn-success" href="${pageContext.request.contextPath}/goods_detail?id=${goods.id}" target="_blank">查看</a>
					<a class="btn btn-warning" href="goods_editshow?id=${goods.id}&pageNumber=${p.pageNumber}&type=${type}">修改</a>
					<a class="btn btn-danger" href="javascript:void(0)"
					   onclick="if(confirm('确定删除商品【${goods.name}】吗？'))location.href='goods_delete?id=${goods.id}'">删除</a>
					<div style="margin-top:6px;">
						<c:set var="r1" value="0"/><c:set var="r2" value="0"/><c:set var="r3" value="0"/>
						<c:forEach var="rt" items="${recommendMap[goods.id]}">
							<c:if test="${rt == 1}"><c:set var="r1" value="1"/></c:if>
							<c:if test="${rt == 2}"><c:set var="r2" value="1"/></c:if>
							<c:if test="${rt == 3}"><c:set var="r3" value="1"/></c:if>
						</c:forEach>
						<a class="btn btn-xs ${r1 == 1 ? 'btn-info' : 'btn-default'}"
						   href="goods_recommend?id=${goods.id}&method=${r1 == 1 ? 'remove' : 'add'}&typeTarget=1&pageNumber=${p.pageNumber}&type=${type}">${r1 == 1 ? '移出条幅' : '加入条幅'}</a>
						<a class="btn btn-xs ${r2 == 1 ? 'btn-info' : 'btn-default'}"
						   href="goods_recommend?id=${goods.id}&method=${r2 == 1 ? 'remove' : 'add'}&typeTarget=2&pageNumber=${p.pageNumber}&type=${type}">${r2 == 1 ? '移出热销' : '加入热销'}</a>
						<a class="btn btn-xs ${r3 == 1 ? 'btn-info' : 'btn-default'}"
						   href="goods_recommend?id=${goods.id}&method=${r3 == 1 ? 'remove' : 'add'}&typeTarget=3&pageNumber=${p.pageNumber}&type=${type}">${r3 == 1 ? '移出新品' : '加入新品'}</a>
					</div>
				</td>
			</tr>
		</c:forEach>
		<c:if test="${empty p.list}">
			<tr>
				<td colspan="7" style="text-align:center;color:#999;">暂无商品数据</td>
			</tr>
		</c:if>
	</table>

	<br>
	<div style="text-align:center;">
		<jsp:include page="../page.jsp">
			<jsp:param name="url" value="${pageContext.request.contextPath}/admin/goods_list"/>
			<jsp:param name="param" value="&type=${type}"/>
		</jsp:include>
	</div>

	<br>
</div>
</body>
</html>
