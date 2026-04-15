package com.codeitsolution.earthquakeapplication.dto;
import com.codeitsolution.earthquakeapplication.entity.Earthquake;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.Instant;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EarthquakeDTO
{
    @JsonProperty("features")
    private List<SeismicEvent> events;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SeismicEvent
    {
        @JsonProperty("id")
        private String id;
        @JsonProperty("properties")
        private SeismicProperties properties;
        @JsonProperty("geometry")
        private SeismicGeometry geometry;

        public Earthquake toEntity() {
            if (properties == null || geometry == null)
            {
                throw new IllegalArgumentException("Missing properties or geometry for earthquake id: " + id);
            }
            if (geometry.getCoordinates() == null || geometry.getCoordinates().size() < 3) {
                throw new IllegalArgumentException("Invalid coordinates for earthquake id: " + id);
            }
            return Earthquake.builder()
                    .id(id)
                    .eventTitle(properties.getTitle())
                    .locationDescription(properties.getPlace())
                    .magnitude(properties.getMag())
                    .magnitudeType(properties.getMagType())
                    .occurredAt(Instant.ofEpochMilli(properties.getTime()))
                    .longitude(geometry.getCoordinates().get(0))
                    .latitude(geometry.getCoordinates().get(1))
                    .depth(geometry.getCoordinates().get(2))
                    .build();
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SeismicGeometry {
        @JsonProperty("coordinates")
        private List<Double> coordinates;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SeismicProperties
    {
        @JsonProperty("mag")
        private Double mag;
        @JsonProperty("place")
        private String place;
        @JsonProperty("time")
        private Long time;
        @JsonProperty("title")
        private String title;
        @JsonProperty("magType")
        private String magType;
    }
}