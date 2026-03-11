package com.dayafabricflow.auth.repository;

import com.dayafabricflow.auth.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
}
