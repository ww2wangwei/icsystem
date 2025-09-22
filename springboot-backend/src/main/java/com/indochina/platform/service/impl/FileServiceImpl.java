package com.indochina.platform.service.impl;

import com.indochina.platform.common.exception.ApiException;
import com.indochina.platform.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 文件服务实现类
 */
@Service
public class FileServiceImpl implements FileService {

    @Value("${file.upload.path:uploads}")
    private String uploadPath;

    @Value("${file.access.url:http://localhost:8080/api/files}")
    private String fileAccessUrl;

    @Override
    public String uploadFile(MultipartFile file, String directory) throws IOException {
        // 检查文件是否为空
        if (file == null || file.isEmpty()) {
            throw new ApiException("上传文件不能为空");
        }

        // 获取文件名和扩展名
        String originalFilename = file.getOriginalFilename();
        String extension = StringUtils.getFilenameExtension(originalFilename);
        if (extension == null) {
            throw new ApiException("无法确定文件扩展名");
        }

        // 生成新的文件名
        String newFilename = UUID.randomUUID().toString() + "." + extension;

        // 按日期和目录创建文件夹
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String relativePath = directory + "/" + datePath;
        String absolutePath = uploadPath + "/" + relativePath;

        // 创建目录
        Path dirPath = Paths.get(absolutePath);
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        // 保存文件
        Path filePath = Paths.get(absolutePath, newFilename);
        file.transferTo(filePath.toFile());

        // 返回文件相对路径
        return relativePath + "/" + newFilename;
    }

    @Override
    public boolean deleteFile(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return false;
        }

        try {
            Path path = Paths.get(uploadPath, filePath);
            return Files.deleteIfExists(path);
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public String getFileUrl(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return null;
        }
        return fileAccessUrl + "/" + filePath;
    }
}