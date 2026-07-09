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
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ImageStorageService {
    private static final long MAX_SIZE = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_SUFFIX = new HashSet<>(Arrays.asList(".jpg", ".jpeg", ".png", ".webp"));

    private final OssProperties ossProperties;
    private final ImageRecordMapper imageRecordMapper;
    private final Map<Long, List<Long>> uploadWindows = new ConcurrentHashMap<>();

    public ImageStorageService(OssProperties ossProperties, ImageRecordMapper imageRecordMapper) {
        this.ossProperties = ossProperties;
        this.imageRecordMapper = imageRecordMapper;
    }

    public ImageUploadResult upload(MultipartFile file, User user, String scene, Long goodsId, Long evaluateId) throws IOException {
        assertOssReady();
        validate(file, user.getId());
        String suffix = suffix(file.getOriginalFilename());
        String objectName = buildObjectName(user, scene, goodsId, evaluateId, suffix);
        uploadToOss(file, objectName);
        ImageRecord record = new ImageRecord();
        record.setObjectName(objectName);
        record.setUploadUserId(user.getId());
        record.setGoodsId(goodsId);
        record.setEvaluateId(evaluateId);
        record.setScene(scene);
        imageRecordMapper.insert(record);
        return new ImageUploadResult(objectName, signedUrl(objectName).toString());
    }

    public URL signedUrl(String objectName) {
        assertOssReady();
        if (!StringUtils.hasText(objectName)) {
            throw new BusinessException("objectName不能为空");
        }
        OSS oss = client();
        try {
            Date expiration = new Date(System.currentTimeMillis() + ossProperties.getSignedUrlExpireSeconds() * 1000);
            return oss.generatePresignedUrl(ossProperties.getBucketName(), objectName, expiration);
        } finally {
            oss.shutdown();
        }
    }

    private void validate(MultipartFile file, Long userId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Please choose an image file");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BusinessException("Single image cannot exceed 5MB");
        }
        String suffix = suffix(file.getOriginalFilename());
        if (!ALLOWED_SUFFIX.contains(suffix)) {
            throw new BusinessException("Only jpg, png and webp images are supported");
        }
        long now = System.currentTimeMillis();
        uploadWindows.compute(userId, (id, list) -> {
            List<Long> current = list == null ? new ArrayList<>() : list;
            current.removeIf(t -> now - t > 60_000);
            if (current.size() >= 6) {
                throw new BusinessException("Uploads are too frequent, please try again later");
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
        assertOssReady();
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

    private OSS client() {
        return new OSSClientBuilder().build(ossProperties.getEndpoint(), ossProperties.getAccessKeyId(), ossProperties.getAccessKeySecret());
    }

    private void assertOssReady() {
        if (!ossProperties.isReady()) {
            throw new BusinessException("OSS config is incomplete");
        }
    }

    private String suffix(String filename) {
        String original = filename == null ? "" : filename;
        int index = original.lastIndexOf('.');
        return index >= 0 ? original.substring(index).toLowerCase(Locale.ROOT) : "";
    }
}
