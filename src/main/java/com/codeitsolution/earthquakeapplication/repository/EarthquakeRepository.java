package com.codeitsolution.earthquakeapplication.repository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.time.Instant;
import com.codeitsolution.earthquakeapplication.entity.Earthquake;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface EarthquakeRepository extends JpaRepository<Earthquake,String>
{
    List<Earthquake> findAllByMagnitudeGreaterThan(Double magnitude);
    List<Earthquake> findAllByOccurredAtAfter(Instant time);
    List<Earthquake> findAllByMagnitudeGreaterThanAndOccurredAtAfter(Double magnitude, Instant time);
}