package com.fd.backend.dto.user;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.UUID;
import org.springframework.security.core.GrantedAuthority;

public record UserDto(
    UUID id,
    String username,
    Boolean enabled,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    Collection<? extends GrantedAuthority> authorities,
    Boolean accountNonLocked,
    Boolean accountNonExpired,
    Boolean credentialsNonExpired) {}
