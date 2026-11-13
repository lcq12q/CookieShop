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
}
