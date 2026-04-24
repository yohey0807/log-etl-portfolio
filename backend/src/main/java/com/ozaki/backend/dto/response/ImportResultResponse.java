package com.ozaki.backend.dto.response;

import com.ozaki.backend.entity.ImportStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ImportResultResponse {

    private Long importHistoryId;
    private String fileName;
    private int totalCount;
    private int successCount;
    private int errorCount;
    private ImportStatus status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private List<ImportErrorResponse> errors = new ArrayList<>();

    public ImportResultResponse() {
    }

    public ImportResultResponse(String fileName) {
        this.fileName = fileName;
    }

    public void addSuccess() {
        this.totalCount++;
        this.successCount++;
    }

    public void addError(ImportErrorResponse error) {
        this.totalCount++;
        this.errorCount++;
        this.errors.add(error);
    }

    public Long getImportHistoryId() {
        return importHistoryId;
    }

    public void setImportHistoryId(Long importHistoryId) {
        this.importHistoryId = importHistoryId;
    }

    public String getFileName() {
        return fileName;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getErrorCount() {
        return errorCount;
    }

    public ImportStatus getStatus() {
        return status;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public List<ImportErrorResponse> getErrors() {
        return errors;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public void setErrorCount(int errorCount) {
        this.errorCount = errorCount;
    }

    public void setStatus(ImportStatus status) {
        this.status = status;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public void setErrors(List<ImportErrorResponse> errors) {
        this.errors = errors;
    }
}
