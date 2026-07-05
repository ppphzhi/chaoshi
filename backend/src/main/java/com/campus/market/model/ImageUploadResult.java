package com.campus.market.model;

public class ImageUploadResult {
    private String objectName;
    private String viewUrl;

    public ImageUploadResult() {
    }

    public ImageUploadResult(String objectName, String viewUrl) {
        this.objectName = objectName;
        this.viewUrl = viewUrl;
    }

    public String getObjectName() { return objectName; }
    public void setObjectName(String objectName) { this.objectName = objectName; }
    public String getViewUrl() { return viewUrl; }
    public void setViewUrl(String viewUrl) { this.viewUrl = viewUrl; }
}
