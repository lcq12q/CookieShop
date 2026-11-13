package xyz.lcq12q.controller.order;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import xyz.lcq12q.bean.Order;
import xyz.lcq12q.bean.User;
import xyz.lcq12q.payment.PaymentResult;
import xyz.lcq12q.service.IOrderService;
import xyz.lcq12q.service.IPaymentService;
import xyz.lcq12q.service.impl.OrderServiceImpl;
import xyz.lcq12q.service.impl.PaymentServiceImpl;

import java.io.IOException;

/**
 * 提交支付：调用支付接口完成付款，成功则跳转支付成功页。
 *
 * <p>失败时回显错误信息并重新展示支付页（重新装载订单，便于页面渲染）。</p>
 */
@WebServlet("/order_pay_submit")
public class OrderPaySubmitServlet extends HttpServlet {

	private IPaymentService paymentService = new PaymentServiceImpl();
	private IOrderService orderService = new OrderServiceImpl();

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		HttpSession session = req.getSession();
		User user = (User) session.getAttribute("loginUser");
		if (user == null) {
			res.sendRedirect(req.getContextPath() + "/user_login.jsp");
			return;
		}

		int orderId, paytype;
		try {
			orderId = Integer.parseInt(req.getParameter("orderId"));
			paytype = Integer.parseInt(req.getParameter("paytype"));
		} catch (Exception e) {
			res.sendRedirect(req.getContextPath() + "/order_list");
			return;
		}
		if (paytype != 1 && paytype != 2) {
			paytype = 1;
		}

		PaymentResult result = paymentService.pay(orderId, paytype, user.getId());
		if (result.isSuccess()) {
			req.setAttribute("orderId", result.getOrderId());
			req.setAttribute("tradeNo", result.getTradeNo());
			req.setAttribute("amountText", String.format("%.2f", result.getAmount()));
			req.setAttribute("paytype", paytype);
			req.getRequestDispatcher("/order_pay_success.jsp").forward(req, res);
		} else {
			Order order = orderService.getOrderById(orderId);
			req.setAttribute("order", order);
			req.setAttribute("errorMsg", result.getMessage());
			req.getRequestDispatcher("/order_pay.jsp").forward(req, res);
		}
	}
}
