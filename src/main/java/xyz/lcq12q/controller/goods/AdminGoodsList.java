package xyz.lcq12q.controller.goods;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import xyz.lcq12q.bean.Goods;
import xyz.lcq12q.dao.IRecommendDao;
import xyz.lcq12q.dao.impl.RecommendDaoImpl;
import xyz.lcq12q.service.IGoodsService;
import xyz.lcq12q.service.impl.GoodsServiceImpl;
import xyz.lcq12q.utils.Page;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/admin/goods_list")
public class AdminGoodsList extends HttpServlet {
	private final IGoodsService goodsService = new GoodsServiceImpl();
	private final IRecommendDao recommendDao = new RecommendDaoImpl();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setCharacterEncoding("UTF-8");

		// 安全解析 pageNumber，默认第 1 页
		int pageNumber = parseInt(req.getParameter("pageNumber"), 1);
		if (pageNumber < 1) {
			pageNumber = 1;
		}

		// type：0/空=全部商品，1=条幅推荐，2=热销推荐，3=新品推荐
		int type = parseInt(req.getParameter("type"), 0);
		int pageSize = 8;

		Page<Goods> p;
		if (type == 1 || type == 2 || type == 3) {
			p = goodsService.queryByRecommendType(type, pageNumber, pageSize);
		} else {
			type = 0;
			p = goodsService.queryAll(pageNumber, pageSize);
		}

		// 给每个商品查询其推荐类型，供列表页决定"加入/移出"按钮
		Map<Integer, int[]> recommendMap = new HashMap<>();
		for (Goods g : p.getList()) {
			recommendMap.put(g.getId(), recommendDao.queryRecommendTypeByGoodsId(g.getId()));
		}
		req.setAttribute("recommendMap", recommendMap);

		req.setAttribute("p", p);
		req.setAttribute("type", type);
		req.getRequestDispatcher("/admin/goods_list.jsp").forward(req, res);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		doGet(req, res);
	}

	/** 安全解析整数，解析失败返回默认值 */
	private int parseInt(String value, int defaultValue) {
		if (value != null && !value.trim().isEmpty()) {
			try {
				return Integer.parseInt(value.trim());
			} catch (NumberFormatException e) {
				return defaultValue;
			}
		}
		return defaultValue;
	}
}
