package xyz.lcq12q.controller.goods;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import xyz.lcq12q.bean.Goods;
import xyz.lcq12q.bean.Type;
import xyz.lcq12q.service.IGoodsService;
import xyz.lcq12q.service.impl.GoodsServiceImpl;

import java.io.File;
import java.io.IOException;

/**
 * 后台修改商品：接收表单，图片可选更新（未上传则保留原图）。
 */
@WebServlet("/admin/goods_edit_submit")
@MultipartConfig(fileSizeThreshold = 1024 * 1024,
		maxFileSize = 1024 * 1024 * 5,
		maxRequestSize = 1024 * 1024 * 10)
public class GoodsEditSubmitServlet extends HttpServlet {
	private final IGoodsService goodsService = new GoodsServiceImpl();

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setCharacterEncoding("UTF-8");
		res.setContentType("text/html;charset=UTF-8");

		try {
			int id = Integer.parseInt(req.getParameter("id").trim());
			Goods goods = new Goods();
			goods.setId(id);
			goods.setName(req.getParameter("name"));
			goods.setIntro(req.getParameter("intro"));
			goods.setPrice(Double.parseDouble(req.getParameter("price")));
			goods.setStock(Integer.parseInt(req.getParameter("stock")));
			Type type = new Type();
			type.setId(Integer.parseInt(req.getParameter("typeid")));
			goods.setType(type);

			// 图片可选：只有重新上传才更新路径
			String realPath = req.getServletContext().getRealPath("/picture");
			File dir = new File(realPath);
			if (!dir.exists()) {
				dir.mkdirs();
			}
			goods.setCover(saveIfUploaded(req, "cover", realPath));
			goods.setImage1(saveIfUploaded(req, "image1", realPath));
			goods.setImage2(saveIfUploaded(req, "image2", realPath));

			boolean ok = goodsService.updateGoodsInfo(goods);
			if (ok) {
				res.getWriter().write("<script>alert('修改成功');window.location.href='"
						+ req.getContextPath() + "/admin/goods_list';</script>");
			} else {
				res.getWriter().write("<script>alert('修改失败');history.back();</script>");
			}
		} catch (NumberFormatException e) {
			res.getWriter().write("<script>alert('参数格式错误');history.back();</script>");
		} catch (Exception e) {
			e.printStackTrace();
			res.getWriter().write("<script>alert('修改失败：" + e.getMessage() + "');history.back();</script>");
		}
	}

	/** 若该字段上传了有效文件，则存盘并返回新路径；否则返回 null（保留原图） */
	private String saveIfUploaded(HttpServletRequest req, String field, String realPath) throws IOException, ServletException {
		Part part = req.getPart(field);
		if (part == null || part.getSize() <= 0) {
			return null;
		}
		String submitted = part.getSubmittedFileName();
		if (submitted == null || submitted.trim().isEmpty()) {
			return null;
		}
		int index = submitted.lastIndexOf(".");
		String ext = index >= 0 ? submitted.substring(index) : "";
		String newName = java.util.UUID.randomUUID().toString() + ext;
		part.write(realPath + File.separator + newName);
		return "/picture/" + newName;
	}
}
