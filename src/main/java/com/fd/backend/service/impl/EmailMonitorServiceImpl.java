package com.fd.backend.service.impl;

import com.fd.backend.config.EmailConfig;
import com.fd.backend.exception.EmailProcessingException;
import com.fd.backend.service.IEmailMonitorService;
import com.fd.backend.service.helper.EmailProcessingHelper;
import jakarta.mail.*;
import jakarta.mail.search.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailMonitorServiceImpl implements IEmailMonitorService {

    private final EmailConfig emailConfig;
    private final EmailProcessingHelper emailProcessingHelper;

    /**
     * Checks for new emails every day at 2:00 PM MYT
     */
    @Scheduled(cron = "0 0 14 * * *", zone = "Asia/Kuala_Lumpur")
    @Override
    public void monitorEmails() {
        try {
            Store store = null;
            Folder inbox = null;

            Session session = emailConfig.getMailSession();
            store = session.getStore(emailConfig.getProtocol());
            store.connect(
                    emailConfig.getHost(),
                    emailConfig.getUsername(),
                    emailConfig.getPassword()
            );

            inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_WRITE);

            Date yesterday = Date.from(
                    LocalDateTime.now()
                            .minusDays(1)
                            .atZone(ZoneId.of("Asia/Kuala_Lumpur"))
                            .toInstant()
            );

            SearchTerm unreadTerm = new FlagTerm(new Flags(Flags.Flag.SEEN), false);
            SearchTerm dateTerm = new ReceivedDateTerm(ComparisonTerm.GE, yesterday);
            SearchTerm combinedTerm = new AndTerm(unreadTerm, dateTerm);

            Message[] messages = inbox.search(combinedTerm);

            Message latestMatchingEmail = findLatestMatchingEmail(messages);

            if (latestMatchingEmail != null) {
                emailProcessingHelper.processEmail(latestMatchingEmail);
                markOtherEmailsAsRead(messages, latestMatchingEmail);
            }

            closeConnections(inbox, store);
        }
        catch (Exception e) {
            log.error("Error during email monitoring: {}", e.getMessage(), e);
            throw new EmailProcessingException("Email monitoring failed", e);
        }
    }

    private Message findLatestMatchingEmail(Message[] messages) throws MessagingException {
        Message latestMatchingEmail = null;
        Date latestDate = null;

        for (Message message : messages) {
            if (emailProcessingHelper.isExpectedEmail(message)) {
                Date messageDate = message.getSentDate();

                if (latestDate == null || messageDate.after(latestDate)) {
                    latestDate = messageDate;
                    latestMatchingEmail = message;
                }
            }
        }

        return latestMatchingEmail;
    }

    private void markOtherEmailsAsRead(Message[] messages, Message latestMatchingEmail) throws MessagingException {
        for (Message message : messages) {
            if (message != latestMatchingEmail && emailProcessingHelper.isExpectedEmail(message)) {
                message.setFlag(Flags.Flag.SEEN, true);
            }
        }
    }

    private void closeConnections(Folder inbox, Store store) throws MessagingException {
        if (inbox != null && inbox.isOpen()) {
            inbox.close(false);
        }
        if (store != null && store.isConnected()) {
            store.close();
        }
    }

    public void testEmailNow() {
        log.info("MANUAL EMAIL CHECK TRIGGERED");
        log.info("Checking inbox for emails...");
        monitorEmails();
        log.info("Email check complete");
    }
}