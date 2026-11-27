package xyz.lcq12q.controller.goods;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import xyz.lcq12q.dao.IRecommendDao;
import xyz.lcq12q.dao.impl.RecommendDaoImpl;

import java.io.IOException;

/**
 * 后台商品推荐管理：把商品加入/移出 条幅(1)、热销(2)、新品(3) 推荐。
 *
 * <p>参数：id=商品ID，method=add|remove，typeTarget=推荐类型(1/2/3)，
 * pageNumber/type 用于操作后回到原来的列表位置。</p>
 */
@WebServlet("/admin/goods_recommend")
public class GoodsRecommendServlet extends HttpServlet {
	private final IRecommendDao recommendDao = new RecommendDaoImpl();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setCharacterEncoding("UTF-8");

		int id = parseInt(req.getParameter("id"), 0);
		String method = req.getParameter("method");
		int typeTarget = parseInt(req.getParameter("typeTarget"), 0);
		int pageNumber = parseInt(req.getParameter("pageNumber"), 1);
		int type = parseInt(req.getParameter("type"), 0);

		if (id > 0 && typeTarget >= 1 && typeTarget <= 3) {
			if ("add".equals(method)) {
				// 避免重复添加（联合主键冲突）
				int[] current = recommendDao.queryRecommendTypeByGoodsId(id);
				if (!contains(current, typeTarget)) {
					recommendDao.add(id, typeTarget);
				}
			} else if ("remove".equals(method)) {
				recommendDao.delete(id, typeTarget);
			}
		}

		res.sendRedirect(req.getContextPath() + "/admin/goods_list?pageNumber=" + pageNumber + "&type=" + type);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		doGet(req, res);
	}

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

	private boolean contains(int[] arr, int value) {
		if (arr == null) {
			return false;
		}
		for (int v : arr) {
			if (v == value) {
				return true;
			}
		}
		return false;
	}
}
