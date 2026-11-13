package xyz.lcq12q.controller.order;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import xyz.lcq12q.bean.Order;
import xyz.lcq12q.bean.User;
import xyz.lcq12q.service.IOrderService;
import xyz.lcq12q.service.impl.OrderServiceImpl;

import java.io.IOException;

/**
 * 进入支付页：根据订单 id 展示订单信息与支付方式选择。
 *
 * <p>未登录、订单不存在或订单不属于当前用户时，均重定向回「我的订单」。</p>
 */
@WebServlet("/order_pay")
public class OrderPayServlet extends HttpServlet {

	private IOrderService orderService = new OrderServiceImpl();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		HttpSession session = req.getSession();
		User user = (User) session.getAttribute("loginUser");
		if (user == null) {
			res.sendRedirect(req.getContextPath() + "/user_login.jsp");
			return;
		}

		int orderId;
		try {
			orderId = Integer.parseInt(req.getParameter("orderId"));
		} catch (Exception e) {
			res.sendRedirect(req.getContextPath() + "/order_list");
			return;
		}

		Order order = orderService.getOrderById(orderId);
		// 订单不存在 / 不属于当前用户 → 回到订单列表
		if (order == null || order.getUser() == null || order.getUser().getId() != user.getId()) {
			res.sendRedirect(req.getContextPath() + "/order_list");
			return;
		}

		req.setAttribute("order", order);
		req.getRequestDispatcher("/order_pay.jsp").forward(req, res);
	}
}
