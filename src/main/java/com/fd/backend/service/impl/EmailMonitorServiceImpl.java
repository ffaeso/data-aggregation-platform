package com.fd.backend.service.impl;

import com.fd.backend.config.EmailConfig;
import com.fd.backend.dto.PdfUploadResponseDto;
import com.fd.backend.exception.EmailProcessingException;
import com.fd.backend.service.IEmailMonitorService;
import com.fd.backend.service.IPdfProcessService;
import jakarta.mail.*;
import jakarta.mail.search.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Service
@AllArgsConstructor
@Slf4j
public class EmailMonitorServiceImpl implements IEmailMonitorService {
    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir") + "/ballet_email_attachments";

    private final EmailConfig emailConfig;
    private final IPdfProcessService pdfProcessService;

    /**
     * Checks for new emails every day at 2:00 PM MYT
     */
    @PostConstruct
    @Scheduled(cron = "0 0 14 * * *", zone = "Asia/Kuala_Lumpur")
    @Override
    public void monitorEmails() {
        Store store = null;
        Folder inbox = null;

        try {
            // connect to email
            Session session = emailConfig.getMailSession();
            store = session.getStore(emailConfig.getProtocol());
            store.connect(
                    emailConfig.getHost(),
                    emailConfig.getUsername(),
                    emailConfig.getPassword()
            );

            // open inbox
            inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_WRITE);

            // search emails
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

            // find the latest matching email
            Message latestMatchingEmail = null;
            Date latestDate = null;

            for (Message message : messages) {
                if (isExpectedEmail(message)) {
                    Date messageDate = message.getSentDate();

                    if (latestDate == null || messageDate.after(latestDate)) {
                        latestDate = messageDate;
                        latestMatchingEmail = message;
                    }
                }
            }

            // process only the latest matching email
            if (latestMatchingEmail != null) {
                processEmail(latestMatchingEmail);

                // mark all other matching emails as read (so they don't get processed again)
                for (Message message : messages) {
                    if (message != latestMatchingEmail && isExpectedEmail(message)) {
                        message.setFlag(Flags.Flag.SEEN, true);
                    }
                }
            }

        } catch (Exception e) {
            log.error("Error during email monitoring", e);
            throw new EmailProcessingException("Error during email monitoring", e);

        } finally {
            // close connections after all processing is done
            try {
                if (inbox != null && inbox.isOpen()) {
                    inbox.close(false);
                }
                if (store != null && store.isConnected()) {
                    store.close();
                }
            } catch (Exception e) {
                log.error("Error closing email connections", e);
            }
        }
    }

    private boolean isExpectedEmail(Message message) {
        try {
            String subject = message.getSubject();
            String from = message.getFrom()[0].toString();
            String senderEmail = extractEmailAddress(from);

            boolean subjectMatches = subject != null &&
                    subject.contains("Ballet Nights");

            boolean senderMatches = senderEmail != null &&
                    senderEmail.equalsIgnoreCase(emailConfig.getExpectedSender());

            return subjectMatches && senderMatches;

        } catch (MessagingException e) {
            log.warn("Error checking if email matches expected criteria: {}", e.getMessage());
            return false;
        }
    }

    private String extractEmailAddress(String from) {
        if (from == null) {
            return null;
        }

        int start = from.indexOf("<");
        int end = from.indexOf(">");

        if (start != -1 && end != -1) {
            return from.substring(start + 1, end).trim();
        }

        return from.trim();
    }

    private void processEmail(Message message) throws Exception {
        if (message.isMimeType("multipart/*")) {
            Multipart multipart = (Multipart) message.getContent();

            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart bodyPart = multipart.getBodyPart(i);

                if (isPdfAttachment(bodyPart)) {
                    handlePdfAttachment(bodyPart, message);
                }
            }
        }

        message.setFlag(Flags.Flag.SEEN, true);
    }

    private boolean isPdfAttachment(BodyPart bodyPart) throws MessagingException {
        String disposition = bodyPart.getDisposition();
        String contentType = bodyPart.getContentType();

        return Part.ATTACHMENT.equalsIgnoreCase(disposition)
                && contentType.toLowerCase().contains("pdf");
    }

    private void handlePdfAttachment(BodyPart bodyPart, Message message) throws Exception {
        String filename = bodyPart.getFileName();
        InputStream inputStream = bodyPart.getInputStream();

        File pdfFile = savePdfToTempFile(inputStream, filename);

        try {
            PdfUploadResponseDto result = pdfProcessService.processPdfFile(pdfFile);

            if (result.success()) {
                message.setFlag(Flags.Flag.FLAGGED, true);
            } else {
                throw new EmailProcessingException("Pdf processing failed: " + result.message());
            }
        } finally {
            deleteTempFile(pdfFile);
        }
    }

    private File savePdfToTempFile(InputStream inputStream, String filename) throws Exception {
        File tempDir = new File(TEMP_DIR);
        if (!tempDir.exists() && !tempDir.mkdirs()) {
            throw new EmailProcessingException("Failed to create temporary directory: " + TEMP_DIR);
        }

        File pdfFile = new File(TEMP_DIR, filename);

        try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }

        return pdfFile;
    }

    private void deleteTempFile(File file) {
        if (file != null && file.exists()) {
            if (!file.delete()) {
                log.warn("Failed to delete temporary file: {}", file.getAbsolutePath());
            }
        }
    }

    public void testEmailNow() {
        System.out.println("\n MANUAL EMAIL CHECK TRIGGERED");
        System.out.println("Checking inbox for emails...\n");
        monitorEmails();
        System.out.println("Email check complete [][][][]\n");
    }
}