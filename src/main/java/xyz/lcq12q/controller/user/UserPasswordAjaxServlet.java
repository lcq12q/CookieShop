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
 * 前台"个人中心"修改密码（AJAX 接口）。
 * 接收 oldPassword / newPassword / confirmPassword，校验后调用 resetPassword 更新，
 * 返回 JSON（{success,msg}），由页面用 jQuery 异步提交、无刷新提示。
 */
@WebServlet("/user_pwd_ajax")
public class UserPasswordAjaxServlet extends HttpServlet {

	private IUserService userService = new UserServiceImpl();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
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

		String oldPassword = safeTrim(req.getParameter("oldPassword"));
		String newPassword = safeTrim(req.getParameter("newPassword"));
		String confirmPassword = safeTrim(req.getParameter("confirmPassword"));

		// 1. 基本校验
		if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
			writeJson(res, false, "请填写完整密码信息");
			return;
		}
		if (!newPassword.equals(confirmPassword)) {
			writeJson(res, false, "两次输入的新密码不一致");
			return;
		}
		if (newPassword.equals(oldPassword)) {
			writeJson(res, false, "新密码不能与原密码相同");
			return;
		}

		// 2. 校验原密码（用 session 中的用户名重新查库确认，避免会话密码过期）
		User verify = userService.login(loginUser.getUsername(), oldPassword);
		if (verify == null) {
			writeJson(res, false, "原密码错误");
			return;
		}

		// 3. 更新密码（仅用会话中的 id，防止越权）
		int rows = userService.resetPassword(loginUser.getId(), newPassword);
		if (rows > 0) {
			// 同步会话中的密码，保证后续逻辑一致
			loginUser.setPassword(newPassword);
			session.setAttribute("loginUser", loginUser);
			writeJson(res, true, "密码修改成功");
		} else {
			writeJson(res, false, "密码修改失败，请稍后再试");
		}
	}

	/** 写出 JSON 响应，统一 UTF-8 编码 */
	private static void writeJson(HttpServletResponse res, boolean success, String msg) throws IOException {
		res.setContentType("application/json;charset=UTF-8");
		res.setCharacterEncoding("UTF-8");
		res.getWriter().write("{\"success\":" + success + ",\"msg\":\"" + msg + "\"}");
	}

	private static String safeTrim(String value) {
		return (value == null) ? "" : value.trim();
	}
}
