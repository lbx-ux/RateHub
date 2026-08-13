package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.utils.MinioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
@Slf4j
public class UploadController {
    private final MinioService minioService;

    @PostMapping("/avatar")
    public Result<String> upload(@RequestParam("file") MultipartFile image){
        String fileName = minioService.uploadFile(image);
         log.info("文件名为{}",fileName);
        return Result.success(fileName);
    }

    @PostMapping("/blog")
    public Result<String> uploadBlog(@RequestParam("file") MultipartFile image){
        String fileName = minioService.uploadFile(image);
        log.info("文件名为{}",fileName);
        return Result.success(fileName);
    }

    @GetMapping("/blog/delete")
    public Result<Void> delete(@RequestParam String name){
        log.info(name);
        minioService.deleteByFullUrl(name);
        return Result.success();
    }

}
