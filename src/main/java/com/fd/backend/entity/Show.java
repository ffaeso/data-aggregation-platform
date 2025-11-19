package com.fd.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.HashSet;
import java.util.Set;
import lombok.*;

@Entity
@Table(name = "shows")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Show extends AuditMetadata {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank(message = "show name is required")
  @Size(max = 255, message = "show name must not exceed 255 characters")
  @Column(name = "name", unique = true, nullable = false)
  private String name;

  @Size(max = 1000, message = "description must not exceed 1000 characters")
  @Column(name = "description")
  private String description;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "show_linked_pages", joinColumns = @JoinColumn(name = "show_id"))
  @Column(name = "page_path")
  @Builder.Default
  private Set<String> pagePaths = new HashSet<>();

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "show_campaigns", joinColumns = @JoinColumn(name = "show_id"))
  @Column(name = "campaign_name")
  @Builder.Default
  private Set<String> campaigns = new HashSet<>();
}
