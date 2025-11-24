package com.fd.backend.service.helper;

import com.fd.backend.config.EmailConfig;
import com.fd.backend.exception.EmailProcessingException;
import com.fd.backend.service.IPdfProcessService;
import jakarta.mail.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@AllArgsConstructor
@Slf4j
public class EmailProcessingHelper {

    private final EmailConfig emailConfig;
    private final IPdfProcessService pdfProcessService;

    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir") + "/ballet_email_attachments";

    public boolean isExpectedEmail(Message message) throws MessagingException {
        String subject = message.getSubject();
        return subject != null && !subject.trim().isEmpty();
    }

    public boolean processEmail(Message message) throws Exception {
        if (message.isMimeType("multipart/*")) {
            Multipart multipart = (Multipart) message.getContent();

            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart bodyPart = multipart.getBodyPart(i);

                if (isPdfAttachment(bodyPart)) {
                    return handlePdfAttachment(bodyPart);
                }
            }
        }
        return false;
    }

    private boolean isPdfAttachment(BodyPart bodyPart) throws MessagingException {
        String disposition = bodyPart.getDisposition();
        String contentType = bodyPart.getContentType();

        return Part.ATTACHMENT.equalsIgnoreCase(disposition)
                && contentType.toLowerCase().contains("pdf");
    }

    private boolean handlePdfAttachment(BodyPart bodyPart) throws Exception {
        String filename = bodyPart.getFileName();
        InputStream inputStream = bodyPart.getInputStream();

        File pdfFile = savePdfToTempFile(inputStream, filename);

        LocalDate reportDate = extractReportDateFromFilename(filename);

        log.info("Processing PDF: {} with report date: {}", filename, reportDate);

        var result = pdfProcessService.processPdfFile(pdfFile, reportDate);
        deleteTempFile(pdfFile);

        return result.success();
    }

    private LocalDate extractReportDateFromFilename(String filename) {
        Pattern pattern = Pattern.compile("(\\d{4}-\\d{2}-\\d{2})");
        Matcher matcher = pattern.matcher(filename);

        if (matcher.find()) {
            String dateStr = matcher.group(1);
            return LocalDate.parse(dateStr);
        }

        log.warn("Could not extract date from filename: {}, using current date", filename);
        return LocalDate.now();
    }

    private File savePdfToTempFile(InputStream inputStream, String filename) throws IOException {
        File tempDir = new File(TEMP_DIR);
        if (!tempDir.exists() && !tempDir.mkdirs()) {
            throw new EmailProcessingException("Failed to create temp directory: " + TEMP_DIR);
        }

        String threadSafeFilename = Thread.currentThread().threadId() + "_" + filename;
        File pdfFile = new File(TEMP_DIR, threadSafeFilename);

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
        if (file != null && file.exists() && !file.delete()) {
            log.warn("Failed to delete temporary file: {}", file.getAbsolutePath());
        }
    }
}