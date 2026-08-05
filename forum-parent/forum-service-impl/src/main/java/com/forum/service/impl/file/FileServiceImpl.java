package com.forum.service.impl.file;

import com.forum.common.exception.BusinessException;
import com.forum.service.api.FileService;
import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.errors.MinioException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

/**
 * 文件服务实现类 (MinIO)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final MinioClient minioClient;

    @Value("${minio.endpoint}")
    private String endpoint;

    @Override
    public String uploadFile(MultipartFile file, String bucket) {
        if (file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        try {
            // 检查 bucket 是否存在，不存在则创建
            if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
                minioClient.makeBucket(io.minio.MakeBucketArgs.builder().bucket(bucket).build());
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String objectName = UUID.randomUUID().toString().replace("-", "") + extension;

            // 上传文件
            try (InputStream inputStream = file.getInputStream()) {
                minioClient.putObject(
                        PutObjectArgs.builder()
                                .bucket(bucket)
                                .object(objectName)
                                .stream(inputStream, file.getSize(), -1)
                                .contentType(file.getContentType())
                                .build()
                );
            }

            String fileUrl = getFileUrl(bucket, objectName);
            log.info("文件上传成功，url={}", fileUrl);
            return fileUrl;

        } catch (IOException | MinioException | InvalidKeyException | NoSuchAlgorithmException e) {
            log.error("文件上传失败", e);
            throw new BusinessException("文件上传失败：" + e.getMessage());
        }
    }

    @Override
    public void deleteFile(String bucket, String objectName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .build()
            );
            log.info("文件删除成功，bucket={}, objectName={}", bucket, objectName);
        } catch (MinioException | InvalidKeyException | NoSuchAlgorithmException e) {
            log.error("文件删除失败", e);
            throw new BusinessException("文件删除失败：" + e.getMessage());
        }
    }

    @Override
    public String getPresignedUrl(String bucket, String objectName, Integer expiry) {
        try {
            String url = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .expiry(expiry)
                            .build()
            );
            log.debug("获取预签名 URL 成功，url={}", url);
            return url;
        } catch (MinioException | InvalidKeyException | NoSuchAlgorithmException e) {
            log.error("获取预签名 URL 失败", e);
            throw new BusinessException("获取文件访问链接失败：" + e.getMessage());
        }
    }

    @Override
    public boolean isFileExist(String bucket, String objectName) {
        try {
            // 通过尝试获取预签名 URL 来判断文件是否存在
            minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .expiry(1)
                            .build()
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 构建文件访问 URL
     */
    private String getFileUrl(String bucket, String objectName) {
        return String.format("%s/%s/%s", endpoint, bucket, objectName);
    }
}
