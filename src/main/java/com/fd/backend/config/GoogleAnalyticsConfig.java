package com.fd.backend.config;

import com.google.analytics.data.v1beta.BetaAnalyticsDataClient;
import com.google.analytics.data.v1beta.BetaAnalyticsDataSettings;
import com.google.auth.oauth2.ServiceAccountCredentials;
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
