package com.ozaki.backend.controller;

import com.ozaki.backend.dto.response.ImportHistoryResponse;
import com.ozaki.backend.dto.response.ImportResultResponse;
import com.ozaki.backend.service.EventLogImportHistoryService;
import com.ozaki.backend.service.EventLogImportService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/events/import")
public class EventLogImportController {

    private final EventLogImportService eventLogImportService;
    private final EventLogImportHistoryService eventLogImportHistoryService;

    public EventLogImportController(
            EventLogImportService eventLogImportService,
            EventLogImportHistoryService eventLogImportHistoryService
    ) {
        this.eventLogImportService = eventLogImportService;
        this.eventLogImportHistoryService = eventLogImportHistoryService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportResultResponse importCsv(@RequestPart("file") MultipartFile file) {
        return eventLogImportService.importCsv(file);
    }

    @GetMapping("/histories")
    public List<ImportHistoryResponse> findHistories() {
        return eventLogImportHistoryService.findAll();
    }
}
