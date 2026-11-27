package xyz.lcq12q.dao.impl;

import xyz.lcq12q.dao.IRecommendDao;
import xyz.lcq12q.utils.JDBCUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class RecommendDaoImpl implements IRecommendDao {
	/**
	 * 添加推荐类型
	 * @param goodsId 商品id
	 * @param type 推荐类型
	 * @return 受影响的行数
	 */
	@Override
	public int add(int goodsId, int type) {
		int result = 0;
		try(Connection conn= JDBCUtils.getConnection()){
			String sql="insert into recommend values(?,?)";
			PreparedStatement ps=conn.prepareStatement(sql);
			ps.setInt(1,goodsId);
			ps.setInt(2,type);
			result=ps.executeUpdate();
		}catch (SQLException e){
			e.printStackTrace();
			throw new RuntimeException(e);
		}
		return result;
	}

	/**
	 * 删除推荐类型
	 * @param goodsId 商品id
	 * @param type 推荐类型
	 * @return 受影响的行数
	 */
	@Override
	public int delete(int goodsId, int type) {
		int result = 0;
		try(Connection conn=JDBCUtils.getConnection()){
			String sql="delete from recommend where goods_id = ? and type = ?";
			PreparedStatement ps=conn.prepareStatement(sql);
			ps.setInt(1,goodsId);
			ps.setInt(2,type);
			result=ps.executeUpdate();
		}catch (SQLException e){
			e.printStackTrace();
			throw new RuntimeException(e);
		}
		return result;
	}

	/**
	 * 通过商品id查询推荐类型
	 * @param goodsId 商品id
	 * @return 推荐类型数组
	 */
	@Override
	public int[] queryRecommendTypeByGoodsId(int goodsId) {
		int[] result = null;

		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		try{
			conn = JDBCUtils.getConnection();
			String sql = "select type from recommend where goods_id = ?";
			//可滚动结果集
			ps = conn.prepareStatement(sql,ResultSet.TYPE_SCROLL_SENSITIVE
					,ResultSet.CONCUR_READ_ONLY);
			ps.setInt(1, goodsId);
			rs = ps.executeQuery();
			//方式1：获取rs中记录的条数
			if(rs.last()){
				int row = rs.getRow();
				rs.beforeFirst();//重置指针位置，回到第一条记录之前的位置
				result=new int[row];
			}
			//方式2：多一个查询，获取rs中记录的条数 count(*)

			int i=0;
			while (rs.next()){
				result[i++] = rs.getInt("type");
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}finally {
			JDBCUtils.close(rs, ps, conn);
		}
		return result;
	}

	/**
	 * 通过商品id查询推荐类型（方式2：多一个查询，获取rs中记录的条数 count(*)）
	 * @param goodsId 商品id
	 * @return 推荐类型数组
	 */
	public int[] queryRecommendTypeByGoodsId2(int goodsId) {
		int[] result = null;

		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		try{
			conn = JDBCUtils.getConnection();

			//方式2：多一个查询，获取rs中记录的条数 count(*)
			String sql = "select count(*) from recommend where goods_id = ?";
			ps = conn.prepareStatement(sql);
			ps.setInt(1, goodsId);
			rs = ps.executeQuery();
			if (rs.next()){
				int row = rs.getInt(1);
				result=new int[row];
			}

			sql = "select type from recommend where goods_id=?";
			ps = conn.prepareStatement(sql);
			ps.setInt(1, goodsId);
			rs = ps.executeQuery();

			int i=0;
			while (rs.next()){
				result[i++] = rs.getInt("type");
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}finally {
			JDBCUtils.close(rs, ps, conn);
		}
		return result;
	}
}
