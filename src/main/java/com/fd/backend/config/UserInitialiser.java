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

  @Value("${accounts.master.username}")
  private String masterAccountUsername;

  @Value("${accounts.master.password}")
  private String masterAccountPassword;

  private boolean isUnresolved(String value) {
    return value == null || value.isBlank() || value.matches("\\$?\\{.*\\}");
  }

  @Override
  public void run(ApplicationArguments args) throws Exception {
    // create new admin user
    if (isUnresolved(masterAccountUsername) || isUnresolved(masterAccountPassword)) {
      log.warn("Master credentials not provided, empty, or unresolved. Skipping user initialisation");
      return;
    }

    if (userRepository.findByUsername(masterAccountUsername).isPresent()) {
      log.info("Master user '{}' already exists. Skipping.", masterAccountUsername);
      return;
    }

    masterAccountUsername = masterAccountUsername.trim();
    masterAccountPassword = passwordEncoder.encode(masterAccountPassword);

    var user =
        User.builder().username(masterAccountUsername).password(masterAccountPassword).role("MASTER").enabled(true).build();
    userRepository.save(user);
    log.info("Master user '{}' created successfully.", masterAccountUsername);
  }
}
