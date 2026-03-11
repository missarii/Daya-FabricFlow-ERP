package com.dayafabricflow.material.repository;

import com.dayafabricflow.material.entity.MaterialCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialCategoryRepository extends JpaRepository<MaterialCategory, Long> {
}
