package com.peercolab.backend.dto;

public class UploadResponse {

    private boolean success;
    private String fileName;
    private String filePath;

    public UploadResponse() {
    }

    public UploadResponse(boolean success, String fileName, String filePath) {
        this.success = success;
        this.fileName = fileName;
        this.filePath = filePath;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
}