package xyz.lcq12q.controller.order;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import xyz.lcq12q.bean.Order;
import xyz.lcq12q.service.IOrderService;
import xyz.lcq12q.service.impl.OrderServiceImpl;
import xyz.lcq12q.utils.Page;

import java.io.IOException;

/**
 * 后台订单管理列表：分页查询全部订单，支持按状态筛选。
 * status：0/空=全部，1=未付款，2=已付款，3=配送中，4=已完成
 */
@WebServlet("/admin/order_list")
public class AdminOrderList extends HttpServlet {
	private final IOrderService orderService = new OrderServiceImpl();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setCharacterEncoding("UTF-8");

		int pageNumber = parseInt(req.getParameter("pageNumber"), 1);
		if (pageNumber < 1) {
			pageNumber = 1;
		}

		int status = parseInt(req.getParameter("status"), 0);
		if (status < 0 || status > 4) {
			status = 0;
		}

		int pageSize = 10;
		Page<Order> p = orderService.queryAllOrders(status, pageNumber, pageSize);

		req.setAttribute("p", p);
		req.setAttribute("status", status);
		req.getRequestDispatcher("/admin/order_list.jsp").forward(req, res);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		doGet(req, res);
	}

	/** 安全解析整数，失败返回默认值 */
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
