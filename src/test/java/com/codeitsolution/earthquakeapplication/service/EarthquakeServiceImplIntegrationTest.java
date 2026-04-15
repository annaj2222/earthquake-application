package com.codeitsolution.earthquakeapplication.service;

import com.codeitsolution.earthquakeapplication.dto.EarthquakeDTO;
import com.codeitsolution.earthquakeapplication.entity.Earthquake;
import com.codeitsolution.earthquakeapplication.repository.EarthquakeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Import;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

@SpringBootTest(properties =
        {
        "spring.datasource.url=jdbc:h2:mem:earthquake_db;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.main.allow-bean-definition-overriding=true",
        "spring.web.resources.static-locations=classpath:/static/",
        "usgs.geojson.endpoint=https://fake-usgs-url.com"
})
@Import(EarthquakeServiceImplIntegrationTest.MockConfig.class)
class EarthquakeServiceImplIntegrationTest {

    private static final String FAKE_URL = "https://fake-usgs-url.com";

    @Autowired
    private EarthquakeService earthquakeService;

    @Autowired
    private EarthquakeRepository earthquakeRepository;

    @Autowired
    private RestTemplate restTemplate;

    @BeforeEach
    void setUp()
    {
        earthquakeRepository.deleteAll();
        reset(restTemplate);
    }

    @Test
    void fetchAndSave_shouldReplaceExistingRecordsAndPersistOnlyFilteredEarthquakes()
    {
        earthquakeRepository.save(buildEarthquake("old-eq", 4.4, Instant.parse("2026-04-15T10:00:00Z")));
        EarthquakeDTO dto = new EarthquakeDTO();
        dto.setEvents(List.of(
                buildEvent("eq-1", 3.6, "20km N of Skopje", "Earthquake A", 1713172800000L),
                buildEvent("eq-2", 1.4, "Small place", "Filtered Out", 1713172900000L)
        ));
        when(restTemplate.getForObject(eq(FAKE_URL), eq(EarthquakeDTO.class))).thenReturn(dto);
        List<Earthquake> saved = earthquakeService.fetchAndSave();
        List<Earthquake> stored = earthquakeRepository.findAll();
        assertThat(saved).hasSize(1);
        assertThat(stored).hasSize(1);
        assertThat(stored.get(0).getId()).isEqualTo("eq-1");
        assertThat(stored.get(0).getMagnitude()).isEqualTo(3.6);
    }

    @Test
    void getByMagnitudeAndTime_shouldQueryRealDatabaseState()
    {
        earthquakeRepository.saveAll(List.of(
                buildEarthquake("eq-1", 2.5, Instant.parse("2026-04-15T09:00:00Z")),
                buildEarthquake("eq-2", 4.8, Instant.parse("2026-04-15T12:00:00Z")),
                buildEarthquake("eq-3", 5.2, Instant.parse("2026-04-15T13:30:00Z"))
        ));

        List<Earthquake> result = earthquakeService.getByMagnitudeAndTime(
                4.0,
                Instant.parse("2026-04-15T12:30:00Z")
        );

        assertThat(result)
                .hasSize(1)
                .extracting(Earthquake::getId)
                .containsExactly("eq-3");
    }

    @Test
    void deleteEarthquake_shouldRemoveStoredEntityFromDatabase()
    {
        earthquakeRepository.save(buildEarthquake("eq-delete", 3.3, Instant.parse("2026-04-15T11:00:00Z")));
        earthquakeService.deleteEarthquake("eq-delete");
        assertThat(earthquakeRepository.existsById("eq-delete")).isFalse();
    }

    private EarthquakeDTO.SeismicEvent buildEvent(String id, double magnitude, String place, String title, long time)
    {
        EarthquakeDTO.SeismicProperties properties = new EarthquakeDTO.SeismicProperties();
        properties.setMag(magnitude);
        properties.setPlace(place);
        properties.setTitle(title);
        properties.setMagType("ml");
        properties.setTime(time);
        EarthquakeDTO.SeismicGeometry geometry = new EarthquakeDTO.SeismicGeometry();
        geometry.setCoordinates(List.of(21.43, 41.99, 11.2));
        EarthquakeDTO.SeismicEvent event = new EarthquakeDTO.SeismicEvent();
        event.setId(id);
        event.setProperties(properties);
        event.setGeometry(geometry);
        return event;
    }

    private Earthquake buildEarthquake(String id, double magnitude, Instant occurredAt)
    {
        return Earthquake.builder()
                .id(id)
                .locationDescription("Stored place")
                .eventTitle("Stored earthquake")
                .magnitude(magnitude)
                .magnitudeType("ml")
                .longitude(21.43)
                .latitude(41.99)
                .depth(11.2)
                .occurredAt(occurredAt)
                .build();
    }

    @TestConfiguration
    static class MockConfig
    {
        @Bean
        @Primary
        RestTemplate restTemplate() {
            return Mockito.mock(RestTemplate.class);
        }
    }
}
