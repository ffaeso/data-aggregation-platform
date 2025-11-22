package com.fd.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import lombok.*;

@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event extends AuditMetadata {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank(message = "event name is required")
  @Size(max = 255, message = "event name must not exceed 255 characters")
  @Column(name = "name", unique = true, nullable = false)
  private String name;

  @Size(max = 1000, message = "description must not exceed 1000 characters")
  @Column(name = "description")
  private String description;

  @Column(name = "campaign_start_date", nullable = false)
  @NotNull
  private LocalDate campaignStartDate;

  @Column(name = "campaign_end_date", nullable = false)
  @NotNull
  private LocalDate campaignEndDate;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "events_date", joinColumns = @JoinColumn(name = "event_id"))
  @Column(name = "event_date")
  @Builder.Default
  private Set<LocalDate> eventDates = new HashSet<>();

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "event_linked_pages", joinColumns = @JoinColumn(name = "event_id"))
  @Column(name = "page_path")
  @Builder.Default
  private Set<String> pagePaths = new HashSet<>();

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "event_campaigns", joinColumns = @JoinColumn(name = "event_id"))
  @Column(name = "campaign_name")
  @Builder.Default
  private Set<String> campaigns = new HashSet<>();
}
