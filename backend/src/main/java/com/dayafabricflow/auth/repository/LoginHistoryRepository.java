package com.dayafabricflow.auth.repository;

import com.dayafabricflow.auth.entity.LoginHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Long> {
    List<LoginHistory> findTop100ByOrderByCreatedAtDesc();
}
