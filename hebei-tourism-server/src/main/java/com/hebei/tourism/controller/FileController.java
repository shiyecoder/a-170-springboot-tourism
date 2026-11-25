package com.hebei.tourism.controller;

import com.hebei.tourism.common.Result;
import com.hebei.tourism.util.FileUploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/file")
public class FileController {

    @Autowired
    private FileUploadUtil fileUploadUtil;

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        try {
            String path = fileUploadUtil.upload(file, "images");
            return Result.success(path);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
