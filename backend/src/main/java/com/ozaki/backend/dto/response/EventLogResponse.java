package com.ozaki.backend.dto.response;

import com.ozaki.backend.entity.LogLevel;

import java.time.LocalDateTime;

public class EventLogResponse {

    private Long id;
    private LocalDateTime eventTime;
    private LogLevel level;
    private String message;
    private String source;

    public EventLogResponse() {
    }

    public EventLogResponse(Long id, LocalDateTime eventTime, LogLevel level, String message, String source) {
        this.id = id;
        this.eventTime = eventTime;
        this.level = level;
        this.message = message;
        this.source = source;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getEventTime() {
        return eventTime;
    }

    public LogLevel getLevel() {
        return level;
    }

    public String getMessage() {
        return message;
    }

    public String getSource() {
        return source;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setEventTime(LocalDateTime eventTime) {
        this.eventTime = eventTime;
    }

    public void setLevel(LogLevel level) {
        this.level = level;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
