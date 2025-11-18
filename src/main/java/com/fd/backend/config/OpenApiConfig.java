package com.fd.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI customOpenAPI() {
    return new OpenAPI()
        .path("/api/auth/login", loginPath())
        .path("/api/auth/logout", logoutPath());
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  private PathItem loginPath() {
    Schema usernameSchema = new Schema().type("string").example("shepherd@thedigigoat.com");

    Schema passwordSchema = new Schema().type("string").example("turnipsquad");

    Schema loginSchema =
        new Schema()
            .type("object")
            .addProperty("username", usernameSchema)
            .addProperty("password", passwordSchema)
            .required(List.of("username", "password"));

    return new PathItem()
        .post(
            new Operation()
                .tags(List.of("Authentication"))
                .summary("User login")
                .description("Authenticate with username and password. " +
                    "Returns a session cookie (FundamentallyDanceDataPlatformID) that must be included in subsequent requests to access protected endpoints. " +
                    "Check browser DevTools (Application/Storage > Cookies) to view the cookie.")
                .requestBody(
                    new RequestBody()
                        .required(true)
                        .content(
                            new Content()
                                .addMediaType(
                                    "application/x-www-form-urlencoded",
                                    new MediaType().schema(loginSchema))))
                .responses(
                    new ApiResponses()
                        .addApiResponse("200", new ApiResponse().description("Login successful"))
                        .addApiResponse(
                            "401", new ApiResponse().description("Invalid credentials"))));
  }

  private PathItem logoutPath() {
    return new PathItem()
        .post(
            new Operation()
                .tags(List.of("Authentication"))
                .summary("User logout")
                .description("Invalidates the current user session. User must login again to access protected resources.")
                .responses(
                    new ApiResponses()
                        .addApiResponse(
                            "200",
                            new ApiResponse()
                                .description(
                                    "Logout successful. Session has been invalidated and cookie cleared."))));
  }
}
