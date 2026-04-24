package com.ozaki.backend.dto.response;

public class ImportErrorResponse {

    private int lineNumber;
    private String message;
    private String rawData;

    public ImportErrorResponse() {
    }

    public ImportErrorResponse(int lineNumber, String message, String rawData) {
        this.lineNumber = lineNumber;
        this.message = message;
        this.rawData = rawData;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public String getMessage() {
        return message;
    }

    public String getRawData() {
        return rawData;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setRawData(String rawData) {
        this.rawData = rawData;
    }
}
