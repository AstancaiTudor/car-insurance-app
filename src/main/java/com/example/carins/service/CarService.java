package com.example.carins.service;

import com.example.carins.model.Car;
import com.example.carins.model.InsurancePolicy;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.InsurancePolicyRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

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

    public boolean existsById(Long carId) {
        return carRepository.existsById(carId);
    }

    public Optional<Car> findById(Long carId) {
        return carRepository.findById(carId);
    }

    public boolean isInsuranceValid(Long carId, LocalDate date) {
        return policyRepository.existsActiveOnDate(carId, date);
    }

    public Car saveCar(Car car) {
        carRepository.findByVin(car.getVin()).ifPresent(existing -> {
            throw new IllegalArgumentException("A car with VIN " + car.getVin() + " already exists.");
        });
        return carRepository.save(car);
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
