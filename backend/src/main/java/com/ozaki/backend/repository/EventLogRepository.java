package com.ozaki.backend.repository;

import com.ozaki.backend.dto.response.LevelCountResponse;
import com.ozaki.backend.entity.EventLog;
import com.ozaki.backend.entity.LogLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface EventLogRepository extends JpaRepository<EventLog, Long> {

    List<EventLog> findAllByOrderByEventTimeDesc();

    List<EventLog> findByLevelOrderByEventTimeDesc(LogLevel level);

    List<EventLog> findByEventTimeBetweenOrderByEventTimeDesc(LocalDateTime from, LocalDateTime to);

    List<EventLog> findByLevelAndEventTimeBetweenOrderByEventTimeDesc(
            LogLevel level,
            LocalDateTime from,
            LocalDateTime to
    );

    boolean existsByEventTimeAndLevelAndMessageAndSource(
            LocalDateTime eventTime,
            LogLevel level,
            String message,
            String source
    );

    @Query("""
        SELECT new com.ozaki.backend.dto.response.LevelCountResponse(e.level, COUNT(e))
        FROM EventLog e
        GROUP BY e.level
        ORDER BY e.level
    """)
    List<LevelCountResponse> countByLevel();
}
