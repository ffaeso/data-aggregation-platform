package com.fd.backend.config;

import jakarta.mail.Session;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

@Configuration
@Getter
public class EmailConfig {
    @Value("${email.host}")
    private String host;

    @Value("${email.username}")
    private String username;

    @Value("${email.password}")
    private String password;

    @Value("${email.port:993}")
    private Integer port;

    @Value("${email.protocol:imaps}")
    private String protocol;

    @Value("${email.expected-sender}")
    private String expectedSender;

    @Value("${email.subject-starts-with}")
    private String subjectStartsWith;

    public Session getMailSession() {
        Properties props = new Properties();
        props.put("mail.store.protocol", protocol);
        props.put("mail." + protocol + ".host", host);
        props.put("mail." + protocol + ".port", port);
        props.put("mail." + protocol + ".ssl.enable", "true");

        return Session.getInstance(props);
    }
}