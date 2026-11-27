package xyz.lcq12q.dao.impl;

import junit.framework.TestCase;
import org.junit.Test;
import xyz.lcq12q.bean.Goods;
import xyz.lcq12q.bean.Type;
import xyz.lcq12q.dao.IGoodsDao;
import xyz.lcq12q.dao.ITypeDao;

import static org.junit.Assert.assertTrue;   // 静态导入，不再 extends TestCase

public class GoodsDaoImplTest extends TestCase {
	private IGoodsDao goodsDao = new GoodsDaoImpl();
	private ITypeDao typeDao = new TypeDaoImpl();

	@Test
	public void testAddGoods() throws Exception {
		Goods goods = new Goods();
		goods.setName("测试商品");
		goods.setPrice(99.99);
		goods.setStock(100);
		Type type = typeDao.findById(3);
		goods.setType(type);

		goods.setIntro("这是一个测试商品");
		goods.setCover("/picture/test2503.jpg");
		goods.setImage1("/picture/test2503.jpg");
		goods.setImage2("/picture/test2503.jpg");
		boolean result = goodsDao.addGoods(goods);

		System.out.println("添加商品结果: " + result);
		assertTrue(result);
		assertEquals(true, result);
	}
}