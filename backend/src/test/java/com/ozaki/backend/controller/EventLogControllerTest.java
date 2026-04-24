package com.ozaki.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ozaki.backend.dto.request.EventLogRequest;
import com.ozaki.backend.dto.response.EventLogResponse;
import com.ozaki.backend.dto.response.PagedResponse;
import com.ozaki.backend.entity.LogLevel;
import com.ozaki.backend.exception.GlobalExceptionHandler;
import com.ozaki.backend.exception.ResourceNotFoundException;
import com.ozaki.backend.service.EventLogService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventLogController.class)
@Import(GlobalExceptionHandler.class)
class EventLogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventLogService eventLogService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("一覧取得が成功する")
    void findAll_shouldReturnOk() throws Exception {
        EventLogResponse response = new EventLogResponse(
                1L,
                LocalDateTime.of(2026, 4, 1, 9, 0, 0),
                LogLevel.INFO,
                "Application started",
                "system"
        );

        PagedResponse<EventLogResponse> pagedResponse = new PagedResponse<>(
                List.of(response),
                0,
                10,
                1,
                1,
                true,
                true
        );

        given(eventLogService.findAll(any(Pageable.class))).willReturn(pagedResponse);

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].level").value("INFO"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    @DisplayName("存在しないID取得で404を返す")
    void findById_whenNotFound_shouldReturn404() throws Exception {
        given(eventLogService.findById(999L))
                .willThrow(new ResourceNotFoundException("Event not found. id=999"));

        mockMvc.perform(get("/api/events/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Event not found. id=999"));
    }

    @Test
    @DisplayName("登録時にバリデーションエラーで400を返す")
    void create_whenValidationFails_shouldReturn400() throws Exception {
        String invalidRequestBody = """
                {
                  "message": "",
                  "source": ""
                }
                """;

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details.eventTime").value("eventTime is required"))
                .andExpect(jsonPath("$.details.level").value("level is required"))
                .andExpect(jsonPath("$.details.message").value("message is required"))
                .andExpect(jsonPath("$.details.source").value("source is required"));
    }

    @Test
    @DisplayName("登録が成功する")
    void create_shouldReturnOk() throws Exception {
        EventLogRequest request = new EventLogRequest();
        request.setEventTime(LocalDateTime.of(2026, 4, 4, 19, 30, 0));
        request.setLevel(LogLevel.INFO);
        request.setMessage("Manual test event");
        request.setSource("curl");

        EventLogResponse response = new EventLogResponse(
                11L,
                request.getEventTime(),
                request.getLevel(),
                request.getMessage(),
                request.getSource()
        );

        given(eventLogService.create(any(EventLogRequest.class))).willReturn(response);

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.level").value("INFO"))
                .andExpect(jsonPath("$.source").value("curl"));
    }

    @Test
    @DisplayName("存在しないID削除で404を返す")
    void delete_whenNotFound_shouldReturn404() throws Exception {
        doThrow(new ResourceNotFoundException("Event not found. id=999"))
                .when(eventLogService).delete(eq(999L));

        mockMvc.perform(delete("/api/events/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Event not found. id=999"));
    }
}
