package com.ozaki.backend.service;

import com.ozaki.backend.dto.response.ImportResultResponse;
import com.ozaki.backend.entity.EventLog;
import com.ozaki.backend.entity.EventLogImportHistory;
import com.ozaki.backend.entity.LogLevel;
import com.ozaki.backend.repository.EventLogImportHistoryRepository;
import com.ozaki.backend.repository.EventLogRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class EventLogImportServiceTest {

    private final EventLogRepository eventLogRepository = mock(EventLogRepository.class);
    private final EventLogImportHistoryRepository eventLogImportHistoryRepository =
            mock(EventLogImportHistoryRepository.class);
    private final EventLogCsvParser eventLogCsvParser = new EventLogCsvParser();

    private final EventLogImportService eventLogImportService =
            new EventLogImportService(
                    eventLogRepository,
                    eventLogImportHistoryRepository,
                    eventLogCsvParser
            );

    @Test
    @DisplayName("正常CSVを取り込める")
    void importCsv_shouldImportAllRows() throws IOException {
        String csv = """
                event_time,level,message,source
                2026-04-01T09:00:00,INFO,Application started,system
                2026-04-01T09:10:22,WARN,Memory usage high,monitor
                2026-04-01T09:15:45,ERROR,Database connection failed,backend
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "event_logs.csv",
                "text/csv",
                csv.getBytes()
        );

        when(eventLogRepository.existsByEventTimeAndLevelAndMessageAndSource(
                any(LocalDateTime.class),
                any(LogLevel.class),
                anyString(),
                anyString()
        )).thenReturn(false);

        when(eventLogRepository.save(ArgumentMatchers.any(EventLog.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(eventLogImportHistoryRepository.save(any(EventLogImportHistory.class)))
                .thenAnswer(invocation -> {
                    EventLogImportHistory history = invocation.getArgument(0);
                    history.setId(1L);
                    return history;
                });

        ImportResultResponse result = eventLogImportService.importCsv(file);

        assertEquals("event_logs.csv", result.getFileName());
        assertEquals(3, result.getTotalCount());
        assertEquals(3, result.getSuccessCount());
        assertEquals(0, result.getErrorCount());
        assertEquals(1L, result.getImportHistoryId());
        assertEquals("SUCCESS", result.getStatus().name());
        assertNotNull(result.getStartedAt());
        assertNotNull(result.getCompletedAt());

        verify(eventLogRepository, times(3)).save(any(EventLog.class));
        verify(eventLogImportHistoryRepository, times(1)).save(any(EventLogImportHistory.class));
    }

    @Test
    @DisplayName("重複行はエラーとして集計し保存しない")
    void importCsv_shouldSkipDuplicateRows() throws IOException {
        String csv = """
                event_time,level,message,source
                2026-04-01T09:00:00,INFO,Application started,system
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "event_logs.csv",
                "text/csv",
                csv.getBytes()
        );

        when(eventLogRepository.existsByEventTimeAndLevelAndMessageAndSource(
                any(LocalDateTime.class),
                any(LogLevel.class),
                anyString(),
                anyString()
        )).thenReturn(true);

        when(eventLogImportHistoryRepository.save(any(EventLogImportHistory.class)))
                .thenAnswer(invocation -> {
                    EventLogImportHistory history = invocation.getArgument(0);
                    history.setId(2L);
                    return history;
                });

        ImportResultResponse result = eventLogImportService.importCsv(file);

        assertEquals(1, result.getTotalCount());
        assertEquals(0, result.getSuccessCount());
        assertEquals(1, result.getErrorCount());
        assertEquals("Duplicate record", result.getErrors().get(0).getMessage());
        assertEquals(2L, result.getImportHistoryId());
        assertEquals("FAILED", result.getStatus().name());

        verify(eventLogRepository, never()).save(any(EventLog.class));
        verify(eventLogImportHistoryRepository, times(1)).save(any(EventLogImportHistory.class));
    }

    @Test
    @DisplayName("不正行があっても一部成功で継続できる")
    void importCsv_shouldContinueWhenSomeRowsAreInvalid() throws IOException {
        String csv = """
                event_time,level,message,source
                2026-04-01T09:00:00,INFO,Application started,system
                abc,ERROR,Invalid datetime,backend
                2026-04-01T09:10:22,AAA,Unknown level,monitor
                2026-04-01T09:15:45,ERROR,,batch
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "event_logs.csv",
                "text/csv",
                csv.getBytes()
        );

        when(eventLogRepository.existsByEventTimeAndLevelAndMessageAndSource(
                any(LocalDateTime.class),
                any(LogLevel.class),
                anyString(),
                anyString()
        )).thenReturn(false);

        when(eventLogRepository.save(ArgumentMatchers.any(EventLog.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(eventLogImportHistoryRepository.save(any(EventLogImportHistory.class)))
                .thenAnswer(invocation -> {
                    EventLogImportHistory history = invocation.getArgument(0);
                    history.setId(3L);
                    return history;
                });

        ImportResultResponse result = eventLogImportService.importCsv(file);

        assertEquals(4, result.getTotalCount());
        assertEquals(1, result.getSuccessCount());
        assertEquals(3, result.getErrorCount());
        assertEquals("event_time format is invalid", result.getErrors().get(0).getMessage());
        assertEquals("level must be one of INFO, WARN, ERROR", result.getErrors().get(1).getMessage());
        assertEquals("message is required", result.getErrors().get(2).getMessage());
        assertEquals(3L, result.getImportHistoryId());
        assertEquals("PARTIAL_SUCCESS", result.getStatus().name());

        verify(eventLogRepository, times(1)).save(any(EventLog.class));
        verify(eventLogImportHistoryRepository, times(1)).save(any(EventLogImportHistory.class));
    }

    @Test
    @DisplayName("空ファイルはエラー")
    void importCsv_shouldThrowWhenFileIsEmpty() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "event_logs.csv",
                "text/csv",
                new byte[0]
        );

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> eventLogImportService.importCsv(file)
        );

        assertEquals("CSV file is required", ex.getMessage());

        verify(eventLogImportHistoryRepository, never()).save(any(EventLogImportHistory.class));
    }

    @Test
    @DisplayName("csv以外の拡張子はエラー")
    void importCsv_shouldThrowWhenExtensionIsInvalid() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "event_logs.txt",
                "text/plain",
                "dummy".getBytes()
        );

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> eventLogImportService.importCsv(file)
        );

        assertEquals("Only CSV files are allowed", ex.getMessage());

        verify(eventLogImportHistoryRepository, never()).save(any(EventLogImportHistory.class));
    }
}
