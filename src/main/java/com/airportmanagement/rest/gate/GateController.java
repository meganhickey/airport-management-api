package com.airportmanagement.rest.gate;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gates")
public class GateController {

    private final GateService gateService;

    public GateController(GateService gateService) {
        this.gateService = gateService;
    }

    @GetMapping
    public Iterable<Gate> getAllGates() {
        return gateService.getAllGates();
    }

    @PostMapping
    public Gate createGate(@RequestBody Gate gate) {
        return gateService.saveGate(gate);
    }

    @GetMapping("/{id}")
    public Gate getGateById(@PathVariable Long id) {
        return gateService.getGateById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteGate(@PathVariable Long id) {
        gateService.deleteGateById(id);
    }

    @PutMapping("/{id}")
    public Gate updateGate(@PathVariable Long id, @RequestBody Gate updatedGate) {
        return gateService.updateGate(id, updatedGate);
    }
}
