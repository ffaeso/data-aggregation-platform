package com.fd.backend.service;

import java.util.List;

public interface ISuggestionService {

  /**
   * Get page path suggestions based on user input.
   *
   * <p>Returns up to 50 distinct page paths that match the search query, ordered by relevance
   * (prefix matches first, then by length, then alphabetically).
   *
   * @param input The search query (case-insensitive partial match)
   * @return List of matching page paths
   */
  List<String> getPagePathSuggestions(String input);

  /**
   * Get campaign name suggestions based on user input.
   *
   * <p>Returns up to 50 distinct campaign names that match the search query, ordered by relevance
   * (prefix matches first, then by length, then alphabetically).
   *
   * @param input The search query (case-insensitive partial match)
   * @return List of matching campaign names
   */
  List<String> getCampaignNameSuggestions(String input);
}
