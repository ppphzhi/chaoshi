package com.campus.market.service;

import com.campus.market.config.OssProperties;
import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.ImageRecordMapper;
import com.campus.market.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ImageStorageServiceTest {
    @Mock
    private ImageRecordMapper imageRecordMapper;

    private final OssProperties ossProperties = new OssProperties();

    private ImageStorageService imageStorageService;

    @BeforeEach
    void setUp() {
        imageStorageService = new ImageStorageService(ossProperties, imageRecordMapper);
    }

    @Test
    void blackBox_uploadWithoutOssConfigFailsInsteadOfFallingBackToLocal() {
        MockMultipartFile file = new MockMultipartFile("file", "cover.png", "image/png", new byte[]{1, 2, 3});

        assertThrows(BusinessException.class, () -> imageStorageService.upload(file, user(8L), "goods", null, null));

        verifyNoInteractions(imageRecordMapper);
    }

    @Test
    void blackBox_signedUrlWithoutOssConfigFailsFast() {
        assertThrows(BusinessException.class, () -> imageStorageService.signedUrl("student/A0001/goods/pending/demo.png"));
    }

    @Test
    void blackBox_signedUrlRejectsBlankObjectNameBeforeOssCall() {
        readyOssConfig();

        assertThrows(BusinessException.class, () -> imageStorageService.signedUrl(" "));
    }

    @Test
    void blackBox_uploadRejectsUnsupportedSuffixBeforeMapperCall() {
        readyOssConfig();
        MockMultipartFile file = new MockMultipartFile("file", "cover.txt", "text/plain", new byte[]{1, 2, 3});

        assertThrows(BusinessException.class, () -> imageStorageService.upload(file, user(8L), "goods", null, null));

        verifyNoInteractions(imageRecordMapper);
    }

    @Test
    void blackBox_uploadRejectsOversizedFileBeforeMapperCall() {
        readyOssConfig();
        byte[] bytes = new byte[5 * 1024 * 1024 + 1];
        MockMultipartFile file = new MockMultipartFile("file", "cover.png", "image/png", bytes);

        assertThrows(BusinessException.class, () -> imageStorageService.upload(file, user(8L), "goods", null, null));

        verifyNoInteractions(imageRecordMapper);
    }

    @Test
    void blackBox_uploadRejectsEmptyFileBeforeMapperCall() {
        readyOssConfig();
        MockMultipartFile file = new MockMultipartFile("file", "cover.png", "image/png", new byte[0]);

        assertThrows(BusinessException.class, () -> imageStorageService.upload(file, user(8L), "goods", null, null));

        verifyNoInteractions(imageRecordMapper);
    }

    @Test
    void blackBox_uploadRejectsNullFileBeforeMapperCall() {
        readyOssConfig();

        assertThrows(BusinessException.class, () -> imageStorageService.upload(null, user(8L), "goods", null, null));

        verifyNoInteractions(imageRecordMapper);
    }

    private void readyOssConfig() {
        ossProperties.setEndpoint("oss-cn-hangzhou.aliyuncs.com");
        ossProperties.setBucketName("campus-market");
        ossProperties.setAccessKeyId("ak");
        ossProperties.setAccessKeySecret("sk");
    }

    private static User user(Long id) {
        User user = new User();
        user.setId(id);
        user.setCampusNo("A0001");
        user.setNickname("seller");
        user.setVerifyStatus("APPROVED");
        user.setRole("ROLE_USER");
        return user;
    }
}
