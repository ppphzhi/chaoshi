package com.campus.market.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.campus.market.config.OssProperties;
import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.ImageRecordMapper;
import com.campus.market.model.ImageRecord;
import com.campus.market.model.ImageUploadResult;
import com.campus.market.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ImageStorageService {
    private static final long MAX_SIZE = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_SUFFIX = new HashSet<>(Arrays.asList(".jpg", ".jpeg", ".png", ".webp"));

    private final OssProperties ossProperties;
    private final ImageRecordMapper imageRecordMapper;
    private final Map<Long, List<Long>> uploadWindows = new ConcurrentHashMap<>();

    @Value("${app.upload-dir}")
    private String uploadDir;

    public ImageStorageService(OssProperties ossProperties, ImageRecordMapper imageRecordMapper) {
        this.ossProperties = ossProperties;
        this.imageRecordMapper = imageRecordMapper;
    }

    public ImageUploadResult upload(MultipartFile file, User user, String scene, Long goodsId, Long evaluateId) throws IOException {
        validate(file, user.getId());
        String suffix = suffix(file.getOriginalFilename());
        String objectName = buildObjectName(user, scene, goodsId, evaluateId, suffix);
        if (Boolean.TRUE.equals(ossProperties.getEnabled())) {
            uploadToOss(file, objectName);
        } else {
            saveLocal(file, objectName);
        }
        ImageRecord record = new ImageRecord();
        record.setObjectName(objectName);
        record.setUploadUserId(user.getId());
        record.setGoodsId(goodsId);
        record.setEvaluateId(evaluateId);
        record.setScene(scene);
        imageRecordMapper.insert(record);
        return new ImageUploadResult(objectName, Boolean.TRUE.equals(ossProperties.getEnabled()) ? "/images/sign?objectName=" + objectName : "/uploads/" + objectName);
    }

    public URL signedUrl(String objectName) {
        if (!Boolean.TRUE.equals(ossProperties.getEnabled())) {
            return null;
        }
        assertOssConfigured();
        OSS oss = client();
        try {
            Date expiration = new Date(System.currentTimeMillis() + ossProperties.getSignedUrlExpireSeconds() * 1000);
            return oss.generatePresignedUrl(ossProperties.getBucketName(), objectName, expiration);
        } finally {
            oss.shutdown();
        }
    }

    public File localFile(String objectName) {
        File root = new File(uploadDir).getAbsoluteFile();
        File target = new File(root, objectName).getAbsoluteFile();
        if (!target.getPath().startsWith(root.getPath())) {
            throw new BusinessException("非法图片路径");
        }
        return target;
    }

    private void validate(MultipartFile file, Long userId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择图片文件");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BusinessException("单张图片不能超过5MB");
        }
        String suffix = suffix(file.getOriginalFilename());
        if (!ALLOWED_SUFFIX.contains(suffix)) {
            throw new BusinessException("仅支持 jpg、png、webp 图片");
        }
        long now = System.currentTimeMillis();
        uploadWindows.compute(userId, (id, list) -> {
            List<Long> current = list == null ? new ArrayList<>() : list;
            current.removeIf(t -> now - t > 60_000);
            if (current.size() >= 6) {
                throw new BusinessException("上传过于频繁，请稍后再试");
            }
            current.add(now);
            return current;
        });
    }

    private String buildObjectName(User user, String scene, Long goodsId, Long evaluateId, String suffix) {
        String campusNo = StringUtils.hasText(user.getCampusNo()) ? user.getCampusNo() : String.valueOf(user.getId());
        String normalizedScene = StringUtils.hasText(scene) ? scene : "goods";
        String dir;
        if ("avatar".equals(normalizedScene)) {
            dir = "student/" + campusNo + "/avatar/";
        } else if ("evaluate".equals(normalizedScene)) {
            dir = "student/" + campusNo + "/evaluate/" + (evaluateId == null ? "pending" : evaluateId) + "/";
        } else if ("feedback".equals(normalizedScene)) {
            dir = "student/" + campusNo + "/feedback/";
        } else {
            dir = "student/" + campusNo + "/goods/" + (goodsId == null ? "pending" : goodsId) + "/";
        }
        return dir + UUID.randomUUID().toString().replace("-", "") + suffix;
    }

    private void uploadToOss(MultipartFile file, String objectName) throws IOException {
        assertOssConfigured();
        OSS oss = client();
        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(file.getContentType());
            oss.putObject(ossProperties.getBucketName(), objectName, file.getInputStream(), metadata);
        } finally {
            oss.shutdown();
        }
    }

    private void saveLocal(MultipartFile file, String objectName) throws IOException {
        File target = localFile(objectName);
        File parent = target.getParentFile();
        if (!parent.exists()) {
            parent.mkdirs();
        }
        Files.copy(file.getInputStream(), target.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }

    private OSS client() {
        return new OSSClientBuilder().build(ossProperties.getEndpoint(), ossProperties.getAccessKeyId(), ossProperties.getAccessKeySecret());
    }

    private void assertOssConfigured() {
        if (!StringUtils.hasText(ossProperties.getEndpoint()) || !StringUtils.hasText(ossProperties.getBucketName()) || !StringUtils.hasText(ossProperties.getAccessKeyId()) || !StringUtils.hasText(ossProperties.getAccessKeySecret())) {
            throw new BusinessException("OSS配置不完整");
        }
    }

    private String suffix(String filename) {
        String original = filename == null ? "" : filename;
        int index = original.lastIndexOf('.');
        return index >= 0 ? original.substring(index).toLowerCase(Locale.ROOT) : "";
    }
}
