package com.dayafabricflow.production.repository;

import com.dayafabricflow.production.entity.MaterialReturn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaterialReturnRepository extends JpaRepository<MaterialReturn, Long> {
    List<MaterialReturn> findAllByOrderByReturnDateDesc();
}
