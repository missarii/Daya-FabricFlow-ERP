package com.dayafabricflow.notification.repository;

import com.dayafabricflow.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    @Query("SELECT n FROM Notification n WHERE (n.userId = :userId OR n.roleCode IN :roles OR (n.userId IS NULL AND n.roleCode IS NULL)) ORDER BY n.createdAt DESC")
    List<Notification> findForUserOrRoles(@Param("userId") Long userId, @Param("roles") List<String> roles);

    long countByReadFalse();
}
