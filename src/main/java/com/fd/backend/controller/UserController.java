package com.fd.backend.controller;

import com.fd.backend.dto.ErrorResponseDto;
import com.fd.backend.dto.UserDto;
import com.fd.backend.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
  @Operation(
      summary = "Get current authenticated user",
      description =
          "Returns details of the currently authenticated user.\n\n"
              + "**Requirements:**\n"
              + "- Must be authenticated via `/api/auth/login` first\n"
              + "- Valid `FundamentallyDanceDataPlatformID` session cookie required\n"
              + "- Browser automatically includes the cookie in requests\n\n"
              + "**Response includes:**\n"
              + "- Username (email address)\n"
              + "- Account status (enabled, locked, expired)\n"
              + "- User roles and authorities\n"
              + "- Account creation and last update timestamps\n\n"
              + "**Use cases:**\n"
              + "- Verify current session is valid\n"
              + "- Display logged-in user info in UI\n"
              + "- Check user permissions/roles",
      responses = {
        @ApiResponse(
            responseCode = "200",
            description = "Current user details",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = UserDto.class))),
        @ApiResponse(
            responseCode = "401",
            description = "Not authenticated - missing or invalid session cookie",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponseDto.class)))
      })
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
