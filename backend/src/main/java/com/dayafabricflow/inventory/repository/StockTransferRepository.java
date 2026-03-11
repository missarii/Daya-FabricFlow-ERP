package com.dayafabricflow.inventory.repository;

import com.dayafabricflow.inventory.entity.StockTransfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockTransferRepository extends JpaRepository<StockTransfer, Long> {
    List<StockTransfer> findAllByOrderByRequestedAtDesc();
}
