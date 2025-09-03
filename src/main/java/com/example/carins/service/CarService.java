package com.example.carins.service;

import com.example.carins.model.Car;
import com.example.carins.model.InsurancePolicy;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.InsurancePolicyRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class CarService {

    private final CarRepository carRepository;
    private final InsurancePolicyRepository policyRepository;

    public CarService(CarRepository carRepository, InsurancePolicyRepository policyRepository) {
        this.carRepository = carRepository;
        this.policyRepository = policyRepository;
    }

    public List<Car> listCars() {
        return carRepository.findAll();
    }

    public boolean isInsuranceValid(Long carId, LocalDate date) {
        Car car = carRepository.findById(carId).orElseThrow( () -> new IllegalArgumentException("Car not found with id " + carId));

        return policyRepository.existsActiveOnDate(carId, date);
    }

    public boolean existsById(Long carId) {
        return carRepository.existsById(carId);
    }

    public InsurancePolicy savePolicy(InsurancePolicy policy) {
        List<InsurancePolicy> existing = policyRepository.findByCarId(policy.getCar().getId());

        for (InsurancePolicy p : existing) {
            if (!(policy.getEndDate().isBefore(p.getStartDate()) || policy.getStartDate().isAfter(p.getEndDate()))) {
                throw new IllegalArgumentException("Policy overlaps with existing policy for this car");
            }
        }

        return policyRepository.save(policy);
    }

}
