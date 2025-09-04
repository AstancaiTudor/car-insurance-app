package com.example.carins;

import com.example.carins.repo.InsurancePolicyRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CarInsuranceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CarInsuranceApplication.class, args);
    }

    @Bean
    CommandLineRunner fixEndDateColumn(InsurancePolicyRepository repo) {
        return args -> {
            repo.findAll().forEach(policy -> {
                if (policy.getEndDate() == null) {
                    policy.setEndDate(policy.getStartDate().plusYears(1));
                    repo.save(policy);
                }

                var carPolicies = repo.findByCarId(policy.getCar().getId());
                for (var other : carPolicies) {
                    if (!other.getId().equals(policy.getId())) {
                        boolean overlap = !(
                                policy.getEndDate().isBefore(other.getStartDate()) ||
                                        policy.getStartDate().isAfter(other.getEndDate())
                        );
                        if (overlap) {
                            other.setEndDate(policy.getStartDate().minusDays(1));
                            repo.save(other);
                        }
                    }
                }
            });
        };
    }
}