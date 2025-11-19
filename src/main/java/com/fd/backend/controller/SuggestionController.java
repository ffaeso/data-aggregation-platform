package com.fd.backend.controller;

import com.fd.backend.service.ISuggestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(
    name = "Suggestion Endpoints",
    description = "Autocomplete/suggestion endpoints for page paths and campaign names")
@RestController
@RequestMapping(path = "/api/suggestions", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Slf4j
public class SuggestionController {

  private final ISuggestionService suggestionService;

  @GetMapping("/page-paths")
  @Operation(
      summary = "Get page path suggestions",
      description =
          "Returns up to 50 page path suggestions based on user input for autocomplete functionality.\n\n"
              + "**Matching behavior:**\n"
              + "- Case-insensitive partial matching (ILIKE)\n"
              + "- Returns distinct page paths only\n\n"
              + "**Ordering:**\n"
              + "1. Paths that **start with** the input (prefix matches) come first\n"
              + "2. Then ordered by **length** (shorter paths first)\n"
              + "3. Then **alphabetically** as tiebreaker\n\n"
              + "**Examples:**\n"
              + "- Input: `ballet` → Returns: `/ballet-nights/`, `/ballet-nights/tickets`, `/whats-on/ballet-decadance/`\n"
              + "- Input: `` (empty) → Returns: All distinct page paths (up to 50)\n\n"
              + "**Use case:** Autocomplete when creating/updating shows to prevent invalid page path associations",
      responses = {
        @ApiResponse(
            responseCode = "200",
            description = "Suggestions retrieved successfully",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    array = @ArraySchema(schema = @Schema(implementation = String.class))))
      })
  public ResponseEntity<List<String>> getPagePathSuggestions(
      @Parameter(
              description = "Search query for filtering page paths (case-insensitive)",
              example = "ballet")
          @RequestParam(required = false, defaultValue = "")
          String query) {
    log.info("REST request to get page path suggestions for query: {}", query);
    List<String> suggestions = suggestionService.getPagePathSuggestions(query);
    return ResponseEntity.ok(suggestions);
  }

  @GetMapping("/campaign-names")
  @Operation(
      summary = "Get campaign name suggestions",
      description =
          "Returns up to 50 campaign name suggestions based on user input for autocomplete functionality.\n\n"
              + "**Matching behavior:**\n"
              + "- Case-insensitive partial matching (ILIKE)\n"
              + "- Returns distinct campaign names only\n\n"
              + "**Ordering:**\n"
              + "1. Names that **start with** the input (prefix matches) come first\n"
              + "2. Then ordered by **length** (shorter names first)\n"
              + "3. Then **alphabetically** as tiebreaker\n\n"
              + "**Examples:**\n"
              + "- Input: `TOF` → Returns: `TOF_DECADANCE_13.11.2025`, `TOF_BNNYD_CBO_Flex`\n"
              + "- Input: `` (empty) → Returns: All distinct campaign names (up to 50)\n\n"
              + "**Use case:** Autocomplete when creating/updating shows to prevent invalid campaign associations",
      responses = {
        @ApiResponse(
            responseCode = "200",
            description = "Suggestions retrieved successfully",
            content =
                @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    array = @ArraySchema(schema = @Schema(implementation = String.class))))
      })
  public ResponseEntity<List<String>> getCampaignNameSuggestions(
      @Parameter(
              description = "Search query for filtering campaign names (case-insensitive)",
              example = "TOF")
          @RequestParam(required = false, defaultValue = "")
          String query) {
    log.info("REST request to get campaign name suggestions for query: {}", query);
    List<String> suggestions = suggestionService.getCampaignNameSuggestions(query);
    return ResponseEntity.ok(suggestions);
  }
}
