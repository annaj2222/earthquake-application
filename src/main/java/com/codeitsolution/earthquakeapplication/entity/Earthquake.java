package com.codeitsolution.earthquakeapplication.entity;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="earthquakes")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Earthquake {
  @Id
  private String id;
  private String locationDescription;
  private String eventTitle;
  private Double magnitude;
  private String magnitudeType;
  private Double longitude;
  private Double latitude;
  private Double depth;
  private Instant occurredAt;
}
