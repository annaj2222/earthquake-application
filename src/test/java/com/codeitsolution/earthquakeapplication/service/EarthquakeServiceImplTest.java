package com.codeitsolution.earthquakeapplication.service;

import com.codeitsolution.earthquakeapplication.dto.EarthquakeDTO;
import com.codeitsolution.earthquakeapplication.entity.Earthquake;
import com.codeitsolution.earthquakeapplication.exception.EarthquakeNotFoundException;
import com.codeitsolution.earthquakeapplication.repository.EarthquakeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EarthquakeServiceImplTest {

    @Mock
    private EarthquakeRepository earthquakeRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private EarthquakeServiceImpl earthquakeService;

    private static final String FAKE_URL = "https://fake-usgs-url.com";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(earthquakeService, "usgsUrl", FAKE_URL);
    }

    // ── fetchAndSave ──────────────────────────────────────────────

    @Test
    void fetchAndSave_shouldReturnSavedEarthquakes_whenApiRespondsCorrectly() {
        EarthquakeDTO mockResponse = buildMockResponse("eq1", 3.5, "10km N of City", "Test Earthquake");

        when(restTemplate.getForObject(FAKE_URL, EarthquakeDTO.class)).thenReturn(mockResponse);
        when(earthquakeRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        List<Earthquake> result = earthquakeService.fetchAndSave();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getMagnitude()).isEqualTo(3.5);

        verify(earthquakeRepository).deleteAll();
        verify(earthquakeRepository).saveAll(anyList());
    }

    @Test
    void fetchAndSave_shouldFilterOutEarthquakesWithMagnitudeBelow2() {
        EarthquakeDTO mockResponse = buildMockResponse("eq2", 1.2, "Some Place", "Small Quake");

        when(restTemplate.getForObject(FAKE_URL, EarthquakeDTO.class)).thenReturn(mockResponse);
        when(earthquakeRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        List<Earthquake> result = earthquakeService.fetchAndSave();

        assertThat(result).isEmpty();
    }

    @Test
    void fetchAndSave_shouldThrowException_whenApiIsUnavailable() {
        when(restTemplate.getForObject(FAKE_URL, EarthquakeDTO.class))
                .thenThrow(new RestClientException("Connection refused"));

        assertThatThrownBy(() -> earthquakeService.fetchAndSave())
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("USGS API is currently unavailable");
    }

    @Test
    void fetchAndSave_shouldThrowException_whenApiReturnsNull() {
        when(restTemplate.getForObject(FAKE_URL, EarthquakeDTO.class)).thenReturn(null);

        assertThatThrownBy(() -> earthquakeService.fetchAndSave())
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("empty response");
    }

    // ── getAllEarthquakes ─────────────────────────────────────────

    @Test
    void getAllEarthquakes_shouldReturnAllRecords() {
        List<Earthquake> mockList = List.of(
                buildEarthquake("eq1", 3.5),
                buildEarthquake("eq2", 4.1)
        );

        when(earthquakeRepository.findAll()).thenReturn(mockList);

        List<Earthquake> result = earthquakeService.getAllEarthquakes();

        assertThat(result).hasSize(2);
    }

    // ── getByMagnitude ────────────────────────────────────────────

    @Test
    void getByMagnitude_shouldReturnFilteredEarthquakes() {
        when(earthquakeRepository.findAllByMagnitudeGreaterThan(3.0))
                .thenReturn(List.of(buildEarthquake("eq1", 3.5)));

        List<Earthquake> result = earthquakeService.getByMagnitude(3.0);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getMagnitude()).isGreaterThan(3.0);
    }

    // ── getAfterTime ──────────────────────────────────────────────

    @Test
    void getAfterTime_shouldReturnEarthquakesAfterGivenTime() {
        Instant threshold = Instant.now().minusSeconds(3600);

        when(earthquakeRepository.findAllByOccurredAtAfter(threshold))
                .thenReturn(List.of(buildEarthquake("eq1", 3.5)));

        List<Earthquake> result = earthquakeService.getAfterTime(threshold);

        assertThat(result).hasSize(1);
    }

    // ── deleteEarthquake ──────────────────────────────────────────

    @Test
    void deleteEarthquake_shouldDeleteSuccessfully_whenIdExists() {
        when(earthquakeRepository.existsById("eq1")).thenReturn(true);

        earthquakeService.deleteEarthquake("eq1");

        verify(earthquakeRepository).deleteById("eq1");
    }

    @Test
    void deleteEarthquake_shouldThrowException_whenIdNotFound() {
        when(earthquakeRepository.existsById("invalid-id")).thenReturn(false);

        assertThatThrownBy(() -> earthquakeService.deleteEarthquake("invalid-id"))
                .isInstanceOf(EarthquakeNotFoundException.class)
                .hasMessageContaining("invalid-id");
    }

    // ── Helpers ───────────────────────────────────────────────────

    private EarthquakeDTO buildMockResponse(String id, double mag, String place, String title) {

        EarthquakeDTO.SeismicProperties props = new EarthquakeDTO.SeismicProperties();
        props.setMag(mag);
        props.setPlace(place);
        props.setTitle(title);
        props.setMagType("ml");
        props.setTime(Instant.now().toEpochMilli());

        EarthquakeDTO.SeismicGeometry geo = new EarthquakeDTO.SeismicGeometry();
        geo.setCoordinates(List.of(-120.5, 35.2, 10.0));

        EarthquakeDTO.SeismicEvent event = new EarthquakeDTO.SeismicEvent();
        event.setId(id);
        event.setProperties(props);
        event.setGeometry(geo);

        EarthquakeDTO dto = new EarthquakeDTO();
        dto.setEvents(List.of(event)); // ✔️ FIXED (НЕ features)

        return dto;
    }

    private Earthquake buildEarthquake(String id, double magnitude) {
        return Earthquake.builder()
                .id(id)
                .magnitude(magnitude)
                .locationDescription("Test Place")
                .eventTitle("Test Earthquake")
                .magnitudeType("ml")
                .occurredAt(Instant.now())
                .longitude(-120.5)
                .latitude(35.2)
                .depth(10.0)
                .build();
    }
}