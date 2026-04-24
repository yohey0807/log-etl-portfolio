package com.ozaki.backend.service;

import com.ozaki.backend.dto.response.ImportErrorResponse;
import com.ozaki.backend.dto.response.ImportResultResponse;
import com.ozaki.backend.entity.EventLog;
import com.ozaki.backend.entity.EventLogImportHistory;
import com.ozaki.backend.entity.ImportStatus;
import com.ozaki.backend.repository.EventLogImportHistoryRepository;
import com.ozaki.backend.repository.EventLogRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Service
public class EventLogImportService {

    private final EventLogRepository eventLogRepository;
    private final EventLogImportHistoryRepository eventLogImportHistoryRepository;
    private final EventLogCsvParser eventLogCsvParser;

    public EventLogImportService(
            EventLogRepository eventLogRepository,
            EventLogImportHistoryRepository eventLogImportHistoryRepository,
            EventLogCsvParser eventLogCsvParser
    ) {
        this.eventLogRepository = eventLogRepository;
        this.eventLogImportHistoryRepository = eventLogImportHistoryRepository;
        this.eventLogCsvParser = eventLogCsvParser;
    }

    @Transactional
    public ImportResultResponse importCsv(MultipartFile file) {
        validateFile(file);

        LocalDateTime startedAt = LocalDateTime.now();

        ImportResultResponse result = new ImportResultResponse(file.getOriginalFilename());
        result.setStartedAt(startedAt);

        try (
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)
                );
                CSVParser csvParser = CSVFormat.DEFAULT
                        .builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .setIgnoreEmptyLines(true)
                        .setTrim(true)
                        .build()
                        .parse(reader)
        ) {
            for (CSVRecord record : csvParser) {
                int lineNumber = (int) record.getRecordNumber() + 1;

                try {
                    EventLog eventLog = eventLogCsvParser.parse(record);

                    boolean exists = eventLogRepository.existsByEventTimeAndLevelAndMessageAndSource(
                            eventLog.getEventTime(),
                            eventLog.getLevel(),
                            eventLog.getMessage(),
                            eventLog.getSource()
                    );

                    if (exists) {
                        result.addError(new ImportErrorResponse(
                                lineNumber,
                                "Duplicate record",
                                record.toString()
                        ));
                        continue;
                    }

                    eventLogRepository.save(eventLog);
                    result.addSuccess();

                } catch (Exception ex) {
                    result.addError(new ImportErrorResponse(
                            lineNumber,
                            ex.getMessage(),
                            record.toString()
                    ));
                }
            }

        } catch (IOException ex) {
            throw new IllegalArgumentException("Failed to read CSV file");
        }

        LocalDateTime completedAt = LocalDateTime.now();
        ImportStatus status = determineStatus(result);

        result.setCompletedAt(completedAt);
        result.setStatus(status);

        EventLogImportHistory history = new EventLogImportHistory();
        history.setFileName(result.getFileName());
        history.setTotalCount(result.getTotalCount());
        history.setSuccessCount(result.getSuccessCount());
        history.setErrorCount(result.getErrorCount());
        history.setStatus(status);
        history.setStartedAt(startedAt);
        history.setCompletedAt(completedAt);

        EventLogImportHistory savedHistory = eventLogImportHistoryRepository.save(history);
        result.setImportHistoryId(savedHistory.getId());

        return result;
    }

    private ImportStatus determineStatus(ImportResultResponse result) {
        if (result.getSuccessCount() == 0 && result.getErrorCount() > 0) {
            return ImportStatus.FAILED;
        }
        if (result.getSuccessCount() > 0 && result.getErrorCount() > 0) {
            return ImportStatus.PARTIAL_SUCCESS;
        }
        return ImportStatus.SUCCESS;
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("CSV file is required");
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null || !fileName.toLowerCase().endsWith(".csv")) {
            throw new IllegalArgumentException("Only CSV files are allowed");
        }
    }
}
