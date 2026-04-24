package com.ozaki.backend.repository;

import com.ozaki.backend.entity.EventLogImportHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventLogImportHistoryRepository extends JpaRepository<EventLogImportHistory, Long> {

    List<EventLogImportHistory> findAllByOrderByCreatedAtDesc();
}
