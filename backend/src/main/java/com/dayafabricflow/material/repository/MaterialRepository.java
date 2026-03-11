package com.dayafabricflow.material.repository;

import com.dayafabricflow.material.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    Optional<Material> findByMaterialCode(String code);
    List<Material> findByMaterialNameContainingIgnoreCaseOrMaterialCodeContainingIgnoreCase(String name, String code);
}
