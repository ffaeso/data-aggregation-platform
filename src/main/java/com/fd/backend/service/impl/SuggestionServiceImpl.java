package com.fd.backend.service.impl;

import com.fd.backend.repository.GoogleAnalyticsMetricRepository;
import com.fd.backend.repository.MetaMetricRepository;
import com.fd.backend.service.ISuggestionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SuggestionServiceImpl implements ISuggestionService {

  private final GoogleAnalyticsMetricRepository gaMetricRepository;
  private final MetaMetricRepository metaMetricRepository;

  @Override
  @Transactional(readOnly = true)
  public List<String> getPagePathSuggestions(String input) {
    log.info("Fetching page path suggestions for input: {}", input);
    return gaMetricRepository.getPagePathSuggestions(input);
  }

  @Override
  @Transactional(readOnly = true)
  public List<String> getCampaignNameSuggestions(String input) {
    log.info("Fetching campaign name suggestions for input: {}", input);
    return metaMetricRepository.getCampaignNameSuggestions(input);
  }
}
