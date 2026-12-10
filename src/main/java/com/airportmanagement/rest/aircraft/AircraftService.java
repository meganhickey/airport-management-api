package com.airportmanagement.rest.aircraft;

import com.airportmanagement.rest.airline.Airline;
import com.airportmanagement.rest.airline.AirlineRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AircraftService {

    private final AircraftRepository aircraftRepository;

    private final AirlineRepository airlineRepository;

    public AircraftService(AircraftRepository aircraftRepository, AirlineRepository airlineRepository) {
        this.aircraftRepository = aircraftRepository;
        this.airlineRepository = airlineRepository;
    }

    public Page<Aircraft> getAircraftPaged(Pageable pageable) {
        return aircraftRepository.findAll(pageable);
    }

    public Iterable<Aircraft> getAllAircraft() {
        return aircraftRepository.findAll();
    }

    public Aircraft getAircraftById(Long id) {
        return aircraftRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Aircraft not found."));
    }

    public Aircraft saveAircraft(Aircraft aircraft) {
        validateAndSetAirline(aircraft);
        return aircraftRepository.save(aircraft);
    }

    public Aircraft updateAircraft(Long id, Aircraft updatedAircraft) {
        Aircraft aircraft = getAircraftById(id);

        aircraft.setType(updatedAircraft.getType());
        aircraft.setAirline(updatedAircraft.getAirline());
        aircraft.setNumberOfPassengers(updatedAircraft.getNumberOfPassengers());

        return saveAircraft(aircraft);
    }

    public void deleteAircraft(Long id) {
        Aircraft aircraft = getAircraftById(id);
        aircraftRepository.delete(aircraft);
    }

    private void validateAndSetAirline(Aircraft aircraft) {
        if (aircraft.getAirline() == null ||
                aircraft.getAirline().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Airline is required.");
        }

        Airline airline = airlineRepository
                .findById(aircraft.getAirline().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Airline not found."));

        aircraft.setAirline(airline);
    }
}