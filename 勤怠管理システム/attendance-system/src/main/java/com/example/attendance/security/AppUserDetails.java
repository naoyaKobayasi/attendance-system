package com.example.attendance.security;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.attendance.entity.AppUser;

/** 認証済みユーザー情報(セッションに保持。Serializable) */
public class AppUserDetails implements UserDetails {
    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String loginId;
    private final String passwordHash;
    private final String displayName;
    private final String role;
    private final Long departmentId;
    private final boolean mustChangePassword;
    private final boolean accountNonLocked;

    public AppUserDetails(AppUser u) {
        this.id = u.id;
        this.loginId = u.loginId;
        this.passwordHash = u.passwordHash;
        this.displayName = u.displayName;
        this.role = u.role;
        this.departmentId = u.department.id;
        this.mustChangePassword = u.mustChangePassword;
        this.accountNonLocked = u.lockedUntil == null || u.lockedUntil.isBefore(OffsetDateTime.now());
    }

    public Long getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getRole() { return role; }
    public Long getDepartmentId() { return departmentId; }
    public boolean isMustChangePassword() { return mustChangePassword; }
    public boolean isAdmin() { return "ADMIN".equals(role); }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override public String getPassword() { return passwordHash; }
    @Override public String getUsername() { return loginId; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return accountNonLocked; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
