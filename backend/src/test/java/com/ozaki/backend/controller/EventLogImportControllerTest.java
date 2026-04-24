package com.ozaki.backend.controller;

import com.ozaki.backend.dto.response.ImportHistoryResponse;
import com.ozaki.backend.dto.response.ImportResultResponse;
import com.ozaki.backend.entity.ImportStatus;
import com.ozaki.backend.exception.GlobalExceptionHandler;
import com.ozaki.backend.service.EventLogImportHistoryService;
import com.ozaki.backend.service.EventLogImportService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventLogImportController.class)
@Import(GlobalExceptionHandler.class)
class EventLogImportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventLogImportService eventLogImportService;

    @MockBean
    private EventLogImportHistoryService eventLogImportHistoryService;

    @Test
    @DisplayName("CSV取込が成功する")
    void importCsv_shouldReturnOk() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "event_logs.csv",
                "text/csv",
                """
                event_time,level,message,source
                2026-04-01T09:00:00,INFO,Application started,system
                """.getBytes()
        );

        ImportResultResponse response = new ImportResultResponse("event_logs.csv");
        response.setImportHistoryId(1L);
        response.setTotalCount(1);
        response.setSuccessCount(1);
        response.setErrorCount(0);
        response.setStatus(ImportStatus.SUCCESS);
        response.setStartedAt(LocalDateTime.of(2026, 4, 11, 11, 30, 0));
        response.setCompletedAt(LocalDateTime.of(2026, 4, 11, 11, 30, 1));

        given(eventLogImportService.importCsv(any()))
                .willReturn(response);

        mockMvc.perform(multipart("/api/events/import").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.importHistoryId").value(1))
                .andExpect(jsonPath("$.fileName").value("event_logs.csv"))
                .andExpect(jsonPath("$.totalCount").value(1))
                .andExpect(jsonPath("$.successCount").value(1))
                .andExpect(jsonPath("$.errorCount").value(0))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.startedAt").value("2026-04-11T11:30:00"))
                .andExpect(jsonPath("$.completedAt").value("2026-04-11T11:30:01"));
    }

    @Test
    @DisplayName("空ファイル時に400を返す")
    void importCsv_whenEmptyFile_shouldReturn400() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "event_logs.csv",
                "text/csv",
                new byte[0]
        );

        given(eventLogImportService.importCsv(any()))
                .willThrow(new IllegalArgumentException("CSV file is required"));

        mockMvc.perform(multipart("/api/events/import").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("CSV file is required"));
    }

    @Test
    @DisplayName("取込履歴一覧が取得できる")
    void findHistories_shouldReturnOk() throws Exception {
        ImportHistoryResponse history1 = new ImportHistoryResponse(
                2L,
                "event_logs_invalid.csv",
                4,
                1,
                3,
                ImportStatus.PARTIAL_SUCCESS,
                LocalDateTime.of(2026, 4, 11, 10, 0, 0),
                LocalDateTime.of(2026, 4, 11, 10, 0, 2),
                LocalDateTime.of(2026, 4, 11, 10, 0, 2)
        );

        ImportHistoryResponse history2 = new ImportHistoryResponse(
                1L,
                "event_logs.csv",
                4,
                4,
                0,
                ImportStatus.SUCCESS,
                LocalDateTime.of(2026, 4, 11, 9, 30, 0),
                LocalDateTime.of(2026, 4, 11, 9, 30, 1),
                LocalDateTime.of(2026, 4, 11, 9, 30, 1)
        );

        given(eventLogImportHistoryService.findAll())
                .willReturn(List.of(history1, history2));

        mockMvc.perform(get("/api/events/import/histories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].fileName").value("event_logs_invalid.csv"))
                .andExpect(jsonPath("$[0].totalCount").value(4))
                .andExpect(jsonPath("$[0].successCount").value(1))
                .andExpect(jsonPath("$[0].errorCount").value(3))
                .andExpect(jsonPath("$[0].status").value("PARTIAL_SUCCESS"))
                .andExpect(jsonPath("$[1].id").value(1))
                .andExpect(jsonPath("$[1].fileName").value("event_logs.csv"))
                .andExpect(jsonPath("$[1].status").value("SUCCESS"));
    }
}
