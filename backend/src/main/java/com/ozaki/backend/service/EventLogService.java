package com.ozaki.backend.service;

import com.ozaki.backend.dto.request.EventLogRequest;
import com.ozaki.backend.dto.response.EventLogResponse;
import com.ozaki.backend.dto.response.LevelCountResponse;
import com.ozaki.backend.dto.response.PagedResponse;
import com.ozaki.backend.entity.EventLog;
import com.ozaki.backend.entity.LogLevel;
import com.ozaki.backend.exception.ResourceNotFoundException;
import com.ozaki.backend.repository.EventLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventLogService {

    private final EventLogRepository eventLogRepository;

    public EventLogService(EventLogRepository eventLogRepository) {
        this.eventLogRepository = eventLogRepository;
    }

    public PagedResponse<EventLogResponse> findAll(Pageable pageable) {
        Page<EventLog> eventLogPage = eventLogRepository.findAll(pageable);

        List<EventLogResponse> content = eventLogPage.getContent()
                .stream()
                .map(this::toResponse)
                .toList();

        return new PagedResponse<>(
                content,
                eventLogPage.getNumber(),
                eventLogPage.getSize(),
                eventLogPage.getTotalElements(),
                eventLogPage.getTotalPages(),
                eventLogPage.isFirst(),
                eventLogPage.isLast()
        );
    }

    public EventLogResponse findById(Long id) {
        EventLog eventLog = eventLogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found. id=" + id));

        return toResponse(eventLog);
    }

    public EventLogResponse create(EventLogRequest request) {
        EventLog eventLog = toEntity(request);
        EventLog saved = eventLogRepository.save(eventLog);
        return toResponse(saved);
    }

    public EventLogResponse update(Long id, EventLogRequest request) {
        EventLog eventLog = eventLogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found. id=" + id));

        eventLog.setEventTime(request.getEventTime());
        eventLog.setLevel(request.getLevel());
        eventLog.setMessage(request.getMessage());
        eventLog.setSource(request.getSource());

        EventLog updated = eventLogRepository.save(eventLog);
        return toResponse(updated);
    }

    public void delete(Long id) {
        EventLog eventLog = eventLogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found. id=" + id));

        eventLogRepository.delete(eventLog);
    }

    public List<EventLogResponse> search(LogLevel level, LocalDateTime from, LocalDateTime to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("from must be less than or equal to to");
        }

        List<EventLog> result;

        if (level != null && from != null && to != null) {
            result = eventLogRepository.findByLevelAndEventTimeBetweenOrderByEventTimeDesc(level, from, to);
        } else if (level != null) {
            result = eventLogRepository.findByLevelOrderByEventTimeDesc(level);
        } else if (from != null && to != null) {
            result = eventLogRepository.findByEventTimeBetweenOrderByEventTimeDesc(from, to);
        } else {
            result = eventLogRepository.findAllByOrderByEventTimeDesc();
        }

        return result.stream()
                .map(this::toResponse)
                .toList();
    }

    public List<LevelCountResponse> countByLevel() {
        return eventLogRepository.countByLevel();
    }

    private EventLog toEntity(EventLogRequest request) {
        EventLog eventLog = new EventLog();
        eventLog.setEventTime(request.getEventTime());
        eventLog.setLevel(request.getLevel());
        eventLog.setMessage(request.getMessage());
        eventLog.setSource(request.getSource());
        return eventLog;
    }

    private EventLogResponse toResponse(EventLog eventLog) {
        return new EventLogResponse(
                eventLog.getId(),
                eventLog.getEventTime(),
                eventLog.getLevel(),
                eventLog.getMessage(),
                eventLog.getSource()
        );
    }
}
