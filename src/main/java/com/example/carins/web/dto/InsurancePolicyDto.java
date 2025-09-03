package com.example.carins.web.dto;

import com.example.carins.model.Car;
import com.example.carins.model.InsurancePolicy;

import java.time.LocalDate;

public record InsurancePolicyDto(
        Long id,
        Long carId,
        String carVin,
        String carMake,
        String carModel,
        int carYear,
        Long ownerId,
        String ownerName,
        String ownerEmail,
        String provider,
        LocalDate startDate,
        LocalDate endDate
) {
    public InsurancePolicy toEntity(Car car) {
        return new InsurancePolicy(car, provider, startDate, endDate);
    }
}
