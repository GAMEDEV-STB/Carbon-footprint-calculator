package com.simnarachel.ecometer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmissionRecordRepository extends JpaRepository<EmissionRecord, Long> {
    Optional<EmissionRecord> findByUser_IdAndReportYearAndReportMonth(Long userId, int reportYear, int reportMonth);

    List<EmissionRecord> findByUser_IdAndReportYearOrderByReportMonthAsc(Long userId, int reportYear);
}
