package com.fd.backend.dto;

import java.time.LocalDateTime;
import java.util.Collection;
import org.springframework.security.core.GrantedAuthority;

public record UserDto(
    String username,
    Boolean enabled,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    Collection<? extends GrantedAuthority> authorities,
    Boolean accountNonLocked,
    Boolean accountNonExpired,
    Boolean credentialsNonExpired) {}
