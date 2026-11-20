package xyz.lcq12q.controller.user;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/user_logout")
public class UserLogoutServlet extends HttpServlet {
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		HttpSession session = req.getSession(false); // 获取当前会话，如果没有则返回 null
		if (session != null) {
			session.removeAttribute("loginUser"); // 移除登录用户信息
			session.invalidate(); // 销毁会话，清除所有属性
		}
		// 重定向到登录页面
		res.sendRedirect("index");
	}
}
