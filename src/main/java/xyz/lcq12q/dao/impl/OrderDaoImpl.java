package xyz.lcq12q.dao.impl;

import xyz.lcq12q.bean.Order;
import xyz.lcq12q.bean.User;
import xyz.lcq12q.dao.IOrderDao;
import xyz.lcq12q.utils.JDBCUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单表（orders）数据访问实现。
 * 建表语句参考 cookieshop.orders：
 *   id, total, amount, status, paytype, name, phone, address, datetime, user_id
 */
public class OrderDaoImpl implements IOrderDao {
	/**
	 * 添加订单。
	 * @param conn
	 * @param order
	 * @return 订单id
	 * @throws Exception
	 */
	@Override
	public int addOrder(Connection conn, Order order) throws Exception {
		int result = 0;
		int orderId = -1;
		String sql = "INSERT INTO orders(total, amount, status, paytype, name, phone, address, datetime, user_id) VALUES(?,?,?,?,?,?,?,?,?)";
		PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
		ps.setDouble(1, order.getTotal());
		ps.setInt(2, order.getAmount());
		ps.setInt(3, order.getStatus());
		ps.setInt(4, order.getPaytype());
		ps.setString(5, order.getName());
		ps.setString(6, order.getPhone());
		ps.setString(7, order.getAddress());
		if (order.getDatetime() != null) {
			ps.setTimestamp(8, java.sql.Timestamp.valueOf(order.getDatetime()));
		} else {
			ps.setTimestamp(8, java.sql.Timestamp.valueOf(LocalDateTime.now()));
		}
		ps.setInt(9, order.getUser() != null ? order.getUser().getId() : 0);
		result = ps.executeUpdate();
		if (result > 0) {
			ResultSet rs = ps.getGeneratedKeys();   // 获取自增id
			if (rs.next()) {
				order.setId(rs.getInt(1));
			}
		}
		return result;
	}

	/**
	 * 查询某个用户的所有订单。
	 * @param userId
	 * @return list
	 */
	@Override
	public List<Order> queryOrderByUser(int userId) {
		List<Order> list = new ArrayList<>();
		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = "SELECT * FROM orders WHERE user_id=? ORDER BY datetime DESC";
			ps = conn.prepareStatement(sql);
			ps.setInt(1, userId);
			rs = ps.executeQuery();
			while (rs.next()) {
				Order o = new Order();
				o.setId(rs.getInt("id"));
				o.setTotal(rs.getDouble("total"));
				o.setAmount(rs.getInt("amount"));
				o.setStatus(rs.getInt("status"));
				o.setPaytype(rs.getInt("paytype"));
				o.setName(rs.getString("name"));
				o.setPhone(rs.getString("phone"));
				o.setAddress(rs.getString("address"));
				java.sql.Timestamp ts = rs.getTimestamp("datetime");
				if (ts != null) {
					o.setDatetime(ts.toLocalDateTime());
				}
				list.add(o);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			JDBCUtils.close(rs, ps, conn);
		}
		return list;
	}

	/**
	 * 根据订单 id 查询单个订单。
	 * 仅装载 user_id，供上层校验订单归属。
	 * @param orderId
	 * @return order
	 */
	@Override
	public Order getOrderById(int orderId) {
		Order o = null;
		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = "SELECT * FROM orders WHERE id=?";
			ps = conn.prepareStatement(sql);
			ps.setInt(1, orderId);
			rs = ps.executeQuery();
			if (rs.next()) {
				o = new Order();
				o.setId(rs.getInt("id"));
				o.setTotal(rs.getDouble("total"));
				o.setAmount(rs.getInt("amount"));
				o.setStatus(rs.getInt("status"));
				o.setPaytype(rs.getInt("paytype"));
				o.setName(rs.getString("name"));
				o.setPhone(rs.getString("phone"));
				o.setAddress(rs.getString("address"));
				java.sql.Timestamp ts = rs.getTimestamp("datetime");
				if (ts != null) {
					o.setDatetime(ts.toLocalDateTime());
				}
				// 仅装载 user_id，供上层校验订单归属
				User u = new User();
				u.setId(rs.getInt("user_id"));
				o.setUser(u);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			JDBCUtils.close(rs, ps, conn);
		}
		return o;
	}

	/**
	 * 更新订单状态。
	 * @param orderId
	 * @param status
	 * @param paytype
	 * @param userId
	 * @return rows
	 */
	@Override
	public int updateOrderStatus(int orderId, int status, int paytype, int userId) {
		int rows = 0;
		Connection conn = null;
		PreparedStatement ps = null;
		try {
			conn = JDBCUtils.getConnection();
			// WHERE 带上 user_id，数据库层面再次校验订单归属，防止越权修改
			String sql = "UPDATE orders SET status=?, paytype=? WHERE id=? AND user_id=?";
			ps = conn.prepareStatement(sql);
			ps.setInt(1, status);
			ps.setInt(2, paytype);
			ps.setInt(3, orderId);
			ps.setInt(4, userId);
			rows = ps.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			JDBCUtils.close(null, ps, conn);
		}
		return rows;
	}

	/**
	 * 后台：管理员修改订单状态，直接透传 DAO 结果
	 * 后台：管理员修改订单状态。
	 * 与前台 updateOrderStatus 的区别：不校验 user_id（管理员可操作任意订单），且只改 status，保留原支付方式（支付方式由用户下单/支付时决定，管理员不越权改写）
	 * @param orderId
	 * @param status
	 * @return
	 */
	@Override
	public int updateOrderStatusByAdmin(int orderId, int status) {
		int rows = 0;
		Connection conn = null;
		PreparedStatement ps = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = "UPDATE orders SET status=? WHERE id=?";
			ps = conn.prepareStatement(sql);
			ps.setInt(1, status);
			ps.setInt(2, orderId);
			rows = ps.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			JDBCUtils.close(null, ps, conn);
		}
		return rows;
	}

	/**
	 * 后台：查询所有订单（可按状态筛选，status=0 表示查询全部）。
	 * 后台：分页查询全部订单，可按状态筛选。
	 * LEFT JOIN user 拿下单用户名，用户被删也不影响订单展示。
	 * @param status
	 * @param pageNumber
	 * @param pageSize
	 * @return
	 */
	@Override
	public List<Order> queryAllOrders(int status, int pageNumber, int pageSize) {
		List<Order> list = new ArrayList<>();
		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql;
			if (status > 0) {
				sql = "SELECT o.*, u.username AS username FROM orders o LEFT JOIN user u ON o.user_id = u.id WHERE o.status = ? ORDER BY o.datetime DESC LIMIT ?, ?";
			} else {
				sql = "SELECT o.*, u.username AS username FROM orders o LEFT JOIN user u ON o.user_id = u.id ORDER BY o.datetime DESC LIMIT ?, ?";
			}
			ps = conn.prepareStatement(sql);
			int idx = 1;
			if (status > 0) {
				ps.setInt(idx++, status);
			}
			int start = (pageNumber - 1) * pageSize;
			ps.setInt(idx++, start);
			ps.setInt(idx, pageSize);
			rs = ps.executeQuery();
			while (rs.next()) {
				list.add(mapOrder(rs));
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			JDBCUtils.close(rs, ps, conn);
		}
		return list;
	}

	/**
	 * 后台：按状态统计订单总数（status=0 统计全部）。
	 * @param status
	 * @return
	 */
	@Override
	public int countOrders(int status) {
		int count = 0;
		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = status > 0 ? "SELECT COUNT(*) FROM orders WHERE status = ?" : "SELECT COUNT(*) FROM orders";
			ps = conn.prepareStatement(sql);
			if (status > 0) {
				ps.setInt(1, status);
			}
			rs = ps.executeQuery();
			if (rs.next()) {
				count = rs.getInt(1);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			JDBCUtils.close(rs, ps, conn);
		}
		return count;
	}

	/**
	 * 后台：在事务中删除订单主表。使用传入的 conn，与删除订单项共用事务。
	 * @param conn
	 * @param orderId
	 * @throws Exception
	 */
	@Override
	public int deleteOrder(Connection conn, int orderId) throws Exception {
		String sql = "DELETE FROM orders WHERE id = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, orderId);
			return ps.executeUpdate();
		}
	}

	/**
	 * 后台：查询订单详情（含下单用户），供订单详情页展示。
	 * @param orderId
	 * @return
	 */
	@Override
	public Order getOrderDetail(int orderId) {
		Order o = null;
		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = "SELECT o.*, u.username AS username FROM orders o LEFT JOIN user u ON o.user_id = u.id WHERE o.id = ?";
			ps = conn.prepareStatement(sql);
			ps.setInt(1, orderId);
			rs = ps.executeQuery();
			if (rs.next()) {
				o = mapOrder(rs);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			JDBCUtils.close(rs, ps, conn);
		}
		return o;
	}

	/**
	 * 把结果集当前行映射为 Order（含下单用户）
	 * @param rs
	 * @return order
	 * @throws Exception
	 */
	private Order mapOrder(ResultSet rs) throws Exception {
		Order o = new Order();
		o.setId(rs.getInt("id"));
		o.setTotal(rs.getDouble("total"));
		o.setAmount(rs.getInt("amount"));
		o.setStatus(rs.getInt("status"));
		o.setPaytype(rs.getInt("paytype"));
		o.setName(rs.getString("name"));
		o.setPhone(rs.getString("phone"));
		o.setAddress(rs.getString("address"));
		java.sql.Timestamp ts = rs.getTimestamp("datetime");
		if (ts != null) {
			o.setDatetime(ts.toLocalDateTime());
		}
		// 下单用户（LEFT JOIN 可能取不到用户名，用空串兜底）
		User u = new User();
		u.setId(rs.getInt("user_id"));
		String username = rs.getString("username");
		u.setUsername(username != null ? username : "");
		o.setUser(u);
		return o;
	}
}