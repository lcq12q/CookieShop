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

@WebServlet("/admin/goods_add")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, // 1MB)
		maxFileSize = 1024 * 1024 * 5,      // 5MB
		maxRequestSize = 1024 * 1024 * 10)   // 10MB
public class AdminGoodsAddServlet extends HttpServlet {
	private IGoodsService goodsService = new GoodsServiceImpl();
	/**
	 * 处理GET请求，显示商品添加页面
	 */
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setCharacterEncoding("UTF-8");
		res.setContentType("text/html;charset=UTF-8");
		// 获取用户输入的数据
		try {
			String name = req.getParameter("name");
			String price = req.getParameter("price");
			String intro = req.getParameter("intro");
			String stock = req.getParameter("stock");
			String typeid = req.getParameter("typeid");

			// 获取上传的文件（Part 对象，负责写磁盘）
			Part coverPart = req.getPart("cover");
			Part image1Part = req.getPart("image1");
			Part image2Part = req.getPart("image2");

			// 生成不重复的新文件名（UUID + 原扩展名），用于数据库存储和写磁盘
			String coverName = getUUID(coverPart.getSubmittedFileName());
			String image1Name = getUUID(image1Part.getSubmittedFileName());
			String image2Name = getUUID(image2Part.getSubmittedFileName());

			// 封装到Goods对象中
			Goods goods = new Goods();
			goods.setName(name);
			goods.setPrice(Double.parseDouble(price));
			goods.setIntro(intro);
			goods.setStock(Integer.parseInt(stock));
			Type type = new Type();
			type.setId(Integer.parseInt(typeid));
			goods.setType(type);
			goods.setCover("/picture/" + coverName);
			goods.setImage1("/picture/" + image1Name);
			goods.setImage2("/picture/" + image2Name);

			// 获取picture的绝对路径，确保目录存在后写文件
			String realPath = req.getServletContext().getRealPath("/picture");
			File dir = new File(realPath);
			if (!dir.exists()) {
				dir.mkdirs();
			}
			coverPart.write(realPath + File.separator + coverName);
			image1Part.write(realPath + File.separator + image1Name);
			image2Part.write(realPath + File.separator + image2Name);

			// 调用业务逻辑层方法添加商品
			boolean result = goodsService.addGoods(goods);
			if (result) {
				res.getWriter().write("<script>alert('商品添加成功');window.location.href='goods_list';</script>");
			} else {
				res.getWriter().write("<script>alert('商品添加失败');window.location.href='goods_add.jsp';</script>");
			}
		} catch (NumberFormatException e) {
			throw new RuntimeException(e);
		} catch (IOException e) {
			throw new RuntimeException(e);
		} catch (Exception e) {
			e.printStackTrace();
			req.setAttribute("msg",e.getMessage());
			req.getRequestDispatcher("/admin/goods_add.jsp").forward(req,res);
		}
	}

	/**
	 * 通过文件名称，生成一个UUID，作为文件名称 生成不重复的文件名（UUID + 原扩展名）
	 * @param fileName 原文件名
	 * @return 新文件名
	 */
	private String getUUID(String fileName) {
		// 获取文件后缀名
		int index = fileName.lastIndexOf(".");
		// 生成一个UUID
		String uuid = fileName.substring(index);
		return java.util.UUID.randomUUID().toString() + uuid;
	}
}
