package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.utils.MinioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "文件上传管理", description = "基于 MinIO 的头像上传、日记图片上传与图片删除接口")
@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
@Slf4j
public class UploadController {
    private final MinioService minioService;

    @Operation(summary = "上传用户头像", description = "上传用户头像至 MinIO 对象存储并返回访问 URL")
    @PostMapping(value = "/avatar", consumes = "multipart/form-data")
    public Result<String> upload(@Parameter(description = "头像图片文件", required = true) @RequestParam("file") MultipartFile image) {
        String fileName = minioService.uploadFile(image);
        log.info("上传头像文件名为: {}", fileName);
        return Result.success(fileName);
    }

    @Operation(summary = "上传日记图片", description = "上传探店日记图片至 MinIO 对象存储并返回访问 URL")
    @PostMapping(value = "/blog", consumes = "multipart/form-data")
    public Result<String> uploadBlog(@Parameter(description = "日记配图文件", required = true) @RequestParam("file") MultipartFile image) {
        String fileName = minioService.uploadFile(image);
        log.info("上传日记配图文件名为: {}", fileName);
        return Result.success(fileName);
    }

    @Operation(summary = "删除图片文件", description = "根据图片的完整 URL 从 MinIO 中移除对应文件")
    @GetMapping("/blog/delete")
    public Result<Void> delete(@Parameter(description = "待删除图片的完整 URL", example = "http://localhost:9000/ratehub/blog/xxx.jpg", required = true) @RequestParam String name) {
        log.info("删除文件: {}", name);
        minioService.deleteByFullUrl(name);
        return Result.success();
    }

}
