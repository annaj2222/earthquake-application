package com.codeitsolution.earthquakeapplication.service;

import com.codeitsolution.earthquakeapplication.dto.EarthquakeDTO;
import com.codeitsolution.earthquakeapplication.entity.Earthquake;
import com.codeitsolution.earthquakeapplication.exception.EarthquakeNotFoundException;
import com.codeitsolution.earthquakeapplication.repository.EarthquakeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor

public class EarthquakeServiceImpl implements EarthquakeService {

    private final EarthquakeRepository earthquakeRepository;
    private final RestTemplate restTemplate;

    @Value("${usgs.geojson.endpoint}")
    private String usgsUrl;

    @Override
    public List<Earthquake> fetchAndSave() {
        log.info("Fetching earthquake data from USGS API...");

        EarthquakeDTO response;

        try {
            response = restTemplate.getForObject(usgsUrl, EarthquakeDTO.class);
        } catch (RestClientException e) {
            log.error("Failed to reach USGS API: {}", e.getMessage());
            throw new RuntimeException("USGS API is currently unavailable. Please try again later.");
        }

        if (response == null || response.getEvents() == null) {
            log.warn("USGS API returned empty response.");
            throw new RuntimeException("Received empty response from USGS API.");
        }

        List<Earthquake> parsed = response.getEvents().stream()
                .filter(event -> event.getProperties() != null && event.getGeometry() != null)
                .filter(event -> event.getProperties().getMag() != null)
                .filter(event -> event.getProperties().getMag() > 2.0)
                .map(event -> {
                    try {
                        return event.toEntity();
                    } catch (Exception e) {
                        log.warn("Skipping invalid earthquake entry: {}", e.getMessage());
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();

        log.info("Parsed {} valid earthquakes with magnitude > 2.0", parsed.size());

        earthquakeRepository.deleteAll();
        log.info("Cleared existing earthquake records.");

        List<Earthquake> saved = earthquakeRepository.saveAll(parsed);
        log.info("Saved {} earthquakes to database.", saved.size());

        return saved;
    }

    @Override
    public List<Earthquake> getAllEarthquakes() {
        return earthquakeRepository.findAll();
    }

    @Override
    public List<Earthquake> getByMagnitude(Double minMagnitude) {
        return earthquakeRepository.findAllByMagnitudeGreaterThan(minMagnitude);
    }

    @Override
    public List<Earthquake> getAfterTime(Instant time) {
        return earthquakeRepository.findAllByOccurredAtAfter(time);
    }

    @Override
    public List<Earthquake> getByMagnitudeAndTime(Double minMagnitude, Instant time) {
        return earthquakeRepository.findAllByMagnitudeGreaterThanAndOccurredAtAfter(minMagnitude, time);
    }

    @Override
    public void deleteEarthquake(String id) {
        if (!earthquakeRepository.existsById(id)) {
            throw new EarthquakeNotFoundException("Earthquake with id " + id + " was not found.");
        }
        earthquakeRepository.deleteById(id);
        log.info("Deleted earthquake with id: {}", id);
    }
}