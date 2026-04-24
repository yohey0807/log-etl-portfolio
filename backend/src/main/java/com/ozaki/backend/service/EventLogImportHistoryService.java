package com.ozaki.backend.service;

import com.ozaki.backend.dto.response.ImportHistoryResponse;
import com.ozaki.backend.entity.EventLogImportHistory;
import com.ozaki.backend.repository.EventLogImportHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventLogImportHistoryService {

    private final EventLogImportHistoryRepository eventLogImportHistoryRepository;

    public EventLogImportHistoryService(EventLogImportHistoryRepository eventLogImportHistoryRepository) {
        this.eventLogImportHistoryRepository = eventLogImportHistoryRepository;
    }

    public List<ImportHistoryResponse> findAll() {
        return eventLogImportHistoryRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ImportHistoryResponse toResponse(EventLogImportHistory history) {
        return new ImportHistoryResponse(
                history.getId(),
                history.getFileName(),
                history.getTotalCount(),
                history.getSuccessCount(),
                history.getErrorCount(),
                history.getStatus(),
                history.getStartedAt(),
                history.getCompletedAt(),
                history.getCreatedAt()
        );
    }
}
