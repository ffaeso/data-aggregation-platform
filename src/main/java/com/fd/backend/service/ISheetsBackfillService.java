package com.fd.backend.service;

import com.fd.backend.dto.BackfillResponseDto;

/**
 * Service interface for backfilling legacy ballet sales data from Google Sheets.
 */
public interface ISheetsBackfillService {
    /**
     * Backfills legacy ballet sales data from Google Sheets.
     * Creates records with data_source = "LEGACY".
     *
     * @return BackfillResponseDto containing count of processed, skipped, and error records
     */
    BackfillResponseDto backfillLegacyFromSheets();
}