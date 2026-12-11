package com.airportmanagement.rest.flight;

import com.airportmanagement.rest.airline.Airline;
import com.airportmanagement.rest.airline.AirlineRepository;
import com.airportmanagement.rest.aircraft.Aircraft;
import com.airportmanagement.rest.aircraft.AircraftRepository;
import com.airportmanagement.rest.airport.Airport;
import com.airportmanagement.rest.airport.AirportRepository;
import com.airportmanagement.rest.gate.Gate;
import com.airportmanagement.rest.gate.GateRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class FlightServiceTest {

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private AirlineRepository airlineRepository;

    @Mock
    private AircraftRepository aircraftRepository;

    @Mock
    private AirportRepository airportRepository;

    @Mock
    private GateRepository gateRepository;

    @InjectMocks
    private FlightService flightService;

    @Test
    public void testGetAllFlights() {
        Flight flight = new Flight();

        Mockito.when(flightRepository.findAll())
                .thenReturn(List.of(flight));

        Assertions.assertEquals(List.of(flight),
                flightService.getAllFlights());
    }

    @Test
    public void testGetFlightById() {
        Flight flight = new Flight();
        flight.setFlightNumber("WS345");

        Mockito.when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        Assertions.assertEquals("WS345",
                flightService.getFlightById(1L).getFlightNumber());
    }

    @Test
    public void testGetFlightByInvalidId() {
        Mockito.when(flightRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> flightService.getFlightById(999L));

        Assertions.assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    public void testSaveFlight() {
        Flight flight = createValidFlight();

        mockValidRelationships(flight);

        Mockito.when(flightRepository.save(flight))
                .thenReturn(flight);

        Flight result = flightService.saveFlight(flight);

        Assertions.assertEquals("WS345", result.getFlightNumber());
        Mockito.verify(flightRepository).save(flight);
    }

    @Test
    public void testUpdateFlight() {
        Flight existing = createValidFlight();
        Flight updated = createValidFlight();

        updated.setStatus(FlightStatus.DELAYED);

        Mockito.when(flightRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        mockValidRelationships(updated);

        Mockito.when(flightRepository.save(existing))
                .thenReturn(existing);

        Flight result = flightService.updateFlight(1L, updated);

        Assertions.assertEquals(FlightStatus.DELAYED, result.getStatus());
        Mockito.verify(flightRepository).save(existing);
    }

    @Test
    public void testDeleteFlight() {
        Mockito.when(flightRepository.findById(1L))
                .thenReturn(Optional.of(new Flight()));

        flightService.deleteFlightById(1L);

        Mockito.verify(flightRepository).deleteById(1L);
    }

    @Test
    public void testGetArrivals() {
        Flight flight = new Flight();

        Mockito.when(flightRepository.findByDestinationAirportId(2L))
                .thenReturn(List.of(flight));

        Assertions.assertEquals(List.of(flight),
                flightService.getArrivals(2L));
    }

    @Test
    public void testGetDepartures() {
        Flight flight = new Flight();

        Mockito.when(flightRepository.findByOriginAirportId(1L))
                .thenReturn(List.of(flight));

        Assertions.assertEquals(List.of(flight),
                flightService.getDepartures(1L));
    }

    @Test
    public void testInvalidFlightTimes() {
        Flight flight = createValidFlight();

        flight.setArrivalTime(
                flight.getDepartureTime().minusHours(1));

        assertFlightRejected(flight, 400);
    }

    @Test
    public void testIncorrectAircraftAirline() {
        Flight flight = createValidFlight();

        Airline differentAirline = new Airline("Air Canada", "AC");
        ReflectionTestUtils.setField(differentAirline, "id", 2L);

        flight.getAircraft().setAirline(differentAirline);

        mockAirlineAndAircraft(flight);

        assertFlightRejected(flight, 400);
    }

    @Test
    public void testSameOriginAndDestination() {
        Flight flight = createValidFlight();

        flight.setDestinationAirport(flight.getOriginAirport());

        mockAirlineAndAircraft(flight);

        Mockito.when(airportRepository.findById(1L))
                .thenReturn(Optional.of(flight.getOriginAirport()));

        assertFlightRejected(flight, 400);
    }

    @Test
    public void testIncorrectDepartureGate() {
        Flight flight = createValidFlight();

        Gate gate = new Gate("B2", flight.getDestinationAirport());
        ReflectionTestUtils.setField(gate, "id", 1L);

        flight.setDepartureGate(gate);

        mockValidRelationships(flight);

        Mockito.when(gateRepository.findById(1L))
                .thenReturn(Optional.of(gate));

        assertFlightRejected(flight, 400);
    }

    // Helper methods

    private Flight createValidFlight() {
        Airline airline = new Airline("WestJet", "WS");
        ReflectionTestUtils.setField(airline, "id", 1L);

        Aircraft aircraft = new Aircraft();
        aircraft.setType("Boeing 737");
        aircraft.setAirline(airline);
        ReflectionTestUtils.setField(aircraft, "id", 1L);

        Airport origin = new Airport();
        origin.setName("St. John's International Airport");
        origin.setCode("YYT");
        ReflectionTestUtils.setField(origin, "id", 1L);

        Airport destination = new Airport();
        destination.setName("Toronto Pearson Airport");
        destination.setCode("YYZ");
        ReflectionTestUtils.setField(destination, "id", 2L);

        Flight flight = new Flight();

        flight.setFlightNumber("WS345");
        flight.setAirline(airline);
        flight.setAircraft(aircraft);
        flight.setOriginAirport(origin);
        flight.setDestinationAirport(destination);
        flight.setDepartureTime(LocalDateTime.of(2026, 12, 15, 14, 0));
        flight.setArrivalTime(LocalDateTime.of(2026, 12, 15, 17, 30));
        flight.setStatus(FlightStatus.ON_TIME);

        return flight;
    }

    private void mockAirlineAndAircraft(Flight flight) {
        Mockito.when(airlineRepository.findById(
                        flight.getAirline().getId()))
                .thenReturn(Optional.of(flight.getAirline()));

        Mockito.when(aircraftRepository.findById(
                        flight.getAircraft().getId()))
                .thenReturn(Optional.of(flight.getAircraft()));
    }

    private void mockValidRelationships(Flight flight) {
        mockAirlineAndAircraft(flight);

        Mockito.when(airportRepository.findById(
                        flight.getOriginAirport().getId()))
                .thenReturn(Optional.of(flight.getOriginAirport()));

        Mockito.when(airportRepository.findById(
                        flight.getDestinationAirport().getId()))
                .thenReturn(Optional.of(flight.getDestinationAirport()));
    }

    private void assertFlightRejected(Flight flight, int status) {
        ResponseStatusException exception = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> flightService.saveFlight(flight));

        Assertions.assertEquals(status,
                exception.getStatusCode().value());

        Mockito.verify(flightRepository, Mockito.never())
                .save(Mockito.any(Flight.class));
    }
}