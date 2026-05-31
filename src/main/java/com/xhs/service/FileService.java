package com.xhs.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    /**
     * 上传单张图片
     */
    String uploadImage(MultipartFile file);
}