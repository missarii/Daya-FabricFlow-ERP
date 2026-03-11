package com.dayafabricflow.quality.repository;

import com.dayafabricflow.quality.entity.QualityInspection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QualityInspectionRepository extends JpaRepository<QualityInspection, Long> {
    List<QualityInspection> findAllByOrderByCreatedAtDesc();
    List<QualityInspection> findByRollIdOrderByCreatedAtDesc(Long rollId);
    long countByResult(String result);
}
