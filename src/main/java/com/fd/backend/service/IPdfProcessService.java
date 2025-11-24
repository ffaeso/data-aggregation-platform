package com.fd.backend.service;

import com.fd.backend.dto.PdfUploadResponseDto;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Service interface for processing BN pdf sales reports.
 * Extracts ticket sales data from pdf.
 */
public interface IPdfProcessService {
    /**
     * Processes a pdf and extracts sales data.
     *
     * @param pdfFile The pdf to process
     * @return PdfUploadResponseDto containing extraction results and metrics
     * @throws IOException if there's an error reading the pdf file
     */
    PdfUploadResponseDto processPdfFile(File pdfFile, LocalDate reportDate) throws IOException;
}