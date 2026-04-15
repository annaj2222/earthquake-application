package com.codeitsolution.earthquakeapplication.service;
import java.util.List;
import com.codeitsolution.earthquakeapplication.entity.Earthquake;
import java.time.Instant;

public interface EarthquakeService
{
    List<Earthquake> fetchAndSave();
    List<Earthquake> getAllEarthquakes();
    List<Earthquake> getAfterTime(Instant time);
    List<Earthquake> getByMagnitudeAndTime(Double minMagnitude, Instant time);
    List<Earthquake> getByMagnitude(Double minMagnitude);
    void deleteEarthquake(String id);
}