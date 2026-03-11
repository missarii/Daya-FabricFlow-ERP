package com.dayafabricflow.goodsreceipt.repository;

import com.dayafabricflow.goodsreceipt.entity.GoodsReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GoodsReceiptRepository extends JpaRepository<GoodsReceipt, Long> {
    List<GoodsReceipt> findAllByOrderByCreatedAtDesc();
}
