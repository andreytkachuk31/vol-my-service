package com.volmy.service.importcontext;

public class ImportDetails {

    private String importId;
    private ImportStatus status;
    private Integer progress;
    private Integer totalRecords;
    private Integer successfulRecords;
    private Integer failedRecords;

    public ImportDetails(String importId) {
        this.importId = importId;
        this.progress = 0;
        this.status = ImportStatus.NOT_STARTED;
        this.totalRecords = 0;
        this.successfulRecords = 0;
        this.failedRecords = 0;
    }

    public String getImportId() {
        return this.importId;
    }

    public void setImportId(String importId) {
        this.importId = importId;
    }

    public Integer getProgress() {
        return this.progress;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
    }

    public ImportStatus getStatus() {
        return this.status;
    }

    public void setStatus(ImportStatus status) {
        this.status = status;
    }

    public Integer getTotalRecords() {
        return this.totalRecords;
    }

    public void setTotalRecords(Integer totalRecords) {
        this.totalRecords = totalRecords;
    }

    public Integer getSuccessfulRecords() {
        return this.successfulRecords;
    }

    public void setSuccessfulRecords(Integer successfulRecords) {
        this.successfulRecords = successfulRecords;
    }

    public Integer getFailedRecords() {
        return this.failedRecords;
    }

    public void setFailedRecords(Integer failedRecords) {
        this.failedRecords = failedRecords;
    }
}
