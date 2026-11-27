package xyz.lcq12q.service;

import xyz.lcq12q.bean.Order;
import xyz.lcq12q.utils.Page;

import java.util.List;

public interface IOrderService {
	// 添加订单
	boolean addOrder(Order order);

	// 查询我的订单信息
	List<Order> queryOrderByUser(int userId);

	// 查询单个订单详情（含订单项），用于支付页展示
	Order getOrderById(int orderId);

	// 后台：分页查询全部订单（status=0 查全部），每个订单装载订单项
	Page<Order> queryAllOrders(int status, int pageNumber, int pageSize);

	// 后台：按 id 查询订单详情（含下单用户名与订单项）
	Order getOrderDetail(int orderId);

	// 后台：删除订单（事务内先删订单项再删订单主表），>0成功 0不存在 -1失败
	int deleteOrder(int orderId);

	// 后台：管理员修改订单状态，>0成功 0订单不存在
	int updateOrderStatus(int orderId, int status);
}
