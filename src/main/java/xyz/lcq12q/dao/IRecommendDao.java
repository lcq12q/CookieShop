package xyz.lcq12q.dao;

//商品推荐类型数据访问接口
public interface IRecommendDao {
	/**
	 * 添加商品推荐
	 * @param goodsId 商品id
	 * @param type 推荐类型
	 * @return 受影响的行数
	 */
	int add(int goodsId, int type);
	/**
	 * 删除商品推荐
	 * @param goodsId 商品id
	 * @param type 推荐类型
	 * @return 受影响的行数
	 */
	int delete(int goodsId, int type);
	/**
	 * 通过商品id，查询商品的推荐类型
	 * @param id 商品id
	 * @return 推荐类型数组
	 */
	int[] queryRecommendTypeByGoodsId(int id);

}
