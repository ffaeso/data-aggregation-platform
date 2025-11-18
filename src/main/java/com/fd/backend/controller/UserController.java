package com.fd.backend.controller;

import com.fd.backend.dto.UserDto;
import com.fd.backend.entity.User;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(
    name = "User Endpoints",
    description = "Endpoints and operations related to User i.e. get current user information")
@RestController
@RequestMapping(path = "/api/users", produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j
public class UserController {

  @GetMapping("/me")
  public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal User user) {
    var userDto =
        new UserDto(
            user.getUsername(),
            user.isEnabled(),
            user.getCreatedAt(),
            user.getUpdatedAt(),
            user.getAuthorities(),
            user.isAccountNonLocked(),
            user.isAccountNonExpired(),
            user.isCredentialsNonExpired());
    return ResponseEntity.ok(userDto);
  }
}
