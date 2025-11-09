package com.fd.backend.controller;

import com.fd.backend.dto.ResponseDto;
import com.fd.backend.service.IGoogleAnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/ga", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Slf4j
public class GoogleAnalyticsController {
  private final IGoogleAnalyticsService googleAnalyticsService;

  @PostMapping("/backfill")
  public ResponseEntity<ResponseDto> triggerBackfill() {
    log.info("Backfill endpoint triggered");
    googleAnalyticsService.backfill();

    return ResponseEntity.ok(
        new ResponseDto(HttpStatus.OK.toString(), "Backfill completed sucecssfully"));
  }
}
