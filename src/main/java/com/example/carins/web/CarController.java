package com.example.carins.web;

import com.example.carins.model.Car;
import com.example.carins.service.CarService;
import com.example.carins.web.dto.CarDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CarController {

    private final CarService service;

    public CarController(CarService service) {
        this.service = service;
    }

    @GetMapping("/cars")
    public List<CarDto> getCars() {
        return service.listCars().stream().map(this::toDto).toList();
    }

    @GetMapping("/cars/{carId}/insurance-valid")
    public ResponseEntity<?> isInsuranceValid(@PathVariable Long carId, @RequestParam String date) {
        var carOpt = service.findById(carId);
        if (carOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Car with ID " + carId + " not found.");
        }

        String[] parts = date.split("-");
        if (parts.length != 3) {
            return ResponseEntity.badRequest().body("Invalid date format, expected YYYY-MM-DD");
        }

        int year, month, day;
        try {
            year = Integer.parseInt(parts[0]);
            month = Integer.parseInt(parts[1]);
            day = Integer.parseInt(parts[2]);
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body("Date components must be numeric (YYYY-MM-DD)");
        }

        if (year < 1950 || year > LocalDate.now().plusYears(10).getYear()) {
            return ResponseEntity.badRequest().body("Year out of supported range (1950–"
                    + LocalDate.now().plusYears(10).getYear() + ")");
        }

        if (month < 1 || month > 12) {
            return ResponseEntity.badRequest().body("Month must be between 1 and 12");
        }

        int maxDay = java.time.YearMonth.of(year, month).lengthOfMonth();
        if (day < 1 || day > maxDay) {
            return ResponseEntity.badRequest().body("Day out of range for month " + month);
        }

        LocalDate parsedDate = LocalDate.of(year, month, day);

        boolean valid = service.isInsuranceValid(carId, parsedDate);
        return ResponseEntity.ok(new InsuranceValidityResponse(carId, parsedDate.toString(), valid));
    }


    private CarDto toDto(Car c) {
        var o = c.getOwner();
        return new CarDto(c.getId(), c.getVin(), c.getMake(), c.getModel(), c.getYearOfManufacture(),
                o != null ? o.getId() : null,
                o != null ? o.getName() : null,
                o != null ? o.getEmail() : null);
    }

    public record InsuranceValidityResponse(Long carId, String date, boolean valid) {}
}
