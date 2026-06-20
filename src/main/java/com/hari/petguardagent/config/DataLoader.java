package com.hari.petguardagent.config;

import com.hari.petguardagent.entity.PetPolicy;
import com.hari.petguardagent.repository.PetPolicyRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final PetPolicyRepository repository;

    public DataLoader(PetPolicyRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        // Only seed if empty
        if (repository.count() > 0) {
            System.out.println(">>> Database already seeded, skipping...");
            return;
        }

        PetPolicy max = new PetPolicy();
        max.setSessionId("hari-pet");
        max.setPetName("Max");
        max.setBreed("Golden Retriever");
        max.setAge(3);
        max.setSpecies("Dog");
        max.setPolicyNumber("ALZ-2024-8821");
        max.setPolicyType("Lifetime");
        max.setExcess(100.0);
        max.setPreExistingConditions("None");
        max.setStatus("Active");
        max.setStartDate("2024-01-15");
        repository.save(max);

        PetPolicy whiskers = new PetPolicy();
        whiskers.setSessionId("jane-pet");
        whiskers.setPetName("Whiskers");
        whiskers.setBreed("British Shorthair");
        whiskers.setAge(5);
        whiskers.setSpecies("Cat");
        whiskers.setPolicyNumber("ALZ-2024-5521");
        whiskers.setPolicyType("Annual");
        whiskers.setExcess(150.0);
        whiskers.setPreExistingConditions("Diabetes");
        whiskers.setStatus("Active");
        whiskers.setStartDate("2024-03-10");
        repository.save(whiskers);

        System.out.println(">>> Seeded 2 pet policies into database");
    }
}