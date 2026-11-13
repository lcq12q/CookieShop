package xyz.lcq12q.service;

import xyz.lcq12q.bean.Order;

import java.util.List;

public interface IOrderService {
	// 添加订单
	boolean addOrder(Order order);

	// 查询我的订单信息
	List<Order> queryOrderByUser(int userId);

	// 查询单个订单详情（含订单项），用于支付页展示
	Order getOrderById(int orderId);
}
