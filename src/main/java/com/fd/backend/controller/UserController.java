package com.fd.backend.controller;

import com.fd.backend.dto.general.ErrorResponseDto;
import com.fd.backend.dto.user.UserDto;
import com.fd.backend.entity.User;
import com.fd.backend.mapper.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
@RequestMapping(path = "/api/users", produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j
public class UserController {

  private final UserMapper userMapper;

  @GetMapping("/me")
  @Operation(
      summary = "Get current authenticated user",
      description =
          """
                      Returns details of the currently authenticated user.

                      **Requirements:**
                      - Must be authenticated via `/api/auth/login` first
                      - Valid `FundamentallyDanceDataPlatformID` session cookie required
                      - Browser automatically includes the cookie in requests

                      **Response includes:**
                      - Username (email address)
                      - Account status (enabled, locked, expired)
                      - User roles and authorities
                      - Account creation and last update timestamps

                      **Use cases:**
                      - Verify current session is valid
                      - Display logged-in user info in UI
                      - Check user permissions/roles""",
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
    var userDto = userMapper.toUserDto(user);
    return ResponseEntity.ok(userDto);
  }
}
