package com.forum.service.api;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务接口
 */
public interface FileService {

    /**
     * 上传文件到 MinIO
     * @param file 文件
     * @param bucket 桶名称
     * @return 文件访问 URL
     */
    String uploadFile(MultipartFile file, String bucket);

    /**
     * 删除 MinIO 文件
     * @param bucket 桶名称
     * @param objectName 对象名称
     */
    void deleteFile(String bucket, String objectName);

    /**
     * 获取文件的预签名 URL
     * @param bucket 桶名称
     * @param objectName 对象名称
     * @param expiry 过期时间 (秒)
     * @return 预签名 URL
     */
    String getPresignedUrl(String bucket, String objectName, Integer expiry);

    /**
     * 检查文件是否存在
     * @param bucket 桶名称
     * @param objectName 对象名称
     * @return 是否存在
     */
    boolean isFileExist(String bucket, String objectName);
}
