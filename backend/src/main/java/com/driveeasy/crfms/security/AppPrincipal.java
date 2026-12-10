package com.driveeasy.crfms.security;

import com.driveeasy.crfms.entity.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;

/** Authenticated principal carried in the SecurityContext. */
public class AppPrincipal implements UserDetails {
    private final Long id; private final String email; private final String passwordHash;
    private final Role role; private final boolean active; private final String fullName;

    public AppPrincipal(User u) {
        this.id = u.getId(); this.email = u.getEmail(); this.passwordHash = u.getPasswordHash();
        this.role = u.getRole(); this.active = u.isActive(); this.fullName = u.getFullName();
    }
    public Long getId() { return id; }
    public Role getRole() { return role; }
    public String getFullName() { return fullName; }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return List.of(new SimpleGrantedAuthority("ROLE_" + role.name())); }
    @Override public String getPassword() { return passwordHash; }
    @Override public String getUsername() { return email; }
    @Override public boolean isEnabled() { return active; }
}
