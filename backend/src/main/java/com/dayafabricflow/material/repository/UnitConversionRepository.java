package com.dayafabricflow.material.repository;

import com.dayafabricflow.material.entity.UnitConversion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UnitConversionRepository extends JpaRepository<UnitConversion, Long> {
    Optional<UnitConversion> findByFromUomIgnoreCaseAndToUomIgnoreCase(String fromUom, String toUom);
}
