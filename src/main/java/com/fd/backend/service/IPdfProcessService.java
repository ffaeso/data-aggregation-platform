package com.fd.backend.service;

import com.fd.backend.dto.PdfUploadResponseDto;

import java.io.File;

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
     */
    PdfUploadResponseDto processPdfFile(File pdfFile);
}