package com.ozaki.backend.controller;

import com.ozaki.backend.dto.request.EventLogRequest;
import com.ozaki.backend.dto.response.EventLogResponse;
import com.ozaki.backend.dto.response.LevelCountResponse;
import com.ozaki.backend.dto.response.PagedResponse;
import com.ozaki.backend.entity.LogLevel;
import com.ozaki.backend.service.EventLogService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "http://localhost:5500")
public class EventLogController {

    private final EventLogService eventLogService;

    public EventLogController(EventLogService eventLogService) {
        this.eventLogService = eventLogService;
    }

    @GetMapping
    public PagedResponse<EventLogResponse> findAll(
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "eventTime",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return eventLogService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public EventLogResponse findById(@PathVariable Long id) {
        return eventLogService.findById(id);
    }

    @PostMapping
    public EventLogResponse create(@Valid @RequestBody EventLogRequest request) {
        return eventLogService.create(request);
    }

    @PutMapping("/{id}")
    public EventLogResponse update(
            @PathVariable Long id,
            @Valid @RequestBody EventLogRequest request
    ) {
        return eventLogService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        eventLogService.delete(id);
    }

    @GetMapping("/search")
    public List<EventLogResponse> search(
            @RequestParam(required = false) LogLevel level,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return eventLogService.search(level, from, to);
    }

    @GetMapping("/count-by-level")
    public List<LevelCountResponse> countByLevel() {
        return eventLogService.countByLevel();
    }
}
