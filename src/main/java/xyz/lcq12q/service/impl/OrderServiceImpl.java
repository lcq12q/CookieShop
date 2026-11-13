package xyz.lcq12q.service.impl;

import xyz.lcq12q.bean.Goods;
import xyz.lcq12q.bean.Order;
import xyz.lcq12q.bean.OrderItem;
import xyz.lcq12q.bean.User;
import xyz.lcq12q.dao.IGoodsDao;
import xyz.lcq12q.dao.IOrderDao;
import xyz.lcq12q.dao.IOrderItemDao;
import xyz.lcq12q.dao.impl.GoodsDaoImpl;
import xyz.lcq12q.dao.impl.OrderDaoImpl;
import xyz.lcq12q.dao.impl.OrderItemDaoImpl;
import xyz.lcq12q.service.IOrderService;
import xyz.lcq12q.utils.JDBCUtils;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderServiceImpl implements IOrderService {
	private IOrderDao orderDao = new OrderDaoImpl();
	private IGoodsDao goodsDao = new GoodsDaoImpl();
	private IOrderItemDao orderItemDao = new OrderItemDaoImpl();

	/**
	 * 添加订单。
	 * <p>添加订单的同时，添加订单项，并更新商品库存。</p>
	 * @param order
	 * @return 订单 id
	 */
	@Override
	public boolean addOrder(Order order) {
		boolean flag = false;
		Connection conn = null;
		try {
			conn = JDBCUtils.getConnection();
			conn.setAutoCommit(false); // 开启显示事务，手动事务
			// 调用订单Dao添加订单
			orderDao.addOrder(conn,order);
			// 添加OrderItem，并修改goods表的数量
			for (OrderItem orderItem:order.getOrderItems()) {
				orderItemDao.addOrderItem(conn,orderItem);
				goodsDao.updateGoodsStock(conn,orderItem.getGoods().getId(),orderItem.getAmount());
			}
			conn.commit(); // 提交事务
			flag = true;
		} catch (Exception e) {
			e.printStackTrace();
			if (conn != null) {
				try {
					conn.rollback();    // 事务回滚
				} catch (SQLException ex) {
					throw new RuntimeException(ex);
				}
			}
		} finally {
			JDBCUtils.close(null,conn);
		}
		return flag;
	}

	/**
	 * 查询某个用户的所有订单。
	 * <p>为每个订单装载订单明细，便于列表页直接展示商品信息。</p>
	 * @param userId
	 * @return list
	 */
	@Override
	public List<Order> queryOrderByUser(int userId) {
		List<Order> orders = orderDao.queryOrderByUser(userId);
		// 为每个订单装载订单明细，便于列表页直接展示商品信息
		for (Order order : orders) {
			order.setOrderItems(orderItemDao.queryItemsByOrderId(order.getId()));
		}
		return orders;
	}

	/**
	 * 根据订单 id 查询单个订单。
	 * <p>为订单装载订单明细，便于支付页直接展示商品信息。</p>
	 * @param orderId
	 * @return order
	 */
	@Override
	public Order getOrderById(int orderId) {
		Order order = orderDao.getOrderById(orderId);
		if (order != null) {
			order.setOrderItems(orderItemDao.queryItemsByOrderId(order.getId()));
		}
		return order;
	}
	void main() {
		// 测试添加订单
		OrderServiceImpl orderService = new OrderServiceImpl();
		GoodsServiceImpl goodsService = new GoodsServiceImpl();
		UserServiceImpl userService = new UserServiceImpl();

		Goods goods01 = goodsService.queryById(9);
		Goods goods02 = goodsService.queryById(10);
		User user01 = userService.findById(1);

		// 创建订单
		Order order = new Order();
		// 创建第一个订单项
		OrderItem orderItem1 = new OrderItem();
		orderItem1.setAmount(1);
		orderItem1.setPrice(goods01.getPrice());
		orderItem1.setGoods(goods01); // 设置商品外键（orderitem.goods_id）
		orderItem1.setOrder(order); // 设置外键，订单项所属的订单
		// 创建第2个订单项
		OrderItem orderItem2 = new OrderItem();
		orderItem2.setAmount(2);
		orderItem2.setPrice(goods02.getPrice());
		orderItem2.setGoods(goods02); // 设置商品外键（orderitem.goods_id）
		orderItem2.setOrder(order); // 设置外键，订单项所属的订单
		// 将订单项添加到订单中
		List<OrderItem> items = new ArrayList<>();
		items.add(orderItem1);
		items.add(orderItem2);

		order.setOrderItems(items);
		order.setUser(user01);
		order.setAmount(90);
		order.setStatus(2);
		order.setPaytype(1);
		order.setName("张三");
		order.setPhone("13800138000");
		order.setAddress("北京市朝阳区");

		// 添加订单
		boolean flag = orderService.addOrder(order);
		System.out.println("添加订单结果：" + flag);
	}
}
