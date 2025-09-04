package com.example.carins.web;

import com.example.carins.model.Car;
import com.example.carins.model.InsurancePolicy;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.InsurancePolicyRepository;
import com.example.carins.web.dto.InsurancePolicyDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class InsurancePolicyController {

    private final CarRepository carRepository;
    private final InsurancePolicyRepository repo;

    public InsurancePolicyController(CarRepository carRepository, InsurancePolicyRepository repo) {
        this.carRepository = carRepository;
        this.repo = repo;
    }

    @GetMapping("/policies")
    public List<InsurancePolicyDto> getPolicies() {
        return repo.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @PostMapping("/create-policy")
    public ResponseEntity<?> createPolicy(@Valid @RequestBody InsurancePolicyDto dto) {
        var carOpt = carRepository.findById(dto.carId());
        if (carOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Car not found");
        }

        Car car = carOpt.get();

        var existingPolicies = repo.findByCarId(car.getId());
        for (InsurancePolicy existing : existingPolicies) {
            boolean overlap = !(
                    dto.endDate().isBefore(existing.getStartDate()) ||
                            dto.startDate().isAfter(existing.getEndDate())
            );
            if (overlap) {
                return ResponseEntity.badRequest()
                        .body("Cannot create overlapping policy for the same car");
            }
        }

        InsurancePolicy policy = new InsurancePolicy();
        policy.setCar(car);
        policy.setProvider(dto.provider());
        policy.setStartDate(dto.startDate());
        policy.setEndDate(dto.endDate());

        InsurancePolicy saved = repo.save(policy);
        return ResponseEntity.ok(toDto(saved));
    }

    private InsurancePolicyDto toDto(InsurancePolicy p) {
        var car = p.getCar();
        var owner = car.getOwner();
        return new InsurancePolicyDto(
                p.getId(),
                car.getId(),
                car.getVin(),
                car.getMake(),
                car.getModel(),
                car.getYearOfManufacture(),
                owner != null ? owner.getId() : null,
                owner != null ? owner.getName() : null,
                owner != null ? owner.getEmail() : null,
                p.getProvider(),
                p.getStartDate(),
                p.getEndDate()
        );
    }
}
