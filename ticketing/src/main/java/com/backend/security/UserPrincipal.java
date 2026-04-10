package com.backend.security;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.backend.entity.User;

public class UserPrincipal implements UserDetails {

    User user;

    public UserPrincipal(User user){
        this.user=user;

    }
    @Override
    public String getUsername() {
        return user.getEmail();
    }
    

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        Set<GrantedAuthority> authorities = new HashSet<>();

        // Add ROLE
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));

        // Add PERMISSIONS
        user.getRole().getPermissions().forEach(permission ->
                authorities.add(new SimpleGrantedAuthority(permission.name()))
        );

        return authorities;
    }

    @Override
    public @Nullable String getPassword() {
        return user.getPassword();
    }
//
//    @Override
//    public String getUsername() {
//        return user.getEmail();
//    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
