package com.goldenlife.backend.modules.auth.principal;

import com.goldenlife.backend.modules.user.dto.response.AuthUserSnapshot;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

public class GoldenLifeUserPrincipal implements UserDetails {

    private final Long userId;
    private final String fullName;
    private final String mobileNumber;
    private final String email;
    private final String passwordHash;
    private final UserStatus accountStatus;
    private final boolean emailVerified;
    private final boolean mobileVerified;
    private final Long sessionId;
    private final Set<GrantedAuthority> authorities;

    public GoldenLifeUserPrincipal(
            Long userId,
            String fullName,
            String mobileNumber,
            String email,
            String passwordHash,
            UserStatus accountStatus,
            boolean emailVerified,
            boolean mobileVerified,
            Long sessionId,
            Collection<? extends GrantedAuthority> authorities
    ) {
        this.userId = userId;
        this.fullName = fullName;
        this.mobileNumber = mobileNumber;
        this.email = email;
        this.passwordHash = passwordHash;
        this.accountStatus = accountStatus;
        this.emailVerified = emailVerified;
        this.mobileVerified = mobileVerified;
        this.sessionId = sessionId;
        this.authorities = Set.copyOf(authorities);
    }

    public static GoldenLifeUserPrincipal fromSnapshot(AuthUserSnapshot snapshot, Long sessionId) {
        Set<GrantedAuthority> granted = new LinkedHashSet<>();
        if (snapshot.roles() != null) {
            for (String role : snapshot.roles()) {
                String normalized = role.startsWith("ROLE_") ? role : "ROLE_" + role;
                granted.add(new SimpleGrantedAuthority(normalized));
            }
        }
        if (snapshot.permissions() != null) {
            for (String permission : snapshot.permissions()) {
                granted.add(new SimpleGrantedAuthority(permission));
            }
        }
        return new GoldenLifeUserPrincipal(
                snapshot.userId(),
                snapshot.fullName(),
                snapshot.mobileNumber(),
                snapshot.email(),
                snapshot.passwordHash(),
                snapshot.accountStatus(),
                snapshot.emailVerified(),
                snapshot.mobileVerified(),
                sessionId,
                granted
        );
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public String getEmail() {
        return email;
    }

    public UserStatus getAccountStatus() {
        return accountStatus;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public boolean isMobileVerified() {
        return mobileVerified;
    }

    public Long getSessionId() {
        return sessionId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return mobileNumber;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return accountStatus != UserStatus.BLOCKED;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return accountStatus == UserStatus.ACTIVE;
    }
}
