package com.airportmanagement.rest.airline;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AirlineService {
    private final AirlineRepository airlineRepository;

    public AirlineService(AirlineRepository airlineRepository) {
        this.airlineRepository = airlineRepository;
    }

    public Iterable<Airline> getAllAirlines() {
        return airlineRepository.findAll();
    }

    public Airline getAirlineById(Long id) {
        return airlineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Airline not found."));
    }

    public Airline saveAirline(Airline airline) {
        return airlineRepository.save(airline);
    }

    public Airline updateAirline(Long id, Airline updatedAirline) {
        Airline airline = getAirlineById(id);

        airline.setName(updatedAirline.getName());
        airline.setAirlineCode(updatedAirline.getAirlineCode());

        return saveAirline(airline);
    }

    public void deleteAirlineById(Long id) {
        getAirlineById(id);
        airlineRepository.deleteById(id);
    }
}
