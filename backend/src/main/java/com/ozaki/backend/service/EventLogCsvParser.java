package com.ozaki.backend.service;

import com.ozaki.backend.entity.EventLog;
import com.ozaki.backend.entity.LogLevel;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.stream.Collectors;

@Component
public class EventLogCsvParser {

    public EventLog parse(CSVRecord record) {
        String eventTimeText = getRequired(record, "event_time");
        String levelText = getRequired(record, "level");
        String message = getRequired(record, "message");
        String source = getRequired(record, "source");

        EventLog eventLog = new EventLog();
        eventLog.setEventTime(parseEventTime(eventTimeText));
        eventLog.setLevel(parseLevel(levelText));
        eventLog.setMessage(validateMessage(message));
        eventLog.setSource(validateSource(source));

        return eventLog;
    }

    private LocalDateTime parseEventTime(String value) {
        try {
            return LocalDateTime.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("event_time format is invalid");
        }
    }

    private LogLevel parseLevel(String value) {
        try {
            return LogLevel.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            String allowed = Arrays.stream(LogLevel.values())
                    .map(Enum::name)
                    .collect(Collectors.joining(", "));
            throw new IllegalArgumentException("level must be one of " + allowed);
        }
    }

    private String validateMessage(String value) {
        String trimmed = value.trim();
        if (trimmed.length() > 255) {
            throw new IllegalArgumentException("message must be 255 characters or less");
        }
        return trimmed;
    }

    private String validateSource(String value) {
        String trimmed = value.trim();
        if (trimmed.length() > 50) {
            throw new IllegalArgumentException("source must be 50 characters or less");
        }
        return trimmed;
    }

    private String getRequired(CSVRecord record, String columnName) {
        String value;
        try {
            value = record.get(columnName);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("CSV header '" + columnName + "' is required");
        }

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(columnName + " is required");
        }

        return value;
    }
}
