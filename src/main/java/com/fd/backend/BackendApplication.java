package com.fd.backend;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
@OpenAPIDefinition(
        info = @Info(
                title = "Data Platform API Docs",
                description = "API Documentation for Fundamentally Dance Backend",
                version = "v1",
                contact = @Contact(name = "Austin Sofaer", email = "austinsofaer@gmail.com")
        )
)
public class BackendApplication {

  static void main(String[] args) {
    SpringApplication.run(BackendApplication.class, args);
  }
}
