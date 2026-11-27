package xyz.lcq12q.service.impl;

import jakarta.servlet.http.Part;
import xyz.lcq12q.service.IImageStorageService;

import java.io.File;
import java.util.UUID;

/**
 * 图片存储服务实现：保存到磁盘 + 删除旧文件 + UUID 命名。
 */
public class ImageStorageServiceImpl implements IImageStorageService {

	@Override
	public String saveImage(Part part, String uploadDir) {
		if (part == null || part.getSubmittedFileName() == null) {
			return null;
		}
		// 生成不重复的新文件名（UUID + 原扩展名），规则与添加商品保持一致
		String newName = getUUID(part.getSubmittedFileName());
		try {
			File dir = new File(uploadDir);
			if (!dir.exists()) {
				dir.mkdirs();
			}
			part.write(uploadDir + File.separator + newName);
			return newName;
		} catch (Exception e) {
			throw new RuntimeException("图片保存失败", e);
		}
	}

	@Override
	public boolean deleteImage(String oldPath, String uploadDir) {
		if (oldPath == null || oldPath.trim().isEmpty()) {
			return false;
		}
		// 数据库里存的是 /picture/xxx.jpg 这种相对路径，只取最后的文件名
		String fileName = oldPath;
		int slash = oldPath.lastIndexOf('/');
		if (slash >= 0) {
			fileName = oldPath.substring(slash + 1);
		} else {
			int backslash = oldPath.lastIndexOf('\\');
			if (backslash >= 0) {
				fileName = oldPath.substring(backslash + 1);
			}
		}
		if (fileName.isEmpty()) {
			return false;
		}
		File file = new File(uploadDir + File.separator + fileName);
		return file.exists() && file.delete();
	}

	/**
	 * 通过原文件名生成 UUID 新文件名（UUID + 原扩展名）
	 */
	private String getUUID(String fileName) {
		int index = fileName.lastIndexOf(".");
		String ext = index >= 0 ? fileName.substring(index) : "";
		return UUID.randomUUID().toString() + ext;
	}
}
