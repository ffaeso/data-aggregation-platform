package com.fd.backend.mapper;

import com.fd.backend.dto.user.UserDto;
import com.fd.backend.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserDto toUserDto(User user) {
        return new UserDto(
                user.getUuid(),
                user.getUsername(),
                user.isEnabled(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getAuthorities(),
                user.isAccountNonLocked(),
                user.isAccountNonExpired(),
                user.isCredentialsNonExpired());
  }
}
