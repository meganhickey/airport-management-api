package com.airportmanagement.rest.aircraft;

import com.airportmanagement.rest.airline.Airline;
import com.airportmanagement.rest.airline.AirlineRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class AircraftServiceTest {

    @Mock
    private AircraftRepository aircraftRepository;

    @Mock
    private AirlineRepository airlineRepository;

    @InjectMocks
    private AircraftService aircraftService;

    @Test
    public void testGetAllAircraft() {
        Aircraft aircraft = new Aircraft();
        aircraft.setType("Boeing 737");

        List<Aircraft> aircraftList = List.of(aircraft);

        Mockito.when(aircraftRepository.findAll())
                .thenReturn(aircraftList);

        Iterable<Aircraft> result = aircraftService.getAllAircraft();

        Assertions.assertEquals(aircraftList, result);
    }

    @Test
    public void testGetAircraftById() {
        Aircraft aircraft = new Aircraft();
        aircraft.setType("Boeing 737");

        Mockito.when(aircraftRepository.findById(1L))
                .thenReturn(Optional.of(aircraft));

        Aircraft result = aircraftService.getAircraftById(1L);

        Assertions.assertEquals("Boeing 737", result.getType());
    }

    @Test
    public void testGetAircraftByIdNotFound() {
        Mockito.when(aircraftRepository.findById(99L))
                .thenReturn(Optional.empty());

        Assertions.assertThrows(
                ResponseStatusException.class,
                () -> aircraftService.getAircraftById(99L)
        );
    }

    @Test
    public void testSaveAircraft() {
        // Arrange
        Airline airline = Mockito.mock(Airline.class);
        Mockito.when(airline.getId()).thenReturn(1L);

        Airline existingAirline = new Airline("Air Canada", "AC");

        Aircraft aircraft = new Aircraft();
        aircraft.setType("Boeing 737");
        aircraft.setAirline(airline);

        Mockito.when(airlineRepository.findById(1L))
                .thenReturn(Optional.of(existingAirline));

        Mockito.when(aircraftRepository.save(aircraft))
                .thenReturn(aircraft);

        // Act
        Aircraft result = aircraftService.saveAircraft(aircraft);

        // Assert
        Assertions.assertEquals("Boeing 737", result.getType());
        Assertions.assertSame(existingAirline, result.getAirline());

        Mockito.verify(airlineRepository).findById(1L);
        Mockito.verify(aircraftRepository).save(aircraft);
    }

    @Test
    void testSaveAircraftAirlineNotFound() {
        // Arrange
        Airline airline = Mockito.mock(Airline.class);
        Mockito.when(airline.getId()).thenReturn(99L);

        Aircraft aircraft = new Aircraft();
        aircraft.setType("Boeing 737");
        aircraft.setAirline(airline);

        Mockito.when(airlineRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        ResponseStatusException exception = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> aircraftService.saveAircraft(aircraft)
        );

        Assertions.assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        Mockito.verify(aircraftRepository, Mockito.never())
                .save(Mockito.any(Aircraft.class));
    }

    @Test
    void testSaveAircraftWithoutAirline() {
        // Arrange
        Aircraft aircraft = new Aircraft();
        aircraft.setType("Boeing 737");

        // Act & Assert
        ResponseStatusException exception = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> aircraftService.saveAircraft(aircraft)
        );

        Assertions.assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        Mockito.verifyNoInteractions(airlineRepository);

        Mockito.verify(aircraftRepository, Mockito.never())
                .save(Mockito.any(Aircraft.class));
    }
}