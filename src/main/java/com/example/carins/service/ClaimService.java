package com.example.carins.service;

import com.example.carins.model.Car;
import com.example.carins.model.Claim;
import com.example.carins.repo.ClaimRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClaimService {

    private final ClaimRepository repo;

    public ClaimService(ClaimRepository repo) {
        this.repo = repo;
    }

    public Claim saveClaim(Claim claim) {
        return repo.save(claim);
    }

    public List<Claim> getClaimsForCar(Car car) {
        return repo.findByCarOrderByClaimDateAsc(car);
    }
}
