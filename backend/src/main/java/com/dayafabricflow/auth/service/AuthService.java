package com.dayafabricflow.auth.service;

import com.dayafabricflow.audit.service.AuditService;
import com.dayafabricflow.auth.entity.LoginHistory;
import com.dayafabricflow.auth.entity.RefreshToken;
import com.dayafabricflow.auth.entity.User;
import com.dayafabricflow.auth.repository.LoginHistoryRepository;
import com.dayafabricflow.auth.repository.RefreshTokenRepository;
import com.dayafabricflow.auth.repository.UserRepository;
import com.dayafabricflow.auth.security.JwtTokenProvider;
import com.dayafabricflow.auth.security.UserPrincipal;
import com.dayafabricflow.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final LoginHistoryRepository loginHistoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuditService auditService;

    public record LoginResult(String accessToken, String refreshToken, UserSummary user) {}
    public record UserSummary(Long id, String username, String fullName, String email, String department,
                              boolean mfaEnabled, List<String> roles, List<String> permissions) {}

    @Transactional
    public LoginResult login(String username, String password, String mfaCode, String ip, String userAgent) {
        User user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> {
                    recordLogin(null, username, "LOGIN_FAILED", ip, userAgent, false, "Invalid username");
                    return new BusinessException("Invalid credentials", HttpStatus.UNAUTHORIZED);
                });

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            recordLogin(user.getId(), username, "LOGIN_BLOCKED", ip, userAgent, false, "Account inactive");
            throw new BusinessException("User account is " + user.getStatus(), HttpStatus.UNAUTHORIZED);
        }

        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now())) {
            recordLogin(user.getId(), username, "LOGIN_LOCKED", ip, userAgent, false, "Account temporarily locked");
            throw new BusinessException("Account temporarily locked due to failed login attempts", HttpStatus.UNAUTHORIZED);
        }

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            int fails = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(fails);
            if (fails >= 5) {
                user.setLockedUntil(Instant.now().plus(15, ChronoUnit.MINUTES));
            }
            userRepository.save(user);
            recordLogin(user.getId(), username, "LOGIN_FAILED", ip, userAgent, false, "Invalid password");
            throw new BusinessException("Invalid credentials", HttpStatus.UNAUTHORIZED);
        }

        if (user.isMfaEnabled()) {
            if (mfaCode == null || !mfaCode.equals(user.getMfaSecret())) {
                throw new BusinessException("MFA verification code required or invalid", HttpStatus.UNAUTHORIZED);
            }
        }

        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        UserPrincipal principal = new UserPrincipal(user);
        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        String rawRefresh = issueRefreshToken(user.getId());

        recordLogin(user.getId(), username, "LOGIN_SUCCESS", ip, userAgent, true, null);
        return new LoginResult(accessToken, rawRefresh, toSummary(user, principal));
    }

    @Transactional
    public LoginResult refresh(String rawRefreshToken) {
        String hash = sha256(rawRefreshToken);
        RefreshToken rt = refreshTokenRepository.findByTokenHashAndRevokedFalse(hash)
                .orElseThrow(() -> new BusinessException("Invalid refresh token", HttpStatus.UNAUTHORIZED));

        if (rt.getExpiresAt().isBefore(Instant.now())) {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
            throw new BusinessException("Refresh token expired", HttpStatus.UNAUTHORIZED);
        }

        rt.setRevoked(true);
        refreshTokenRepository.save(rt);

        User user = userRepository.findById(rt.getUserId())
                .orElseThrow(() -> new BusinessException("User not found", HttpStatus.UNAUTHORIZED));
        UserPrincipal principal = new UserPrincipal(user);
        String newAccess = jwtTokenProvider.generateAccessToken(principal);
        String newRefresh = issueRefreshToken(user.getId());
        return new LoginResult(newAccess, newRefresh, toSummary(user, principal));
    }

    @Transactional
    public void logout(Long userId) {
        if (userId != null) {
            refreshTokenRepository.deleteByUserId(userId);
            auditService.log(userId, null, "LOGOUT", "USER", String.valueOf(userId), null, null);
        }
    }

    @Transactional
    public String requestPasswordReset(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BusinessException("No account registered with that email"));
        String token = UUID.randomUUID().toString();
        user.setPasswordResetToken(token);
        user.setPasswordResetExpiry(Instant.now().plus(30, ChronoUnit.MINUTES));
        userRepository.save(user);
        auditService.log(user.getId(), user.getUsername(), "PASSWORD_RESET_REQUESTED", "USER", String.valueOf(user.getId()), null, null);
        return token;
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        User user = userRepository.findByPasswordResetToken(token)
                .orElseThrow(() -> new BusinessException("Invalid password reset token"));
        if (user.getPasswordResetExpiry() == null || user.getPasswordResetExpiry().isBefore(Instant.now())) {
            throw new BusinessException("Password reset token has expired");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setPasswordResetToken(null);
        user.setPasswordResetExpiry(null);
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);
        auditService.log(user.getId(), user.getUsername(), "PASSWORD_RESET_COMPLETED", "USER", String.valueOf(user.getId()), null, null);
    }

    @Transactional
    public String toggleMfa(Long userId, boolean enable) {
        User user = userRepository.findById(userId).orElseThrow(() -> new BusinessException("User not found"));
        user.setMfaEnabled(enable);
        String code = enable ? "246810" : null;
        user.setMfaSecret(code);
        userRepository.save(user);
        auditService.log(userId, user.getUsername(), enable ? "MFA_ENABLED" : "MFA_DISABLED", "USER", String.valueOf(userId), null, null);
        return code;
    }

    public UserSummary getProfile(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new BusinessException("User not found"));
        return toSummary(user, new UserPrincipal(user));
    }

    private String issueRefreshToken(Long userId) {
        String raw = UUID.randomUUID() + "." + UUID.randomUUID();
        refreshTokenRepository.save(RefreshToken.builder()
                .userId(userId)
                .tokenHash(sha256(raw))
                .expiresAt(Instant.now().plusMillis(jwtTokenProvider.getRefreshExpirationMs()))
                .build());
        return raw;
    }

    private void recordLogin(Long userId, String username, String eventType, String ip, String ua, boolean success, String reason) {
        loginHistoryRepository.save(LoginHistory.builder()
                .userId(userId)
                .username(username)
                .eventType(eventType)
                .ipAddress(ip)
                .userAgent(ua)
                .success(success)
                .failureReason(reason)
                .build());
    }

    private UserSummary toSummary(User user, UserPrincipal p) {
        return new UserSummary(user.getId(), user.getUsername(), user.getFullName(),
                user.getEmail(), user.getDepartment(), user.isMfaEnabled(), p.getRoleCodes(), p.getPermissionCodes());
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(md.digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class AuthService {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
