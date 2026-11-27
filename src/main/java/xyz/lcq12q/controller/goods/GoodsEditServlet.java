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
import xyz.lcq12q.service.IImageStorageService;
import xyz.lcq12q.service.impl.GoodsServiceImpl;
import xyz.lcq12q.service.impl.ImageStorageServiceImpl;

import java.io.File;
import java.io.IOException;

@WebServlet("/admin/goods_edit")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, // 1MB)
		maxFileSize = 1024 * 1024 * 5,      // 5MB
		maxRequestSize = 1024 * 1024 * 10)   // 10MB
public class GoodsEditServlet extends HttpServlet {
	private IGoodsService goodsService = new GoodsServiceImpl();
	private IImageStorageService imageStorageService = new ImageStorageServiceImpl();   // 图片存储服务
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.setCharacterEncoding("UTF-8");
		res.setContentType("text/html;charset=UTF-8");
		try {
			// 1.先从数据库查出旧商品
			// 1.获取表单数据
			int goodsId = Integer.parseInt(req.getParameter("id"));
			Goods old = goodsService.queryById(goodsId);

			// 获取请求参数
			String name = req.getParameter("name");
			double price = Double.parseDouble(req.getParameter("price"));
			String intro = req.getParameter("intro");
			int stock = Integer.parseInt(req.getParameter("stock"));
			int typeid = Integer.parseInt(req.getParameter("typeid"));

			// 封装到Goods对象中
			Goods goods = new Goods();
			goods.setId(goodsId);
			goods.setName(name);
			goods.setPrice(price);
			goods.setIntro(intro);
			goods.setStock(stock);
			Type type = new Type(); // 创建Type对象并设置id
			type.setId(typeid);
			goods.setType(type);

			// 2.默认保留旧图片路径
			goods.setCover(old.getCover());
			goods.setImage1(old.getImage1());
			goods.setImage2(old.getImage2());

			// 3.只有用户真正选择了新文件才覆盖路径
			String path = req.getServletContext().getRealPath("/");  // 获取项目根目录的绝对路径
			// 用 File.separator 拼接，避免 getRealPath 结尾斜杠有无导致的路径错误
			String upload_dir = path + (path.endsWith(File.separator) ? "" : File.separator) + "picture";  // 上传目录
			System.out.println("realPath: " + upload_dir);
			// 处理文件上传逻辑
			Part coverFile = req.getPart("coverFile");
			if (hasUploadedFile(coverFile)) {
				goods.setCover("/picture/" + imageStorageService.saveImage(coverFile, upload_dir));
				imageStorageService.deleteImage(old.getCover(), upload_dir);  // 删除旧图片
			}
			Part image1File = req.getPart("image1File");
			if (hasUploadedFile(image1File)) {
				goods.setImage1("/picture/" + imageStorageService.saveImage(image1File, upload_dir));
				imageStorageService.deleteImage(old.getImage1(), upload_dir);  // 删除旧图片
			}
			Part image2File = req.getPart("image2File");
			if (hasUploadedFile(image2File)) {
				goods.setImage2("/picture/" + imageStorageService.saveImage(image2File, upload_dir));
				imageStorageService.deleteImage(old.getImage2(), upload_dir);  // 删除旧图片
			}

			// 4.调用业务层方法，修改商品
			boolean result = goodsService.updateGoodsInfo(goods);
			if (result) {
				System.out.println("success");
				// 修改成功，跳转到商品列表页
				req.setAttribute("msg", "商品修改成功");
				req.getRequestDispatcher("goods_edit.jsp").forward(req, res);
			} else {
				System.out.println("fail");
				// 修改失败，跳转回编辑页
				req.setAttribute("msg", "商品修改失败");
				req.getRequestDispatcher("goods_edit.jsp").forward(req, res);
			}
		} catch (Exception e) {
			System.out.println("error");
			System.out.println("发生异常：" + e.getMessage());
			e.printStackTrace();
			req.setAttribute("msg",e.getMessage());
			req.getRequestDispatcher("goods_edit.jsp").forward(req,res);
		}
	}
	// 判断Part对象是否包含上传的文件
	private boolean hasUploadedFile(Part part) {
		if (part == null) {
			return false;
		}
		String fileName = part.getSubmittedFileName();
		return fileName != null && !fileName.isEmpty() && part.getSize() > 0;
	}
}