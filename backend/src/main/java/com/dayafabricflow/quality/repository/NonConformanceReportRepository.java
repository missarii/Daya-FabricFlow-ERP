package com.dayafabricflow.quality.repository;

import com.dayafabricflow.quality.entity.NonConformanceReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NonConformanceReportRepository extends JpaRepository<NonConformanceReport, Long> {
    List<NonConformanceReport> findAllByOrderByCreatedAtDesc();
}
