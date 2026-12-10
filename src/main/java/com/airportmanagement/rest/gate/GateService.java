package com.airportmanagement.rest.gate;

import com.airportmanagement.rest.airport.Airport;
import com.airportmanagement.rest.airport.AirportRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GateService {

    private final AirportRepository airportRepository;
    private final GateRepository gateRepository;

    public GateService(AirportRepository airportRepository,
                       GateRepository gateRepository) {
        this.airportRepository = airportRepository;
        this.gateRepository = gateRepository;
    }

    public Iterable<Gate> getAllGates() {
        return gateRepository.findAll();
    }

    public Gate getGateById(Long id) {
        return gateRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Gate not found."));
    }

    public Gate saveGate(Gate gate) {
        validateAndSetAirport(gate);
        return gateRepository.save(gate);
    }

    public Gate updateGate(Long id, Gate updatedGate) {
        Gate gate = getGateById(id);

        gate.setGateNumber(updatedGate.getGateNumber());
        gate.setAirport(updatedGate.getAirport());

        return saveGate(gate);
    }

    public void deleteGateById(Long id) {
        getGateById(id);
        gateRepository.deleteById(id);
    }

    private void validateAndSetAirport(Gate gate) {
        if (gate.getAirport() == null ||
                gate.getAirport().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Airport is required.");
        }

        Airport airport = airportRepository
                .findById(gate.getAirport().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Airport not found."));

        gate.setAirport(airport);
    }
}