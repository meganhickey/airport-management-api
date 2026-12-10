package com.airportmanagement.rest.aircraft;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class AircraftServiceTest {

    @Mock
    private AircraftRepository aircraftRepository;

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
        Aircraft aircraft = new Aircraft();
        aircraft.setType("Boeing 737");
        aircraft.setAirlineName("Air Canada");

        Mockito.when(aircraftRepository.save(aircraft))
                .thenReturn(aircraft);

        Aircraft result = aircraftService.saveAircraft(aircraft);

        Assertions.assertEquals("Boeing 737", result.getType());

        Mockito.verify(aircraftRepository, Mockito.times(1))
                .save(aircraft);
    }
}