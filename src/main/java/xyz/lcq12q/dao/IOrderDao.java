package xyz.lcq12q.dao;

import java.sql.Connection;
import xyz.lcq12q.bean.Order;

import java.util.List;

public interface IOrderDao {
	// 添加订单
	int addOrder(Connection conn,Order order) throws Exception;

	// 查询我的订单信息
	List<Order> queryOrderByUser(int userId);

	// 根据 id 查询单个订单（含 user_id，便于校验订单归属）
	Order getOrderById(int orderId);

	// 更新订单状态与支付方式（同时校验订单归属用户，防止越权）
	int updateOrderStatus(int orderId, int status, int paytype, int userId);

	// 后台：分页查询全部订单（status=0 查全部，1未付款/2已付款/3配送中/4已完成）
	List<Order> queryAllOrders(int status, int pageNumber, int pageSize);

	// 后台：按状态统计订单总数
	int countOrders(int status);

	// 后台：按 id 查询订单详情（含下单用户名，供详情页展示）
	Order getOrderDetail(int orderId);

	// 后台：在事务中删除订单主表（conn 与删除订单项共用同一事务连接）
	int deleteOrder(Connection conn, int orderId) throws Exception;

	// 后台：管理员修改订单状态（不校验 user_id，不改支付方式）
	int updateOrderStatusByAdmin(int orderId, int status);
}
