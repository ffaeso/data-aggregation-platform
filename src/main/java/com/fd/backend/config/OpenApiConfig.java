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
                .description(
                    "Authenticate with username and password to access protected endpoints.\n\n"
                        + "**Authentication Flow:**\n"
                        + "1. Send POST request with username and password (form-urlencoded)\n"
                        + "2. On success, receive a session cookie: `FundamentallyDanceDataPlatformID`\n"
                        + "3. Browser automatically includes this cookie in subsequent requests\n"
                        + "4. Cookie remains valid until logout or session expiration\n\n"
                        + "**Cookie Details:**\n"
                        + "- Name: `FundamentallyDanceDataPlatformID`\n"
                        + "- HttpOnly: true (not accessible via JavaScript)\n"
                        + "- Secure: true (only sent over HTTPS in production)\n"
                        + "- SameSite: Lax (prevents CSRF attacks)\n\n"
                        + "**Testing:**\n"
                        + "- Check browser DevTools → Application/Storage → Cookies to view the cookie\n"
                        + "- Use 'Try it out' in Swagger UI - cookie is managed automatically")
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
                .description(
                    "Invalidates the current user session on the server.\n\n"
                        + "**What happens:**\n"
                        + "1. Current session is destroyed on the server\n"
                        + "2. `FundamentallyDanceDataPlatformID` cookie becomes invalid/stale (but remains in browser)\n"
                        + "3. User must login again to get a new valid session\n\n"
                        + "**Note:** After logout, the cookie still exists in your browser but any requests using it will return 401 Unauthorized.")
                .responses(
                    new ApiResponses()
                        .addApiResponse(
                            "200",
                            new ApiResponse()
                                .description(
                                    "Logout successful. Session has been invalidated."))));
  }
}
