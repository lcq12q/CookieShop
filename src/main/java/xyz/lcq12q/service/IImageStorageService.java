package xyz.lcq12q.service;

import jakarta.servlet.http.Part;

/**
 * 图片存储服务：负责把上传的图片保存到磁盘、删除旧图片、生成不重复文件名。
 * 把文件 IO 逻辑从 Servlet 中抽离，便于复用和测试。
 */
public interface IImageStorageService {

	/**
	 * 保存上传的图片到指定目录，返回生成的新文件名（不含路径）。
	 *
	 * @param part      上传的文件Part
	 * @param uploadDir 上传目录的绝对路径
	 * @return 新文件名（UUID + 原扩展名）
	 */
	String saveImage(Part part, String uploadDir);

	/**
	 * 删除指定目录下的图片。传入的 oldPath 是数据库中存的相对路径（如 /picture/xxx.jpg），
	 * 方法内部只取文件名拼到 uploadDir 下删除，避免路径穿越和前缀不一致问题。
	 *
	 * @param oldPath   数据库中存的图片相对路径
	 * @param uploadDir 上传目录的绝对路径
	 * @return 删除成功返回 true，文件不存在或失败返回 false
	 */
	boolean deleteImage(String oldPath, String uploadDir);
}
