package com.xhs.service.impl;

import com.xhs.common.enums.ResultCode;
import com.xhs.common.exception.BusinessException;
import com.xhs.service.FileService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    // 图片上传保存路径
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/upload/images/";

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

        // 3. 创建目录
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 4. 保存文件
        try {
            file.transferTo(new File(UPLOAD_DIR + fileName));
        } catch (IOException e) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        }

        // 5. 返回可访问路径（后面配合nginx或静态资源映射）
        return "/images/" + fileName;
    }
}