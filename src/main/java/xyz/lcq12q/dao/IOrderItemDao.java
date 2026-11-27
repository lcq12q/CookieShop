package xyz.lcq12q.dao;

import java.sql.Connection;
import xyz.lcq12q.bean.OrderItem;

import java.util.List;

public interface IOrderItemDao {
	// 在事务中写入订单项（conn 为同一事务连接），返回受影响行数
	int addOrderItem(Connection conn, OrderItem item) throws Exception;

	// 根据订单号查询该订单下的所有订单项（含商品名称、封面）
	List<OrderItem> queryItemsByOrderId(int orderId);

	// 在事务中删除某订单下的所有订单项（先于订单主表删除，避免外键阻挡）
	int deleteByOrderId(Connection conn, int orderId) throws Exception;
}
