package com.airportmanagement.rest.flight;

import com.airportmanagement.rest.aircraft.AircraftRepository;
import com.airportmanagement.rest.airline.AirlineRepository;
import com.airportmanagement.rest.airport.AirportRepository;
import com.airportmanagement.rest.gate.GateRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.airportmanagement.rest.airline.Airline;
import com.airportmanagement.rest.aircraft.Aircraft;
import com.airportmanagement.rest.airport.Airport;
import com.airportmanagement.rest.gate.Gate;
import java.util.List;

@Service
public class FlightService {

    private final FlightRepository flightRepository;
    private final AirlineRepository airlineRepository;
    private final AircraftRepository aircraftRepository;
    private final AirportRepository airportRepository;
    private final GateRepository gateRepository;

    public FlightService(FlightRepository flightRepository,
                         AirlineRepository airlineRepository,
                         AircraftRepository aircraftRepository,
                         AirportRepository airportRepository,
                         GateRepository gateRepository) {
        this.flightRepository = flightRepository;
        this.airlineRepository = airlineRepository;
        this.aircraftRepository = aircraftRepository;
        this.airportRepository = airportRepository;
        this.gateRepository = gateRepository;
    }

    public List<Flight> getArrivals(Long airportId) {
        return flightRepository.findByDestinationAirportId(airportId);
    }

    public List<Flight> getDepartures(Long airportId) {
        return flightRepository.findByOriginAirportId(airportId);
    }

    public Iterable<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    public Flight getFlightById(Long id) {
        return flightRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Flight not found."));
    }

    public Flight saveFlight(Flight flight) {
        validateFlightDetails(flight);
        validateAndSetAirline(flight);
        validateAndSetAircraft(flight);
        validateAndSetAirports(flight);
        validateAndSetGates(flight);

        return flightRepository.save(flight);
    }

    public Flight updateFlight(Long id, Flight updatedFlight) {
        Flight flight = getFlightById(id);

        flight.setFlightNumber(updatedFlight.getFlightNumber());
        flight.setAirline(updatedFlight.getAirline());
        flight.setAircraft(updatedFlight.getAircraft());
        flight.setOriginAirport(updatedFlight.getOriginAirport());
        flight.setDestinationAirport(updatedFlight.getDestinationAirport());
        flight.setDepartureGate(updatedFlight.getDepartureGate());
        flight.setArrivalGate(updatedFlight.getArrivalGate());
        flight.setDepartureTime(updatedFlight.getDepartureTime());
        flight.setArrivalTime(updatedFlight.getArrivalTime());
        flight.setStatus(updatedFlight.getStatus());

        return saveFlight(flight);
    }

    public void deleteFlightById(Long id) {
        getFlightById(id);
        flightRepository.deleteById(id);
    }

    private void validateAndSetAirline(Flight flight) {
        if (flight.getAirline() == null ||
                flight.getAirline().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Airline is required.");
        }

        Airline airline = airlineRepository
                .findById(flight.getAirline().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Airline not found."));

        flight.setAirline(airline);
    }

    private void validateAndSetAircraft(Flight flight) {
        if (flight.getAircraft() == null ||
                flight.getAircraft().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Aircraft is required.");
        }

        Aircraft aircraft = aircraftRepository
                .findById(flight.getAircraft().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Aircraft not found."));

        if (aircraft.getAirline() == null ||
                !flight.getAirline().getId().equals(
                        aircraft.getAirline().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Aircraft does not belong to the selected airline.");
        }

        flight.setAircraft(aircraft);
    }

    private void validateAndSetAirports(Flight flight) {
        if (flight.getOriginAirport() == null ||
                flight.getOriginAirport().getId() == null ||
                flight.getDestinationAirport() == null ||
                flight.getDestinationAirport().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Origin and destination airports are required.");
        }

        Airport origin = airportRepository
                .findById(flight.getOriginAirport().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Origin airport not found."));

        Airport destination = airportRepository
                .findById(flight.getDestinationAirport().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Destination airport not found."));

        if (origin.getId().equals(destination.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Origin and destination airports must be different.");
        }

        flight.setOriginAirport(origin);
        flight.setDestinationAirport(destination);
    }

    private void validateAndSetGates(Flight flight) {
        if (flight.getDepartureGate() != null) {
            if (flight.getDepartureGate().getId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Departure gate ID is required.");
            }

            Gate departureGate = gateRepository
                    .findById(flight.getDepartureGate().getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Departure gate not found."));

            if (!departureGate.getAirport().getId().equals(
                    flight.getOriginAirport().getId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Departure gate must belong to the origin airport.");
            }

            flight.setDepartureGate(departureGate);
        }

        if (flight.getArrivalGate() != null) {
            if (flight.getArrivalGate().getId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Arrival gate ID is required.");
            }

            Gate arrivalGate = gateRepository
                    .findById(flight.getArrivalGate().getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Arrival gate not found."));

            if (!arrivalGate.getAirport().getId().equals(
                    flight.getDestinationAirport().getId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Arrival gate must belong to the destination airport.");
            }

            flight.setArrivalGate(arrivalGate);
        }
    }

    private void validateFlightDetails(Flight flight) {
        if (flight.getFlightNumber() == null ||
                flight.getFlightNumber().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Flight number is required.");
        }

        if (flight.getDepartureTime() == null ||
                flight.getArrivalTime() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Departure and arrival times are required.");
        }

        if (!flight.getArrivalTime().isAfter(flight.getDepartureTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Arrival time must be after departure time.");
        }

        if (flight.getStatus() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Flight status is required.");
        }
    }
}