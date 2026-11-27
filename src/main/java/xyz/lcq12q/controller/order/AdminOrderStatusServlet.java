package xyz.lcq12q.controller.order;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import xyz.lcq12q.service.IOrderService;
import xyz.lcq12q.service.impl.OrderServiceImpl;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 后台修改订单状态（1未付款 / 2已付款 / 3配送中 / 4已完成）。
 *
 * <p>与前台支付链路不同：管理员可操作任意订单，且只改状态、
 * 不改写支付方式（支付方式由用户下单时决定）。</p>
 *
 * <p>操作后跳回原筛选 Tab 与页码，避免管理员丢失当前浏览位置。</p>
 */
@WebServlet("/admin/order_status")
public class AdminOrderStatusServlet extends HttpServlet {
	private final IOrderService orderService = new OrderServiceImpl();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setCharacterEncoding("UTF-8");

		// 跳转回原列表位置：筛选 Tab + 页码
		int filterStatus = parseInt(req.getParameter("status"), 0);
		int pageNumber = parseInt(req.getParameter("pageNumber"), 1);
		String backUrl = req.getContextPath() + "/admin/order_list?status=" + filterStatus
				+ "&pageNumber=" + pageNumber;

		int id = parseInt(req.getParameter("id"), 0);
		int newStatus = parseInt(req.getParameter("newStatus"), 0);

		// 白名单校验：状态只能是 1~4，杜绝非法值写进数据库
		if (id <= 0 || newStatus < 1 || newStatus > 4) {
			res.sendRedirect(backUrl + "&error=" + enc("参数错误，状态修改失败"));
			return;
		}

		int rows = orderService.updateOrderStatus(id, newStatus);
		if (rows > 0) {
			res.sendRedirect(backUrl + "&msg=" + enc("订单 #" + id + " 状态已改为【" + statusText(newStatus) + "】"));
		} else {
			res.sendRedirect(backUrl + "&error=" + enc("修改失败，订单可能不存在"));
		}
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

	private String statusText(int status) {
		switch (status) {
			case 1: return "未付款";
			case 2: return "已付款";
			case 3: return "配送中";
			case 4: return "已完成";
			default: return "未知";
		}
	}

	/** URL 参数中的中文需要编码 */
	private String enc(String text) {
		return URLEncoder.encode(text, StandardCharsets.UTF_8);
	}
}
