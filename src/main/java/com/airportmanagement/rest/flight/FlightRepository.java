package com.airportmanagement.rest.flight;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    List<Flight> findByDestinationAirportId(Long airportId);

    List<Flight> findByOriginAirportId(Long airportId);
}