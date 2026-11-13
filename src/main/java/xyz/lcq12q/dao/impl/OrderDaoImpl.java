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

	@Override
	public int addOrder(Connection conn, Order order) throws Exception {
		int result = 0;
		int orderId = -1;
		String sql = "INSERT INTO orders(total, amount, status, paytype, name, phone, address, datetime, user_id) "
				+ "VALUES(?,?,?,?,?,?,?,?,?)";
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
}
