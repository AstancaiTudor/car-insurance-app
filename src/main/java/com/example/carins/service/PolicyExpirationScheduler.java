package com.example.carins.service;

import com.example.carins.model.InsurancePolicy;
import com.example.carins.repo.InsurancePolicyRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class PolicyExpirationScheduler {

    private static final Logger log = LoggerFactory.getLogger(PolicyExpirationScheduler.class);

    private final InsurancePolicyRepository repo;

    private final Set<Long> loggedPolicies = new HashSet<>();

    public PolicyExpirationScheduler(InsurancePolicyRepository repo) {
        this.repo = repo;
    }

    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void checkExpiredPolicies() {
        LocalDate now = LocalDate.now();

        List<InsurancePolicy> expired = repo.findAll().stream()
                .filter(p -> p.getEndDate() != null
                        && !p.getEndDate().isAfter(now)
                        && !loggedPolicies.contains(p.getId()))
                .toList();

        for (InsurancePolicy p : expired) {
            log.info("Policy {} for car {} expired on {}",
                    p.getId(), p.getCar().getId(), p.getEndDate());

            loggedPolicies.add(p.getId());
        }
    }
}
