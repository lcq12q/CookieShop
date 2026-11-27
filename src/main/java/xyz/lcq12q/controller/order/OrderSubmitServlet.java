package xyz.lcq12q.controller.order;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import xyz.lcq12q.bean.Goods;
import xyz.lcq12q.bean.Order;
import xyz.lcq12q.bean.OrderItem;
import xyz.lcq12q.bean.User;
import xyz.lcq12q.service.IOrderService;
import xyz.lcq12q.service.IUserService;
import xyz.lcq12q.service.impl.OrderServiceImpl;
import xyz.lcq12q.service.impl.UserServiceImpl;
import xyz.lcq12q.utils.Cart;
import xyz.lcq12q.utils.CartItem;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 提交订单：将当前会话中的购物车结算成一张订单。
 *
 * <p>流程：校验登录 → 校验购物车非空 → 组装 Order/OrderItem →
 * 调用 {@code orderService.addOrder}（落 orders / orderitem 并扣减库存）→
 * 清空会话购物车 → 转发到结算成功页。</p>
 *
 * <p>若用户未登录则跳转到登录页；若购物车为空则回到购物车页。</p>
 */
@WebServlet("/order_submit")
public class OrderSubmitServlet extends HttpServlet {

	private IOrderService orderService = new OrderServiceImpl();
	private IUserService userService = new UserServiceImpl();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		// 下单必须先经过确认页（查看/编辑收货地址），不允许直接 GET 下单
		res.sendRedirect(req.getContextPath() + "/order_confirm.jsp");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		// 判断session中是否有登录用户和购物车
		HttpSession session = req.getSession();
		User loginUser = (User) session.getAttribute("loginUser");
		Cart cart = (Cart) session.getAttribute("cart");

		// 1. 必须登录才能下单（订单表使用 user_id 外键）
		if (loginUser == null) {
			req.setAttribute("errorMsg", "请先登录后再下单");
			res.sendRedirect(req.getContextPath() + "/user_login.jsp");
			return;
		}
		// 2. 购物车为空无法下单
		if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
			res.sendRedirect(req.getContextPath() + "/goods_cart.jsp");
			return;
		}

		// 3. 组装订单主表
		Order order = new Order();
		order.setTotal(cart.getTotalPrice());
		order.setAmount(cart.getTotalCount());
		order.setStatus(1);                       // 1:未付款
		order.setPaytype(1);                      // 1:支付宝（默认）
		// 收货信息：优先使用确认页表单提交的值；若未填写则回退到用户默认资料
		String orderName = trimTo(req.getParameter("name"), loginUser.getName());
		String orderPhone = trimTo(req.getParameter("phone"), loginUser.getPhone());
		String orderAddress = trimTo(req.getParameter("address"), loginUser.getAddress());
		order.setName(orderName);
		order.setPhone(orderPhone);
		order.setAddress(orderAddress);
		order.setDatetime(LocalDateTime.now());
		order.setUser(loginUser);

		// 3.1 若勾选“保存为默认收货地址”，把编辑后的地址回写到用户资料（session 中的 loginUser 即该对象引用，自动同步）
		if ("on".equals(req.getParameter("saveAddress"))) {
			loginUser.setName(orderName);
			loginUser.setPhone(orderPhone);
			loginUser.setAddress(orderAddress);
			userService.updateUserInfo(loginUser);
		}

		// 4. 组装订单项
		List<OrderItem> items = new ArrayList<>();
		for (CartItem ci : cart.getItems()) {
			OrderItem oi = new OrderItem();
			Goods g = ci.getGoods();
			oi.setGoods(g);
			oi.setAmount(ci.getQuantity());
			oi.setPrice(g.getPrice());
			oi.setOrder(order); // 设置所属订单（orderitem.order_id 外键）；同一对象引用，落库回填 id 后循环内即可读到
			items.add(oi);
		}
		order.setOrderItems(items);

		// 5. 落库（内部会逐条写入订单项并扣减库存）
		boolean success = orderService.addOrder(order);

		// 6. 成功则清空购物车并展示结果
		if (success) {
			session.removeAttribute("cart");
			req.setAttribute("order", order);
			// OrderDaoImpl.addOrder 落库后已将自增主键回填到 order.getId()
			req.setAttribute("orderId", order.getId());
			req.getRequestDispatcher("/order_success.jsp").forward(req, res);
		} else {
			req.setAttribute("errorMsg", "下单失败，请稍后再试");
			req.getRequestDispatcher("/goods_cart.jsp").forward(req, res);
		}
	}

	/**
	 * 若提交值非空则采用提交值，否则回退到默认资料。
	 */
	private static String trimTo(String value, String fallback) {
		return (value != null && !value.trim().isEmpty()) ? value.trim() : fallback;
	}
}
