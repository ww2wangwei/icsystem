package com.indochina.platform.controller;

import com.indochina.platform.common.R;
import com.indochina.platform.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/files")
public class FileController {

    @Autowired
    private FileService fileService;

    /**
     * 上传文件
     * @param file 文件
     * @param directory 目录（可选，默认为common）
     * @return 上传结果
     */
    @PostMapping("/upload")
    public R<Map<String, String>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "directory", defaultValue = "common") String directory) {
        try {
            // 上传文件
            String filePath = fileService.uploadFile(file, directory);
            
            // 获取文件URL
            String fileUrl = fileService.getFileUrl(filePath);
            
            // 返回结果
            Map<String, String> result = new HashMap<>();
            result.put("filePath", filePath);
            result.put("fileUrl", fileUrl);
            
            return R.success(result, "文件上传成功");
        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            return R.failed("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 删除文件
     * @param filePath 文件路径
     * @return 删除结果
     */
    @DeleteMapping("/delete")
    public R<Void> deleteFile(@RequestParam("filePath") String filePath) {
        boolean result = fileService.deleteFile(filePath);
        if (result) {
            return R.success(null, "文件删除成功");
        } else {
            return R.failed("文件删除失败");
        }
    }
}