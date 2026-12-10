package com.airportmanagement.rest.airline;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AirlineServiceTest {

    @Mock
    private AirlineRepository airlineRepository;

    @InjectMocks
    private AirlineService airlineService;

    @Test
    void testGetAllAirlines() {
        // Arrange
        Airline airline = new Airline("Air Canada", "AC");
        List<Airline> airlines = List.of(airline);

        Mockito.when(airlineRepository.findAll())
                .thenReturn(airlines);

        // Act
        Iterable<Airline> result = airlineService.getAllAirlines();

        // Assert
        Assertions.assertEquals(airlines, result);
    }

    @Test
    void testGetAirlineById() {
        // Arrange
        Airline airline = new Airline("Air Canada", "AC");
        Mockito.when(airlineRepository.findById(1L))
                .thenReturn(Optional.of(airline));

        // Act
        Airline result = airlineService.getAirlineById(1L);

        // Assert
        Assertions.assertEquals(airline, result);
    }

    @Test
    void testGetAirlineByIdNotFound() {
        // Arrange
        Mockito.when(airlineRepository.findById(1L))
                .thenReturn(Optional.empty());

        // Act & Assert
        Assertions.assertThrows(ResponseStatusException.class, () -> {
            airlineService.getAirlineById(1L);
        });
    }

    @Test
    void testSaveAirline() {
        // Arrange
        Airline airline = new Airline("Air Canada", "AC");

        Mockito.when(airlineRepository.save(airline))
                .thenReturn(airline);

        // Act
        Airline result = airlineService.saveAirline(airline);

        // Assert
        Assertions.assertEquals("Air Canada", result.getName());
        Assertions.assertEquals("AC", result.getAirlineCode());

        Mockito.verify(airlineRepository, Mockito.times(1))
                .save(airline);
    }

    @Test
    void testUpdateAirline() {
        // Arrange
        Airline existingAirline = new Airline("Air Canada", "AC");
        Airline updatedAirline = new Airline("WestJet", "WS");

        Mockito.when(airlineRepository.findById(1L))
                .thenReturn(Optional.of(existingAirline));

        Mockito.when(airlineRepository.save(existingAirline))
                .thenReturn(existingAirline);

        // Act
        Airline result = airlineService.updateAirline(1L, updatedAirline);

        // Assert
        Assertions.assertEquals("WestJet", result.getName());
        Assertions.assertEquals("WS", result.getAirlineCode());

        Mockito.verify(airlineRepository).save(existingAirline);
    }

    @Test
    void testDeleteAirlineById() {
        // Arrange
        Airline airline = new Airline("Air Canada", "AC");
        Mockito.when(airlineRepository.findById(1L))
                .thenReturn(Optional.of(airline));

        // Act
        airlineService.deleteAirlineById(1L);

        // Assert
        Mockito.verify(airlineRepository, Mockito.times(1))
                .deleteById(1L);
    }
}