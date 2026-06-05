package com.xhs.service.impl;

import com.xhs.common.enums.ResultCode;
import com.xhs.common.exception.BusinessException;
import com.xhs.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Service
public class FileServiceImpl implements FileService {

    // 从配置文件注入上传路径，服务器部署时在 application.yml 中修改
    @Value("${app.upload.path:${user.dir}/upload/images}")
    private String uploadPath;

    @Override
    public String uploadImage(MultipartFile file) {
        // 1. 判断文件是否为空
        if (file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }

        // 2. 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String suffix = "";
        if (originalFilename != null && originalFilename.lastIndexOf(".") > 0) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String fileName = UUID.randomUUID() + suffix;

        // 3. 规范化路径并创建目录
        Path dirPath = Paths.get(uploadPath).toAbsolutePath().normalize();
        File dir = dirPath.toFile();
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (!created) {
                log.error("无法创建上传目录: {}", dirPath);
                throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
            }
        }

        // 4. 保存文件
        try {
            File destFile = new File(dir, fileName);
            file.transferTo(destFile);
            log.info("文件上传成功: {}", destFile.getAbsolutePath());
        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        }

        // 5. 返回可访问路径
        return "/images/" + fileName;
    }
}