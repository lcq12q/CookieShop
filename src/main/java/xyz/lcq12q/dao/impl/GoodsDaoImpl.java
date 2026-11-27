package xyz.lcq12q.dao.impl;

import xyz.lcq12q.bean.Goods;
import xyz.lcq12q.bean.Type;
import xyz.lcq12q.dao.IGoodsDao;
import xyz.lcq12q.utils.JDBCUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GoodsDaoImpl implements IGoodsDao {
	/**
	 * 通过商品id修改商品库存
	 * @param conn 数据库连接
	 * @param id 商品id
	 * @param stock 商品库存
	 * @return 更新结果，1表示成功，0表示失败
	 */
	@Override
	public int updateGoodsStock(Connection conn, int id, int amount) throws Exception {
		int result = 0;
		String sql = "UPDATE goods SET stock = stock - ? WHERE id = ? and stock >= ?";  // 解决下单时的并发问题
		PreparedStatement ps = conn.prepareStatement(sql);
		ps.setInt(1,amount);
		ps.setInt(2,id);
		ps.setInt(3,amount);
		result = ps.executeUpdate();
		if (result <= 0) {
			throw new Exception("库存不足");
		}
		return result;
	}

	/**
	 * 通过推荐类型查询商品列表
	 * @param type 推荐类型id
	 * @param pageNumber 页码
	 * @param pageSize 每页数量
	 * @return 商品列表
	 */
	@Override
	public List<Goods> queryByRecommendType(int type, int pageNumber, int pageSize) {
		List<Goods> goodsList = new ArrayList<>();
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = "SELECT goods.id, goods.`name`, goods.cover, goods.image1, goods.image2, goods.price, goods.intro, goods.stock, goods.type_id, type.`name` AS type_name, recommend.type FROM recommend INNER JOIN goods ON recommend.goods_id = goods.id INNER JOIN type ON goods.type_id = type.id WHERE recommend.type = ? LIMIT ?, ?";
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, type);
			pstmt.setInt(2, (pageNumber - 1) * pageSize);
			pstmt.setInt(3, pageSize);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Goods g = new Goods();
				g.setId(rs.getInt("id"));
				g.setName(rs.getString("name"));
				g.setCover(rs.getString("cover"));
				g.setImage1(rs.getString("image1"));
				g.setImage2(rs.getString("image2"));
				g.setPrice(rs.getDouble("price"));
				g.setIntro(rs.getString("intro"));
				g.setStock(rs.getInt("stock"));

				// 设置商品类型
				Type t = new Type();
				t.setId(rs.getInt("type_id"));
				t.setName(rs.getString("type_name"));
				g.setType(t); // 将 type 对象设置到 goods 对象中

				switch (type) {
					case 1:
						g.setScoll(true);
						break;
					case 2:
						g.setHot(true);
						break;
					case 3:
						g.setAnew(true);
						break;
				}
				goodsList.add(g); // 💡 修正：使用正确的集合变量名 goodsList
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		} finally {
			// 💡 规范关闭数据库连接资源
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			JDBCUtils.close(rs,pstmt,conn);
		}
		return goodsList; // 💡 修正：返回填充好数据的列表
	}

	/**
	 * 通过推荐类型查询商品总数
	 * @param type 推荐类型id
	 * @return 商品总数
	 */
	@Override
	public int queryByRecommendTypeCount(int type) {
		int count = 0;
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = "SELECT  Count(goods.id) FROM goods INNER JOIN recommend ON recommend.goods_id = goods.id INNER JOIN type ON goods.type_id = type.id WHERE recommend.type = ?";
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, type);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				count = rs.getInt(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			JDBCUtils.close(rs, pstmt, conn);
		}
		return count;
	}

	/**
	 * 通过推荐类型id，查询所有商品
	 * @param recommendId
	 * @return
	 */
	@Override
	public List<Goods> queryAllByRecommendId(int recommendId) {
		List<Goods> goodsList = new ArrayList<>();
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = "SELECT goods.id, goods.`name`, goods.cover, goods.image1, goods.image2, goods.price, goods.intro, goods.stock, goods.type_id, type.`name` AS type_name, recommend.type FROM recommend INNER JOIN goods ON recommend.goods_id = goods.id INNER JOIN type ON goods.type_id = type.id WHERE recommend.type = ?";
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, recommendId);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Goods g = new Goods();
				g.setId(rs.getInt("id"));
				g.setName(rs.getString("name"));
				g.setCover(rs.getString("cover"));
				g.setImage1(rs.getString("image1"));
				g.setImage2(rs.getString("image2"));
				g.setPrice(rs.getDouble("price"));
				g.setIntro(rs.getString("intro"));
				g.setStock(rs.getInt("stock"));

				// 设置商品类型
				Type type = new Type();
				type.setId(rs.getInt("type_id"));
				type.setName(rs.getString("type_name"));
				g.setType(type); // 将 type 对象设置到 goods 对象中

				switch (recommendId) {
					case 1:
						g.setScoll(true);
						break;
					case 2:
						g.setHot(true);
						break;
					case 3:
						g.setAnew(true);
						break;
				}
				goodsList.add(g); // 💡 修正：使用正确的集合变量名 goodsList
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		} finally {
			// 💡 规范关闭数据库连接资源
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			JDBCUtils.close(rs,pstmt,conn);
		}
		return goodsList; // 💡 修正：返回填充好数据的列表
	}

	/**
	 * 通过商品id查询商品
	 * @param id
	 * @return
	 */
	@Override
	public Goods queryById(int id) {
		Goods goods = null;
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = "SELECT goods.id, goods.`name`, goods.cover, goods.image1, goods.image2, goods.price, goods.intro, goods.stock, goods.type_id, type.`name` AS type_name FROM goods INNER JOIN type ON goods.type_id = type.id WHERE goods.id = ?";
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, id);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				goods = new Goods();
				goods.setId(rs.getInt("id"));
				goods.setName(rs.getString("name"));
				goods.setCover(rs.getString("cover"));
				goods.setImage1(rs.getString("image1"));
				goods.setImage2(rs.getString("image2"));
				goods.setPrice(rs.getDouble("price"));
				goods.setIntro(rs.getString("intro"));
				goods.setStock(rs.getInt("stock"));

				// 设置商品类型
				Type tp = new Type();
				tp.setId(rs.getInt("type_id"));
				tp.setName(rs.getString("type_name"));
				goods.setType(tp); // 将 type 对象设置到 goods 对象中
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		} finally {
			JDBCUtils.close(rs, pstmt, conn);
		}
		return goods;
	}

	/**
	 * 通过推荐类型查询商品总数
	 * @param type 推荐类型id
	 * @return 商品总数
	 */
	@Override
	public int countByRecommendType(int type) {
		int count = 0;
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = "SELECT Count(goods.id) FROM goods INNER JOIN recommend ON recommend.goods_id = goods.id INNER JOIN type ON goods.type_id = type.id WHERE recommend.type = ?";
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, type);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				count = rs.getInt(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			JDBCUtils.close(rs, pstmt, conn);
		}
		return count;
	}

	/**
	 * 通过关键字查询商品列表
	 * @param keyword 关键字
	 * @param pageNumber 页码
	 * @param pageSize 每页数量
	 * @return 商品列表
	 */
	@Override
	public List<Goods> queryByKeyword(String keyword, int pageNumber, int pageSize) {
		List<Goods> goodsList = new ArrayList<>();
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = "SELECT goods.id, goods.`name`, goods.cover, goods.image1, goods.image2, goods.price, goods.intro, goods.stock, goods.type_id, type.`name` AS type_name FROM goods INNER JOIN type ON goods.type_id = type.id WHERE goods.`name` LIKE ? LIMIT ?, ?";
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, "%" + keyword + "%");
			pstmt.setInt(2, (pageNumber - 1) * pageSize);
			pstmt.setInt(3, pageSize);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Goods g = new Goods();
				g.setId(rs.getInt("id"));
				g.setName(rs.getString("name"));
				g.setCover(rs.getString("cover"));
				g.setImage1(rs.getString("image1"));
				g.setImage2(rs.getString("image2"));
				g.setPrice(rs.getDouble("price"));
				g.setIntro(rs.getString("intro"));
				g.setStock(rs.getInt("stock"));

				Type t = new Type();
				t.setId(rs.getInt("type_id"));
				t.setName(rs.getString("type_name"));
				g.setType(t);
				goodsList.add(g);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			JDBCUtils.close(rs, pstmt, conn);
		}
		return goodsList;
	}

	/**
	 * 通过关键字查询商品总数
	 * @param keyword 关键字
	 * @return 商品总数
	 */
	@Override
	public int countByKeyword(String keyword) {
		int count = 0;
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = "SELECT Count(goods.id) FROM goods INNER JOIN type ON goods.type_id = type.id WHERE goods.`name` LIKE ?";
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, "%" + keyword + "%");
			rs = pstmt.executeQuery();
			if (rs.next()) {
				count = rs.getInt(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			JDBCUtils.close(rs, pstmt, conn);
		}
		return count;
	}

	/**
	 * 分页查询所有商品
	 * @param pageNumber 页码
	 * @param pageSize 每页数量
	 * @return 商品列表
	 */
	@Override
	public List<Goods> queryAll(int pageNumber, int pageSize) {
		List<Goods> goodsList = new ArrayList<>();
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = "SELECT goods.id, goods.`name`, goods.cover, goods.image1, goods.image2, goods.price, goods.intro, goods.stock, goods.type_id, type.`name` AS type_name FROM goods INNER JOIN type ON goods.type_id = type.id LIMIT ?, ?";
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, (pageNumber - 1) * pageSize);
			pstmt.setInt(2, pageSize);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Goods g = new Goods();
				g.setId(rs.getInt("id"));
				g.setName(rs.getString("name"));
				g.setCover(rs.getString("cover"));
				g.setImage1(rs.getString("image1"));
				g.setImage2(rs.getString("image2"));
				g.setPrice(rs.getDouble("price"));
				g.setIntro(rs.getString("intro"));
				g.setStock(rs.getInt("stock"));

				Type t = new Type();
				t.setId(rs.getInt("type_id"));
				t.setName(rs.getString("type_name"));
				g.setType(t);
				goodsList.add(g);
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			JDBCUtils.close(rs, pstmt, conn);
		}
		return goodsList;
	}

	/**
	 * 查询所有商品总数
	 * @return 商品总数
	 */
	@Override
	public int countAll() {
		int count = 0;
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = "SELECT COUNT(goods.id) FROM goods";
			pstmt = conn.prepareStatement(sql);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				count = rs.getInt(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			JDBCUtils.close(rs, pstmt, conn);
		}
		return count;
	}

	/**
	 * 根据类型id分页查询商品
	 * @param typeid 类型id
	 * @param pageNumber 页码
	 * @param pageSize 每页数量
	 * @return 商品列表
	 */
	@Override
	public List<Goods> queryByTypeId(int typeid, int pageNumber, int pageSize) {
		List<Goods> goodsList = new ArrayList<>();
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			if (typeid > 0) {
				String sql = "SELECT goods.*, type.`name` AS type_name FROM goods INNER JOIN type ON goods.type_id = type.id WHERE goods.type_id = ? LIMIT ?, ?";
				pstmt = conn.prepareStatement(sql);
				pstmt.setInt(1, typeid);
				pstmt.setInt(2, (pageNumber - 1) * pageSize);
				pstmt.setInt(3, pageSize);
			} else {
				String sql = "SELECT goods.*, type.`name` AS type_name FROM goods INNER JOIN type ON goods.type_id = type.id LIMIT ?, ?";
				pstmt = conn.prepareStatement(sql);
				pstmt.setInt(1, (pageNumber - 1) * pageSize);
				pstmt.setInt(2, pageSize);
			}

			rs = pstmt.executeQuery();
			while (rs.next()) {
				Goods g = new Goods();
				g.setId(rs.getInt("id"));
				g.setName(rs.getString("name"));
				g.setCover(rs.getString("cover"));
				g.setImage1(rs.getString("image1"));
				g.setImage2(rs.getString("image2"));
				g.setPrice(rs.getDouble("price"));
				g.setIntro(rs.getString("intro"));
				g.setStock(rs.getInt("stock"));

				Type t = new Type();
				t.setId(rs.getInt("type_id"));
				t.setName(rs.getString("type_name"));
				g.setType(t);
				goodsList.add(g);
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			JDBCUtils.close(rs, pstmt, conn);
		}
		return goodsList;
	}

	/**
	 * 根据类型id查询商品总数
	 * @param typeId 类型id
	 * @return 商品总数
	 */
	@Override
	public int countByTypeId(int typeId) {
		int count = 0;
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = "SELECT COUNT(goods.id) FROM goods WHERE goods.type_id = ?";
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, typeId);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				count = rs.getInt(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			JDBCUtils.close(rs, pstmt, conn);
		}
		return count;
	}

	/**
	 * 根据类型id查询商品总数
	 * @param typeid 类型id
	 * @return 商品总数
	 */
	@Override
	public int queryByTypeIdCount(int typeid) {
		int result = 0;
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = JDBCUtils.getConnection();
			if (typeid > 0) {
				String sql = "SELECT count(*) FROM goods INNER JOIN type ON goods.type_id = type.id WHERE goods.type_id = ?";
				pstmt = conn.prepareStatement(sql);
				pstmt.setInt(1, typeid);
			} else {
				String sql = "SELECT count(*) FROM goods INNER JOIN type ON goods.type_id = type.id";
				pstmt = conn.prepareStatement(sql);
			}
			rs = pstmt.executeQuery();
			if (rs.next()) {
				result = rs.getInt(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			JDBCUtils.close(rs, pstmt, conn);
		}
		return result;
	}

	/**
	 * 更新商品信息
	 * @param goods 商品对象
	 */
	@Override
	public void updateGoods(Goods goods) {
		Connection conn = null;
		PreparedStatement ps = null;
		try {
			conn = JDBCUtils.getConnection();
			String sql = "UPDATE goods SET stock=? WHERE id=?";
			ps = conn.prepareStatement(sql);
			ps.setInt(1, goods.getStock());
			ps.setInt(2, goods.getId());
			ps.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			JDBCUtils.close(ps, conn);
		}
	}

	/**
	 * 添加商品
	 * @param goods 商品对象
	 * @return 添加结果，true表示成功，false表示失败
	 */
	@Override
	public boolean addGoods(Goods goods) throws Exception {
		boolean result = false;
		try (Connection conn = JDBCUtils.getConnection()) {
			String sql = "INSERT INTO goods (name, cover, image1, image2, price, intro, stock, type_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, goods.getName());
			ps.setString(2, goods.getCover());
			ps.setString(3, goods.getImage1());
			ps.setString(4, goods.getImage2());
			ps.setDouble(5, goods.getPrice());
			ps.setString(6, goods.getIntro());
			ps.setInt(7, goods.getStock());
			ps.setInt(8, goods.getType().getId());

			int rowsAffected = ps.executeUpdate();
			result = rowsAffected > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			throw new Exception("添加商品失败", e);

		}
		return result;
	}

	/**
	 * 完整更新商品信息（图片字段传 null 或空则保留原值）
	 */
	@Override
	public int updateGoodsInfo(Goods goods) throws Exception {
		String sql = "UPDATE goods SET name=?, cover=COALESCE(NULLIF(?, ''), cover), "
				+ "image1=COALESCE(NULLIF(?, ''), image1), image2=COALESCE(NULLIF(?, ''), image2), "
				+ "price=?, intro=?, stock=?, type_id=? WHERE id=?";
		try (Connection conn = JDBCUtils.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, goods.getName());
			ps.setString(2, goods.getCover());
			ps.setString(3, goods.getImage1());
			ps.setString(4, goods.getImage2());
			ps.setDouble(5, goods.getPrice());
			ps.setString(6, goods.getIntro());
			ps.setInt(7, goods.getStock());
			ps.setInt(8, goods.getType().getId());
			ps.setInt(9, goods.getId());
			return ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new Exception("修改商品失败", e);
		}
	}

	/**
	 * 删除商品：先清除推荐关联，再删商品；若已关联订单则不可删除。
	 * @return 1=成功，0=不存在，-1=已关联订单不可删除
	 */
	@Override
	public int deleteById(int id) throws Exception {
		Connection conn = null;
		try {
			conn = JDBCUtils.getConnection();
			conn.setAutoCommit(false);
			// 先删推荐关联，避免 recommend 外键阻挡
			try (PreparedStatement ps = conn.prepareStatement("DELETE FROM recommend WHERE goods_id = ?")) {
				ps.setInt(1, id);
				ps.executeUpdate();
			}
			// 再删商品
			int rows;
			try (PreparedStatement ps = conn.prepareStatement("DELETE FROM goods WHERE id = ?")) {
				ps.setInt(1, id);
				rows = ps.executeUpdate();
			}
			conn.commit();
			return rows;
		} catch (SQLException e) {
			if (conn != null) {
				try {
					conn.rollback();
				} catch (SQLException ignore) {
				}
			}
			// 订单项外键约束：该商品已出现在订单里，禁止删除
			if (e.getMessage() != null && e.getMessage().contains("foreign key constraint fails")) {
				return -1;
			}
			throw new Exception("删除商品失败", e);
		} finally {
			if (conn != null) {
				try {
					conn.setAutoCommit(true);
					conn.close();
				} catch (SQLException ignore) {
				}
			}
		}
	}

	void main() {
		GoodsDaoImpl gd = new GoodsDaoImpl();
//		List<Goods> list = gd.queryAllByRecommendId(1);
//		for (Goods g : list) {
//			System.out.println(g);
//		}
		// 测试按类型id查询商品信息
	}
}