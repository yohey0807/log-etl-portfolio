package com.ozaki.backend.dto.request;

import com.ozaki.backend.entity.LogLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class EventLogRequest {

    @NotNull(message = "eventTime is required")
    private LocalDateTime eventTime;

    @NotNull(message = "level is required")
    private LogLevel level;

    @NotBlank(message = "message is required")
    @Size(max = 255, message = "message must be 255 characters or less")
    private String message;

    @NotBlank(message = "source is required")
    @Size(max = 50, message = "source must be 50 characters or less")
    private String source;

    public LocalDateTime getEventTime() {
        return eventTime;
    }

    public void setEventTime(LocalDateTime eventTime) {
        this.eventTime = eventTime;
    }

    public LogLevel getLevel() {
        return level;
    }

    public void setLevel(LogLevel level) {
        this.level = level;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
