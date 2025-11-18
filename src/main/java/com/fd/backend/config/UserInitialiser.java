package com.fd.backend.config;

import com.fd.backend.entity.User;
import com.fd.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserInitialiser implements ApplicationRunner {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  @Value("${user.admin.username}")
  private String adminUsername;

  @Value("${user.admin.password}")
  private String adminPassword;

  private boolean isUnresolved(String value) {
    return value == null || value.isBlank() || value.matches("\\$?\\{.*\\}");
  }

  @Override
  public void run(ApplicationArguments args) throws Exception {
    // create new admin user
    if (isUnresolved(adminUsername) || isUnresolved(adminPassword)) {
      log.warn("Admin credentials not provided, empty, or unresolved. Skipping user initialisation");
      return;
    }

    if (userRepository.findByUsername(adminUsername).isPresent()) {
      log.info("Admin user '{}' already exists. Skipping.", adminUsername);
      return;
    }

    adminUsername = adminUsername.trim();
    adminPassword = passwordEncoder.encode(adminPassword);

    var user =
        User.builder().username(adminUsername).password(adminPassword).role("ADMIN").enabled(true).build();
    userRepository.save(user);
    log.info("Admin user '{}' created successfully.", adminUsername);
  }
}
