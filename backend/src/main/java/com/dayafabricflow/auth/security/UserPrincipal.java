package com.dayafabricflow.auth.security;

import com.dayafabricflow.auth.entity.Role;
import com.dayafabricflow.auth.entity.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
public class UserPrincipal implements UserDetails {
    private final Long id;
    private final String username;
    private final String email;
    private final String fullName;
    private final String password;
    private final boolean enabled;
    private final boolean accountNonLocked;
    private final List<String> roleCodes;
    private final List<String> permissionCodes;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.fullName = user.getFullName();
        this.password = user.getPasswordHash();
        this.enabled = "ACTIVE".equalsIgnoreCase(user.getStatus());
        this.accountNonLocked = user.getLockedUntil() == null || user.getLockedUntil().isBefore(java.time.Instant.now());

        Set<GrantedAuthority> auths = new HashSet<>();
        Set<String> rCodes = new HashSet<>();
        Set<String> pCodes = new HashSet<>();
        for (Role r : user.getRoles()) {
            rCodes.add(r.getCode());
            auths.add(new SimpleGrantedAuthority("ROLE_" + r.getCode()));
            r.getPermissions().forEach(p -> {
                pCodes.add(p.getCode());
                auths.add(new SimpleGrantedAuthority(p.getCode()));
            });
        }
        this.roleCodes = List.copyOf(rCodes);
        this.permissionCodes = List.copyOf(pCodes);
        this.authorities = auths;
    }
}
