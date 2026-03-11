package com.dayafabricflow.admin.controller;

import com.dayafabricflow.admin.entity.SystemSetting;
import com.dayafabricflow.admin.repository.SystemSettingRepository;
import com.dayafabricflow.audit.entity.AuditLog;
import com.dayafabricflow.audit.service.AuditService;
import com.dayafabricflow.auth.entity.LoginHistory;
import com.dayafabricflow.auth.entity.Permission;
import com.dayafabricflow.auth.entity.Role;
import com.dayafabricflow.auth.entity.User;
import com.dayafabricflow.auth.repository.LoginHistoryRepository;
import com.dayafabricflow.auth.repository.PermissionRepository;
import com.dayafabricflow.auth.repository.RoleRepository;
import com.dayafabricflow.auth.repository.UserRepository;
import com.dayafabricflow.auth.security.SecurityUtils;
import com.dayafabricflow.common.api.ApiResponse;
import com.dayafabricflow.common.exception.BusinessException;
import com.dayafabricflow.common.exception.ResourceNotFoundException;
import com.dayafabricflow.notification.entity.Notification;
import com.dayafabricflow.notification.service.NotificationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final LoginHistoryRepository loginHistoryRepository;
    private final SystemSettingRepository settingRepository;
    private final AuditService auditService;
    private final NotificationService notificationService;
    private final PasswordEncoder passwordEncoder;

    public record CreateUserRequest(@NotBlank String username, @NotBlank String email, @NotBlank String password,
                                    @NotBlank String fullName, String department, String phone, List<String> roleCodes) {}
    public record UpdateSettingRequest(@NotBlank String key, @NotBlank String value) {}

    @GetMapping("/admin/users")
    @PreAuthorize("hasAuthority('ADMIN_MANAGE')")
    public ApiResponse<List<User>> listUsers() {
        List<User> users = userRepository.findAll();
        users.forEach(u -> u.setPasswordHash("[PROTECTED]"));
        return ApiResponse.ok(users);
    }

    @PostMapping("/admin/users")
    @PreAuthorize("hasAuthority('ADMIN_MANAGE')")
    public ApiResponse<User> createUser(@Valid @RequestBody CreateUserRequest req) {
        if (userRepository.existsByUsernameIgnoreCase(req.username())) {
            throw new BusinessException("Username already exists");
        }
        Set<Role> roles = new HashSet<>();
        if (req.roleCodes() != null) {
            for (String code : req.roleCodes()) {
                roles.add(roleRepository.findByCode(code)
                        .orElseThrow(() -> new BusinessException("Unknown role: " + code)));
            }
        }
        User u = userRepository.save(User.builder()
                .username(req.username())
                .email(req.email())
                .passwordHash(passwordEncoder.encode(req.password()))
                .fullName(req.fullName())
                .department(req.department())
                .phone(req.phone())
                .roles(roles)
                .build());
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "CREATE_USER", "USER", String.valueOf(u.getId()), null, u.getUsername());
        u.setPasswordHash("[PROTECTED]");
        return ApiResponse.ok("User created", u);
    }

    @PatchMapping("/admin/users/{id}/status")
    @PreAuthorize("hasAuthority('ADMIN_MANAGE')")
    public ApiResponse<User> updateUserStatus(@PathVariable Long id, @RequestParam String status) {
        User u = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
        String prev = u.getStatus();
        u.setStatus(status.toUpperCase());
        u.setUpdatedAt(Instant.now());
        userRepository.save(u);
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "USER_STATUS_CHANGE", "USER", String.valueOf(id), prev, status);
        u.setPasswordHash("[PROTECTED]");
        return ApiResponse.ok("User status updated", u);
    }

    @PutMapping("/admin/users/{id}/roles")
    @PreAuthorize("hasAuthority('ADMIN_MANAGE')")
    public ApiResponse<User> updateUserRoles(@PathVariable Long id, @RequestBody List<String> roleCodes) {
        User u = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
        Set<Role> roles = new HashSet<>();
        for (String code : roleCodes) {
            roles.add(roleRepository.findByCode(code).orElseThrow(() -> new BusinessException("Unknown role: " + code)));
        }
        u.setRoles(roles);
        userRepository.save(u);
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "USER_ROLES_UPDATED", "USER", String.valueOf(id), null, String.join(",", roleCodes));
        u.setPasswordHash("[PROTECTED]");
        return ApiResponse.ok("User roles updated", u);
    }

    @GetMapping("/admin/roles")
    public ApiResponse<List<Role>> listRoles() {
        return ApiResponse.ok(roleRepository.findAll());
    }

    @GetMapping("/admin/permissions")
    public ApiResponse<List<Permission>> listPermissions() {
        return ApiResponse.ok(permissionRepository.findAll());
    }

    @GetMapping("/admin/login-history")
    @PreAuthorize("hasAnyAuthority('ADMIN_MANAGE','AUDIT_VIEW')")
    public ApiResponse<List<LoginHistory>> loginHistory() {
        return ApiResponse.ok(loginHistoryRepository.findTop100ByOrderByCreatedAtDesc());
    }

    @GetMapping("/admin/audit-logs")
    @PreAuthorize("hasAnyAuthority('ADMIN_MANAGE','AUDIT_VIEW')")
    public ApiResponse<Page<AuditLog>> auditLogs(
            @RequestParam(defaultValue = "") String entityType,
            @RequestParam(defaultValue = "") String action,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        return ApiResponse.ok(auditService.search(entityType, action, PageRequest.of(page, size)));
    }

    @GetMapping("/admin/settings")
    public ApiResponse<List<SystemSetting>> getSettings() {
        return ApiResponse.ok(settingRepository.findAll());
    }

    @PutMapping("/admin/settings")
    @PreAuthorize("hasAuthority('ADMIN_MANAGE')")
    public ApiResponse<SystemSetting> updateSetting(@Valid @RequestBody UpdateSettingRequest req) {
        SystemSetting setting = settingRepository.findById(req.key())
                .orElseThrow(() -> new ResourceNotFoundException("Setting", req.key()));
        String prev = setting.getValue();
        setting.setValue(req.value());
        setting.setUpdatedBy(SecurityUtils.currentUserId());
        setting.setUpdatedAt(Instant.now());
        settingRepository.save(setting);
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "SETTING_UPDATED", "SYSTEM_SETTING", req.key(), prev, req.value());
        return ApiResponse.ok("Setting updated", setting);
    }

    @GetMapping("/notifications")
    public ApiResponse<List<Notification>> notifications() {
        var user = SecurityUtils.currentUser();
        return ApiResponse.ok(notificationService.getForUser(user.getId(), user.getRoleCodes()));
    }

    @PostMapping("/notifications/{id}/read")
    public ApiResponse<Void> markRead(@PathVariable Long id) {
        notificationService.markRead(id);
        return ApiResponse.ok("Marked read", null);
    }

    @PostMapping("/notifications/read-all")
    public ApiResponse<Void> markAllRead() {
        var user = SecurityUtils.currentUser();
        notificationService.markAllRead(user.getId(), user.getRoleCodes());
        return ApiResponse.ok("All marked read", null);
    }
}
