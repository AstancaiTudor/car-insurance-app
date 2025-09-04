package com.example.carins.web.dto;

import com.example.carins.model.Car;
import com.example.carins.model.Claim;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record ClaimDto(
        Long id,

        @NotNull(message = "claimDate is required")
        LocalDate claimDate,

        @NotNull(message = "description is required")
        String description,

        @NotNull(message = "amount is required")
        @Positive(message = "amount must be positive")
        Double amount
) {
    public Claim toEntity(Car car) {
        return new Claim(car, claimDate, description, amount);
    }
}
