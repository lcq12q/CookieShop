package xyz.lcq12q.dao;

import java.sql.Connection;
import xyz.lcq12q.bean.Goods;

import java.util.List;

public interface IGoodsDao {
	/**
	 * 通过商品id修改商品库存
	 * @param conn 数据库连接
	 * @param id 商品id
	 * @param amount 修改的库存数量（正数表示增加，负数表示减少）
	 * @return 更新的行数，返回1表示更新成功，返回0表示更新失败，事务回滚（并安全库存扣减）
	 * @throws Exception 抛出异常
	 */
	int updateGoodsStock(Connection conn,int id,int amount) throws Exception;
	// 分页查询推荐类型商品，给type、pageNumber、pageSize，查询推荐类型商品
	List<Goods> queryByRecommendType(int type, int pageNumber, int pageSize);

	// 分页查询推荐类型商品的总记录数
	int queryByRecommendTypeCount(int type);

	// 通过推荐类型id，查询所有商品
	List<Goods> queryAllByRecommendId(int recommendId);

	Goods queryById(int id);

	int countByRecommendType(int type);

	// 根据关键词模糊查询商品列表（带分页）
	List<Goods> queryByKeyword(String keyword, int pageNumber, int pageSize);

	// 根据关键词查询商品总数
	int countByKeyword(String keyword);

	// 分页查询所有商品
	List<Goods> queryAll(int pageNumber, int pageSize);

	// 查询所有商品总数
	int countAll();

	// 根据类型id分页查询商品
	List<Goods> queryByTypeId(int typeId, int pageNumber, int pageSize);

	// 根据类型id查询商品总数
	int countByTypeId(int typeId);

	// 分页查询商品信息的总记录数
	int queryByTypeIdCount(int typeid);

	void updateGoods(Goods goods);

	// 添加商品
	boolean addGoods(Goods goods) throws Exception;

	/**
	 * 完整更新商品信息（名称/介绍/价格/库存/类目，图片可选更新）
	 * @return 更新行数
	 */
	int updateGoodsInfo(Goods goods) throws Exception;

	/**
	 * 删除商品：先清除推荐关联，再删商品。
	 * @return 1=成功，0=不存在，-1=该商品已有关联订单不可删除
	 */
	int deleteById(int id) throws Exception;
}