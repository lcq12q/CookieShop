package xyz.lcq12q.controller.order;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import xyz.lcq12q.bean.Order;
import xyz.lcq12q.service.IOrderService;
import xyz.lcq12q.service.impl.OrderServiceImpl;

import java.io.IOException;

/**
 * 后台订单详情：按 id 查询订单（含下单用户与订单项），转发到详情页展示。
 */
@WebServlet("/admin/order_detail")
public class AdminOrderDetailServlet extends HttpServlet {
	private final IOrderService orderService = new OrderServiceImpl();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setCharacterEncoding("UTF-8");

		int orderId = -1;
		try {
			orderId = Integer.parseInt(req.getParameter("id"));
		} catch (Exception e) {
			// 参数非法，orderId 保持 -1
		}

		Order order = orderId > 0 ? orderService.getOrderDetail(orderId) : null;
		if (order == null) {
			req.setAttribute("errorMsg", "订单不存在或参数错误");
		}
		req.setAttribute("order", order);
		req.getRequestDispatcher("/admin/order_detail.jsp").forward(req, res);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		doGet(req, res);
	}
}
