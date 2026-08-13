package com.lbx.utils;

import cn.hutool.core.util.IdUtil;
import com.lbx.config.properties.MinioProperties;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URI;

@Slf4j
@Service
@RequiredArgsConstructor
public class MinioService {
    private final MinioClient minioClient;
    private final MinioProperties minioProperties;

    /**
     * 上传文件（公有桶）
     *
     * @return 返回文件的完整公开访问 URL
     */
    public String uploadFile(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";

        // 使用 UUID 生成唯一文件名，防止重名冲突
        String objectName = IdUtil.fastSimpleUUID() + extension;

        // 合并了 try 块，更简洁
        try (InputStream inputStream = file.getInputStream()) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioProperties.getBucketName())
                            .object(objectName)
                            .stream(inputStream, file.getSize(), -1)
                            .contentType(file.getContentType()) // 必须指定类型，否则浏览器访问时一律变成下载
                            .build()
            );
            log.info("文件上传成功: {}", objectName);

            // 公有桶场景下，上传成功后直接返回相对路径给前端
            return "/" + minioProperties.getBucketName() + "/" + objectName;

        } catch (Exception e) {
            log.error("MinIO 上传文件失败", e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 删除文件
     * 注意：即便桶是公开读的，删除等写入操作依然需要验证，所以此代码与私有桶完全一致
     */
    public void deleteFile(String objectName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(minioProperties.getBucketName())
                            .object(objectName)
                            .build()
            );
            log.info("文件删除成功: {}", objectName);
        } catch (Exception e) {
            log.error("MinIO 删除文件失败", e);
            throw new RuntimeException("文件删除失败");
        }
    }

    public void deleteByFullUrl(String fullUrl) {
        try {
            // 1. 将完整链接解析为 URI 对象
            URI uri = new URI(fullUrl);

            // 2. 获取路径部分，结果为：/ratehub-bucket/a08f...jpg
            String path = uri.getPath();

            // 3. 构造前缀： /桶名/
            String prefix = "/" + minioProperties.getBucketName() + "/";

            // 4. 截取最终的 objectName
            if (path != null && path.startsWith(prefix)) {
                String objectName = path.substring(prefix.length());

                // 调用你的底层删除方法
                deleteFile(objectName);
            } else {
                throw new IllegalArgumentException("URL路径中未找到匹配的桶名");
            }
        } catch (Exception e) {
            throw new RuntimeException("解析URL失败: " + e.getMessage());
        }
    }
}
