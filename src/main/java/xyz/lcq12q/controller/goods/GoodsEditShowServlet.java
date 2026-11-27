package xyz.lcq12q.controller.goods;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import xyz.lcq12q.bean.Goods;
import xyz.lcq12q.bean.Type;
import xyz.lcq12q.service.IGoodsService;
import xyz.lcq12q.service.ITypeService;
import xyz.lcq12q.service.impl.GoodsServiceImpl;
import xyz.lcq12q.service.impl.TypeServiceImpl;

import java.io.IOException;
import java.util.List;

/**
 * 后台修改商品：回显商品数据到编辑页。
 */
@WebServlet("/admin/goods_editshow")
public class GoodsEditShowServlet extends HttpServlet {
	private final IGoodsService goodsService = new GoodsServiceImpl();
	private final ITypeService typeService = new TypeServiceImpl();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setCharacterEncoding("UTF-8");

		int id;
		try {
			id = Integer.parseInt(req.getParameter("id").trim());
		} catch (Exception e) {
			res.sendRedirect(req.getContextPath() + "/admin/goods_list");
			return;
		}

		Goods goods = goodsService.queryById(id);
		if (goods == null) {
			res.sendRedirect(req.getContextPath() + "/admin/goods_list");
			return;
		}

		List<Type> types = typeService.findAllType();
		req.setAttribute("goods", goods);
		req.setAttribute("types", types);
		req.getRequestDispatcher("/admin/goods_edit.jsp").forward(req, res);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		doGet(req, res);
	}
}
