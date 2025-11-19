package com.fd.backend.config;

import java.io.IOException;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * Configuration to serve frontend SPA and handle client-side routing. All non-API requests are
 * forwarded to index.html so Angular router can handle them.
 */
@Configuration
public class ClientAppConfig implements WebMvcConfigurer {

  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    registry
        .addResourceHandler("/**")
        .addResourceLocations("classpath:/static/")
        .resourceChain(true)
        .addResolver(
            new PathResourceResolver() {

              @Override
              protected Resource getResource(String resourcePath, Resource location)
                  throws IOException {
                Resource resource = location.createRelative(resourcePath);

                // if requested resource exists (e.g. JS, CSS, images), serve it
                if (resource.exists() && resource.isReadable()) {
                  return resource;
                }

                // otherwise, forward to index.html for Angular to handle routing
                // skip API requests (handled by Spring controllers)
                if (!resourcePath.startsWith("/api")) {
                  return new ClassPathResource("/static/index.html");
                }

                return null;
              }
            });
  }
}
