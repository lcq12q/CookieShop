package xyz.lcq12q.controller.user;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import xyz.lcq12q.bean.User;
import xyz.lcq12q.service.IUserService;
import xyz.lcq12q.service.impl.UserServiceImpl;

import java.io.IOException;

/**
 * 前台"个人中心"资料更新（AJAX 接口）。
 * 接收表单参数，更新后返回 JSON（{success,msg}），由页面用 jQuery 异步提交、无刷新提示。
 * 不再做整页重定向。
 */
@WebServlet("/user_update")
public class UserInfoUpdateServlet extends HttpServlet {

	private IUserService userService = new UserServiceImpl();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
		// 不允许直接 GET 提交，统一跳回个人中心
		res.sendRedirect(req.getContextPath() + "/user_center.jsp");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		HttpSession session = req.getSession(false);
		User loginUser = (session != null) ? (User) session.getAttribute("loginUser") : null;
		if (loginUser == null) {
			writeJson(res, false, "请先登录");
			return;
		}

		// 仅从会话取 id，避免前端传入 id 导致越权修改他人资料
		String name = trimTo(req.getParameter("name"), loginUser.getName());
		String phone = trimTo(req.getParameter("phone"), loginUser.getPhone());
		String address = trimTo(req.getParameter("address"), loginUser.getAddress());
		String email = trimTo(req.getParameter("email"), loginUser.getEmail());

		User user = new User();
		user.setId(loginUser.getId());
		user.setName(name);
		user.setPhone(phone);
		user.setAddress(address);
		user.setEmail(email);

		int rows = userService.updateUserInfo(user);

		if (rows > 0) {
			// 同步会话中的登录用户，使页面顶栏与后续订单立即生效
			loginUser.setName(name);
			loginUser.setPhone(phone);
			loginUser.setAddress(address);
			loginUser.setEmail(email);
			session.setAttribute("loginUser", loginUser);
			writeJson(res, true, "资料已更新成功");
		} else {
			writeJson(res, false, "更新失败，请稍后再试");
		}
	}

	/** 写出 JSON 响应，统一 UTF-8 编码 */
	private static void writeJson(HttpServletResponse res, boolean success, String msg) throws IOException {
		res.setContentType("application/json;charset=UTF-8");
		res.setCharacterEncoding("UTF-8");
		res.getWriter().write("{\"success\":" + success + ",\"msg\":\"" + msg + "\"}");
	}

	private static String trimTo(String value, String fallback) {
		return (value != null && !value.trim().isEmpty()) ? value.trim() : fallback;
	}
}
