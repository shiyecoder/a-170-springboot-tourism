package com.hebei.tourism.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@Component
public class FileUploadUtil {

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 上传文件
     * @param file 文件
     * @param subDir 子目录(如: scenic, hotel, avatar等)
     * @return 文件访问路径
     */
    public String upload(MultipartFile file, String subDir) throws IOException {
        // 校验文件
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new RuntimeException("文件名不能为空");
        }

        // 校验文件类型
        String suffix = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        if (!".jpg".equals(suffix) && !".jpeg".equals(suffix) && !".png".equals(suffix)) {
            throw new RuntimeException("仅支持JPG、JPEG、PNG格式图片");
        }

        // 校验文件大小(5MB)
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new RuntimeException("图片大小不能超过5MB");
        }

        // 生成文件名: 时间戳+UUID
        String datePath = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String newFileName = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8) + suffix;

        // 创建目录
        String dirPath = uploadPath + subDir + "/" + datePath + "/";
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 保存文件
        File destFile = new File(dirPath + newFileName);
        file.transferTo(destFile);

        // 返回相对路径
        return "/upload/" + subDir + "/" + datePath + "/" + newFileName;
    }

    /**
     * 删除文件
     */
    public boolean delete(String filePath) {
        if (filePath == null || filePath.isEmpty()) return false;
        String fullPath = uploadPath + filePath.replace("/upload/", "");
        File file = new File(fullPath);
        if (file.exists()) {
            return file.delete();
        }
        return false;
    }
}
