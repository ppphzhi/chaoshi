package com.campus.market.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OssPropertiesTest {
    @Test
    void blackBox_isReadyRequiresAllCredentials() {
        OssProperties ossProperties = new OssProperties();
        assertFalse(ossProperties.isReady());

        ossProperties.setEndpoint("oss-cn-hangzhou.aliyuncs.com");
        ossProperties.setBucketName("campus-market");
        ossProperties.setAccessKeyId("ak");
        ossProperties.setAccessKeySecret("sk");

        assertTrue(ossProperties.isReady());
    }
}
