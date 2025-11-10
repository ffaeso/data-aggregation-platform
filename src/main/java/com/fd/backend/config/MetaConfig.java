package com.fd.backend.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration for Meta Marketing API.
 *
 * <p>Reads credentials from application.yaml/application-local.yaml under "meta" prefix.
 *
 * <p>Required configuration:
 *
 * <ul>
 *   <li>ad-account-id: Ad Account ID (format: act_XXXXXXXXX)
 *   <li>access-token: System User token (never expires)
 * </ul>
 */
@Component
@ConfigurationProperties(prefix = "meta")
@Data
@Slf4j
public class MetaConfig {
  /** Ad Account ID from Meta Ads Manager (format: act_XXXXXXXXX) */
  private String adAccountId;

  /** System User access token (never expires) */
  private String accessToken;

  @PostConstruct
  public void validate() {
    requireNonBlank(adAccountId, "meta.ad-account-id");
    requireNonBlank(accessToken, "meta.access-token");
    log.info("Meta Marketing API configured for ad account: {}", adAccountId);
  }

  private void requireNonBlank(String value, String fieldName) {
    if (value == null || value.isBlank() || value.startsWith("${")) {
      log.error("{} must be configured", fieldName);
      throw new IllegalStateException(fieldName + " must be configured");
    }
  }
}
