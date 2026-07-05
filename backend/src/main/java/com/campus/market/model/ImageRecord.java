package com.campus.market.model;

import java.time.LocalDateTime;

public class ImageRecord {
    private Long id;
    private String objectName;
    private Long uploadUserId;
    private Long goodsId;
    private Long evaluateId;
    private String scene;
    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getObjectName() { return objectName; }
    public void setObjectName(String objectName) { this.objectName = objectName; }
    public Long getUploadUserId() { return uploadUserId; }
    public void setUploadUserId(Long uploadUserId) { this.uploadUserId = uploadUserId; }
    public Long getGoodsId() { return goodsId; }
    public void setGoodsId(Long goodsId) { this.goodsId = goodsId; }
    public Long getEvaluateId() { return evaluateId; }
    public void setEvaluateId(Long evaluateId) { this.evaluateId = evaluateId; }
    public String getScene() { return scene; }
    public void setScene(String scene) { this.scene = scene; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
