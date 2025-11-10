package com.fd.backend.config;

import com.google.analytics.data.v1beta.BetaAnalyticsDataClient;
import com.google.analytics.data.v1beta.BetaAnalyticsDataSettings;
import com.google.auth.oauth2.ServiceAccountCredentials;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
@ConfigurationProperties(prefix = "google.analytics")
@Data
@Slf4j
public class GoogleAnalyticsConfig {
    private String propertyId;
    private CredentialsProperties credentials;

    @PostConstruct
    public void validate() {
        requireNonBlank(propertyId, "google.analytics.property-id");
        if (credentials == null) {
            throw new IllegalStateException("google.analytics.credentials must be configured");
        }
        requireNonBlank(credentials.getType(), "google.analytics.credentials.type");
        requireNonBlank(credentials.getProjectId(), "google.analytics.credentials.project-id");
        requireNonBlank(credentials.getPrivateKeyId(), "google.analytics.credentials.private-key-id");
        requireNonBlank(credentials.getPrivateKey(), "google.analytics.credentials.private-key");
        requireNonBlank(credentials.getClientEmail(), "google.analytics.credentials.client-email");
        requireNonBlank(credentials.getClientId(), "google.analytics.credentials.client-id");
        requireNonBlank(credentials.getAuthUri(), "google.analytics.credentials.auth-uri");
        requireNonBlank(credentials.getTokenUri(), "google.analytics.credentials.token-uri");
        requireNonBlank(credentials.getAuthProviderCertUrl(), "google.analytics.credentials.auth-provider-cert-url");
        requireNonBlank(credentials.getClientCertUrl(), "google.analytics.credentials.client-cert-url");
        log.info("Google Analytics configured for property: {}", propertyId);
    }

    private void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank() || value.startsWith("${")) {
            log.error("{} must be configured", fieldName);
            throw new IllegalStateException(fieldName + " must be configured");
        }
    }

    @Bean
    public BetaAnalyticsDataClient betaAnalyticsDataClient() throws IOException {
        log.info("Initialising Google Analytics Data API client for property: {}", propertyId);

        ServiceAccountCredentials serviceAccountCredentials = ServiceAccountCredentials.newBuilder()
                .setClientEmail(credentials.getClientEmail())
                .setPrivateKeyId(credentials.getPrivateKeyId())
                .setPrivateKeyString(credentials.getPrivateKey())
                .setProjectId(credentials.getProjectId())
                .build();

        BetaAnalyticsDataSettings betaAnalyticsDataSettings = BetaAnalyticsDataSettings.newBuilder()
                .setCredentialsProvider(() -> serviceAccountCredentials)
                .build();

        log.info("Google Analytics Data API client initialised successfully");
        return BetaAnalyticsDataClient.create(betaAnalyticsDataSettings);
    }

    @Data
    public static class CredentialsProperties {
        private String type;
        private String projectId;
        private String privateKeyId;
        private String privateKey;
        private String clientEmail;
        private String clientId;
        private String authUri;
        private String tokenUri;
        private String authProviderCertUrl;
        private String clientCertUrl;
    }
}
