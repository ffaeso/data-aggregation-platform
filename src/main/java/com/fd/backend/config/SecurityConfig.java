package com.fd.backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fd.backend.dto.ErrorResponseDto;
import com.fd.backend.dto.ResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

  private static final int SALT_LENGTH = 16;
  private static final int HASH_LENGTH = 32;
  private static final int PARALLELISM = 1;
  private static final int MEMORY = 65536;
  private static final int ITERATIONS = 3;
  private final ObjectMapper objectMapper;

  @Value("${security.csrf.enabled:true}")
  private boolean csrfEnabled;

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http.csrf(
            csrf -> {
              if (!csrfEnabled) {
                csrf.disable();
              }
            })
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers("/api/auth/**")
                    .permitAll()
                    .requestMatchers(
                        "/",
                        "/index.html",
                        "/*.js",
                        "/*.css",
                        "/*.ico",
                        "/*.png",
                        "/*.jpg",
                        "/*.svg",
                        "/assets/**",
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/swagger-resources/**")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .formLogin(
            form ->
                form.loginProcessingUrl("/api/auth/login")
                    .successHandler(authenticationSuccessHandler())
                    .failureHandler(authenticationFailureHandler())
                    .permitAll())
        .logout(
            logout ->
                logout
                    .logoutUrl("/api/auth/logout")
                    .logoutSuccessHandler(logoutSuccessHandler())
                    .permitAll())
        .exceptionHandling(ex -> ex.authenticationEntryPoint(this::handleAuthenticationException));

    return http.build();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    // use argon2 for maximum security
    return new Argon2PasswordEncoder(SALT_LENGTH, HASH_LENGTH, ITERATIONS, MEMORY, PARALLELISM);
  }

  private void handleAuthenticationException(
      HttpServletRequest request, HttpServletResponse response, AuthenticationException exception)
      throws IOException {
    var errorResponse =
        new ErrorResponseDto(
            request.getRequestURI(),
            HttpStatus.UNAUTHORIZED.toString(),
            "Authentication required",
            LocalDateTime.now());

    response.setStatus(HttpStatus.UNAUTHORIZED.value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
  }

  private AuthenticationSuccessHandler authenticationSuccessHandler() {
    return (request, response, authentication) -> {
      response.setStatus(HttpStatus.OK.value());
      response.setContentType(MediaType.APPLICATION_JSON_VALUE);

      var responseBody = new ResponseDto(HttpStatus.OK.toString(), "Successfully authenticated");
      response.getWriter().write(objectMapper.writeValueAsString(responseBody));
    };
  }

  private AuthenticationFailureHandler authenticationFailureHandler() {
    return (request, response, exception) -> {
      var errorResponse =
          new ErrorResponseDto(
              request.getRequestURI(),
              HttpStatus.UNAUTHORIZED.toString(),
              "Authentication failed, invalid credentials",
              LocalDateTime.now());

      response.setStatus(HttpStatus.UNAUTHORIZED.value());
      response.setContentType(MediaType.APPLICATION_JSON_VALUE);
      response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    };
  }

  private LogoutSuccessHandler logoutSuccessHandler() {
    return (request, response, authentication) -> {
      response.setStatus(HttpStatus.OK.value());
      response.setContentType(MediaType.APPLICATION_JSON_VALUE);

      var responseBody = new ResponseDto(HttpStatus.OK.toString(), "Successfully logged out");
      response.getWriter().write(objectMapper.writeValueAsString(responseBody));
    };
  }
}
