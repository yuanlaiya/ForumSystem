package com.forum.api.controller;

import com.forum.common.result.Result;
import com.forum.service.api.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 */
@Tag(name = "文件管理")
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    @Operation(summary = "上传文件")
    public Result<String> uploadFile(
            @Parameter(description = "文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "桶名称") @RequestParam(defaultValue = "forum") String bucket) {
        String url = fileService.uploadFile(file, bucket);
        return Result.success(url);
    }

    @DeleteMapping
    @Operation(summary = "删除文件")
    public Result<Void> deleteFile(
            @Parameter(description = "桶名称") @RequestParam String bucket,
            @Parameter(description = "对象名称") @RequestParam String objectName) {
        fileService.deleteFile(bucket, objectName);
        return Result.success();
    }

    @GetMapping("/presigned-url")
    @Operation(summary = "获取预签名 URL")
    public Result<String> getPresignedUrl(
            @Parameter(description = "桶名称") @RequestParam String bucket,
            @Parameter(description = "对象名称") @RequestParam String objectName,
            @Parameter(description = "过期时间 (秒)") @RequestParam(defaultValue = "3600") Integer expiry) {
        String url = fileService.getPresignedUrl(bucket, objectName, expiry);
        return Result.success(url);
    }

    @GetMapping("/exist")
    @Operation(summary = "检查文件是否存在")
    public Result<Boolean> isFileExist(
            @Parameter(description = "桶名称") @RequestParam String bucket,
            @Parameter(description = "对象名称") @RequestParam String objectName) {
        boolean exist = fileService.isFileExist(bucket, objectName);
        return Result.success(exist);
    }
}
