package com.codeitsolution.earthquakeapplication.controller;

import com.codeitsolution.earthquakeapplication.entity.Earthquake;
import com.codeitsolution.earthquakeapplication.service.EarthquakeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/earthquakes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EarthquakeController {

    private final EarthquakeService earthquakeService;

    @PostMapping("/fetch")
    public ResponseEntity<List<Earthquake>> fetchAndSave() {
        log.info("POST /api/earthquakes/fetch called");
        return ResponseEntity.ok(earthquakeService.fetchAndSave());
    }

    @GetMapping
    public ResponseEntity<List<Earthquake>> getAllEarthquakes() {
        log.info("GET /api/earthquakes called");
        return ResponseEntity.ok(earthquakeService.getAllEarthquakes());
    }

    @GetMapping("/filter/magnitude")
    public ResponseEntity<List<Earthquake>> filterByMagnitude(
            @RequestParam(defaultValue = "2.0") Double minMagnitude) {

        log.info("GET /api/earthquakes/filter/magnitude?minMagnitude={}", minMagnitude);
        return ResponseEntity.ok(earthquakeService.getByMagnitude(minMagnitude));
    }

    @GetMapping("/filter/time")
    public ResponseEntity<List<Earthquake>> filterByTime(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant after) {

        log.info("GET /api/earthquakes/filter/time?after={}", after);
        return ResponseEntity.ok(earthquakeService.getAfterTime(after));
    }

    @GetMapping("/filter")
    public ResponseEntity<List<Earthquake>> filterByCriteria(
            @RequestParam(defaultValue = "2.0") Double minMagnitude,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant after) {

        log.info("GET /api/earthquakes/filter?minMagnitude={}&after={}", minMagnitude, after);
        return ResponseEntity.ok(
                earthquakeService.getByMagnitudeAndTime(minMagnitude, after)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEarthquake(@PathVariable String id) {
        log.info("DELETE /api/earthquakes/{}", id);
        earthquakeService.deleteEarthquake(id);
        return ResponseEntity.noContent().build();
    }
}