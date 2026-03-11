package com.dayafabricflow.reservation.repository;

import com.dayafabricflow.reservation.entity.StockReservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockReservationRepository extends JpaRepository<StockReservation, Long> {
    List<StockReservation> findAllByOrderByReservedAtDesc();
    List<StockReservation> findByProductionOrderId(Long productionOrderId);
}
