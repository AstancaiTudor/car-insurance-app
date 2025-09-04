package com.example.carins.web;

import com.example.carins.model.Car;
import com.example.carins.model.Claim;
import com.example.carins.service.CarService;
import com.example.carins.service.ClaimService;
import com.example.carins.web.dto.ClaimDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ClaimController {

    private final ClaimService claimService;
    private final CarService carService;

    public ClaimController(ClaimService claimService, CarService carService) {
        this.claimService = claimService;
        this.carService = carService;
    }

    @PostMapping("/cars/{carId}/claims")
    public ResponseEntity<?> registerClaim(
            @PathVariable Long carId,
            @Valid @RequestBody ClaimDto dto
    ) {
        var carOpt = carService.findById(carId);
        if (carOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Car with ID " + carId + " not found.");
        }
        Car car = carOpt.get();

        Claim claim = dto.toEntity(car);
        Claim saved = claimService.saveClaim(claim);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId())
                .toUri();

        ClaimDto responseDto = new ClaimDto(
                saved.getId(),
                saved.getClaimDate(),
                saved.getDescription(),
                saved.getAmount()
        );

        return ResponseEntity.created(location).body(responseDto);
    }

    @GetMapping("/cars/{carId}/history")
    public ResponseEntity<?> getCarHistory(@PathVariable Long carId) {
        var carOpt = carService.findById(carId);
        if (carOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Car with ID " + carId + " not found.");
        }
        Car car = carOpt.get();

        List<ClaimDto> claims = claimService.getClaimsForCar(car).stream()
                .sorted(Comparator.comparing(Claim::getClaimDate))
                .map(c -> new ClaimDto(
                        c.getId(),
                        c.getClaimDate(),
                        c.getDescription(),
                        c.getAmount()
                ))
                .toList();

        return ResponseEntity.ok(claims);
    }
}
