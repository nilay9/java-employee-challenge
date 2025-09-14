package com.reliaquest.api.model;

public class ApiError<T> {

    private int status;
    private String message;
    private T details;
    private String timestamp;

    public ApiError(int status, String message, T details) {
        this.status = status;
        this.message = message;
        this.details = details;
        this.timestamp = java.time.Instant.now().toString();
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getDetails() {
        return details;
    }

    public void setDetails(T details) {
        this.details = details;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
