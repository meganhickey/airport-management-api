package com.airportmanagement.rest.gate;

import com.airportmanagement.rest.airport.Airport;
import com.airportmanagement.rest.airport.AirportRepository;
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
class GateServiceTest {

    @Mock
    private GateRepository gateRepository;

    @Mock
    private AirportRepository airportRepository;

    @InjectMocks
    private GateService gateService;

    @Test
    void testGetAllGates() {
        // Arrange
        Gate gate = new Gate("A1", new Airport());
        List<Gate> gates = List.of(gate);

        Mockito.when(gateRepository.findAll())
                .thenReturn(gates);

        // Act
        Iterable<Gate> result = gateService.getAllGates();

        // Assert
        Assertions.assertEquals(gates, result);
    }

    @Test
    void testGetGateById() {
        // Arrange
        Gate gate = new Gate("A1", new Airport());

        Mockito.when(gateRepository.findById(1L))
                .thenReturn(Optional.of(gate));

        // Act
        Gate result = gateService.getGateById(1L);

        // Assert
        Assertions.assertEquals("A1", result.getGateNumber());

        Mockito.verify(gateRepository).findById(1L);
    }

    @Test
    void testGetGateByIdNotFound() {
        // Arrange
        Mockito.when(gateRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        ResponseStatusException exception = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> gateService.getGateById(99L)
        );

        Assertions.assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());
    }

    @Test
    void testSaveGate() {
        // Arrange
        Airport airport = Mockito.mock(Airport.class);
        Mockito.when(airport.getId()).thenReturn(1L);

        Airport existingAirport = new Airport();
        existingAirport.setName("St. John's International Airport");

        Gate gate = new Gate("A1", airport);

        Mockito.when(airportRepository.findById(1L))
                .thenReturn(Optional.of(existingAirport));

        Mockito.when(gateRepository.save(gate))
                .thenReturn(gate);

        // Act
        Gate result = gateService.saveGate(gate);

        // Assert
        Assertions.assertEquals("A1", result.getGateNumber());
        Assertions.assertSame(existingAirport, result.getAirport());

        Mockito.verify(airportRepository).findById(1L);
        Mockito.verify(gateRepository).save(gate);
    }

    @Test
    void testSaveGateAirportNotFound() {
        // Arrange
        Airport airport = Mockito.mock(Airport.class);
        Mockito.when(airport.getId()).thenReturn(99L);

        Gate gate = new Gate("A1", airport);

        Mockito.when(airportRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        ResponseStatusException exception = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> gateService.saveGate(gate)
        );

        Assertions.assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        Mockito.verify(gateRepository, Mockito.never())
                .save(Mockito.any(Gate.class));
    }

    @Test
    void testSaveGateWithoutAirport() {
        // Arrange
        Gate gate = new Gate("A1", null);

        // Act & Assert
        ResponseStatusException exception = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> gateService.saveGate(gate)
        );

        Assertions.assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        Mockito.verifyNoInteractions(airportRepository);

        Mockito.verify(gateRepository, Mockito.never())
                .save(Mockito.any(Gate.class));
    }

    @Test
    void testUpdateGate() {
        // Arrange
        Airport airport = Mockito.mock(Airport.class);
        Mockito.when(airport.getId()).thenReturn(1L);

        Airport existingAirport = new Airport();

        Gate existingGate = new Gate("A1", existingAirport);
        Gate updatedGate = new Gate("A2", airport);

        Mockito.when(gateRepository.findById(1L))
                .thenReturn(Optional.of(existingGate));

        Mockito.when(airportRepository.findById(1L))
                .thenReturn(Optional.of(existingAirport));

        Mockito.when(gateRepository.save(existingGate))
                .thenReturn(existingGate);

        // Act
        Gate result = gateService.updateGate(1L, updatedGate);

        // Assert
        Assertions.assertEquals("A2", result.getGateNumber());
        Assertions.assertSame(existingAirport, result.getAirport());

        Mockito.verify(gateRepository).save(existingGate);
    }

    @Test
    void testDeleteGateById() {
        // Arrange
        Gate gate = new Gate("A1", new Airport());

        Mockito.when(gateRepository.findById(1L))
                .thenReturn(Optional.of(gate));

        // Act
        gateService.deleteGateById(1L);

        // Assert
        Mockito.verify(gateRepository).findById(1L);
        Mockito.verify(gateRepository).deleteById(1L);
    }
}