package xyz.lcq12q.controller.order;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import xyz.lcq12q.service.IOrderService;
import xyz.lcq12q.service.impl.OrderServiceImpl;

import java.io.IOException;

/**
 * 后台删除订单：事务内先删订单项再删订单，带精准提示。
 */
@WebServlet("/admin/order_delete")
public class AdminOrderDeleteServlet extends HttpServlet {
	private final IOrderService orderService = new OrderServiceImpl();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setCharacterEncoding("UTF-8");
		res.setContentType("text/html;charset=UTF-8");

		String backUrl = req.getContextPath() + "/admin/order_list";
		int id;
		try {
			id = Integer.parseInt(req.getParameter("id").trim());
		} catch (Exception e) {
			writeAlert(res, "参数错误", backUrl);
			return;
		}

		int result = orderService.deleteOrder(id);
		if (result > 0) {
			res.sendRedirect(backUrl);
		} else if (result == 0) {
			writeAlert(res, "删除失败，订单不存在", backUrl);
		} else {
			writeAlert(res, "删除失败，请稍后重试", backUrl);
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		doGet(req, res);
	}

	private void writeAlert(HttpServletResponse res, String msg, String backUrl) throws IOException {
		res.getWriter().write("<script>alert('" + msg + "');window.location.href='" + backUrl + "';</script>");
	}
}
