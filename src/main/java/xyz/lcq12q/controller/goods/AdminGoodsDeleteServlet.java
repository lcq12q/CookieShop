package xyz.lcq12q.controller.goods;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import xyz.lcq12q.service.IGoodsService;
import xyz.lcq12q.service.impl.GoodsServiceImpl;

import java.io.IOException;

/**
 * 后台删除商品：先清推荐关联，若商品已关联订单则拒绝删除并给出提示。
 */
@WebServlet("/admin/goods_delete")
public class AdminGoodsDeleteServlet extends HttpServlet {
	private final IGoodsService goodsService = new GoodsServiceImpl();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setCharacterEncoding("UTF-8");
		res.setContentType("text/html;charset=UTF-8");

		int id;
		try {
			id = Integer.parseInt(req.getParameter("id").trim());
		} catch (Exception e) {
			writeAlert(res, "参数错误", backUrl(req));
			return;
		}

		int result = goodsService.deleteById(id);
		if (result > 0) {
			res.sendRedirect(req.getContextPath() + "/admin/goods_list");
		} else if (result == -1) {
			writeAlert(res, "该商品已有关联订单，无法删除", backUrl(req));
		} else {
			writeAlert(res, "删除失败，商品可能不存在", backUrl(req));
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		doGet(req, res);
	}

	private void writeAlert(HttpServletResponse res, String msg, String backUrl) throws IOException {
		res.getWriter().write("<script>alert('" + msg + "');window.location.href='" + backUrl + "';</script>");
	}

	private String backUrl(HttpServletRequest req) {
		return req.getContextPath() + "/admin/goods_list";
	}
}
