package com.hari.petguardagent.service;

import com.hari.petguardagent.entity.PetPolicy;
import com.hari.petguardagent.repository.PetPolicyRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PetProfileService {

    private final PetPolicyRepository repository;

    public PetProfileService(PetPolicyRepository repository) {
        this.repository = repository;
    }

    @Tool(description = "Get the pet profile for a customer including pet name, breed, age, species, and policy number")
    public String getPetProfile(String sessionId) {
        System.out.println(">>> getPetProfile called for: " + sessionId);
        Optional<PetPolicy> policy = repository.findBySessionId(sessionId);
        if (policy.isEmpty()) return "No pet profile found for session: " + sessionId;
        PetPolicy p = policy.get();
        return String.format(
                "Pet Name: %s | Species: %s | Breed: %s | Age: %d years | " +
                        "Policy Number: %s | Pre-existing Conditions: %s",
                p.getPetName(), p.getSpecies(), p.getBreed(), p.getAge(),
                p.getPolicyNumber(), p.getPreExistingConditions()
        );
    }

    @Tool(description = "Get the insurance policy details for a customer including policy type, excess amount, coverage status, and start date")
    public String getPolicyDetails(String sessionId) {
        System.out.println(">>> getPolicyDetails called for: " + sessionId);
        Optional<PetPolicy> policy = repository.findBySessionId(sessionId);
        if (policy.isEmpty()) return "No policy found for session: " + sessionId;
        PetPolicy p = policy.get();
        return String.format(
                "Policy Number: %s | Policy Type: %s | Excess: £%.0f | " +
                        "Status: %s | Start Date: %s | " +
                        "Waiting Period: 14 days for illness, 0 days for accidents",
                p.getPolicyNumber(), p.getPolicyType(), p.getExcess(),
                p.getStatus(), p.getStartDate()
        );
    }

    @Tool(description = "ALWAYS call this tool to check if a specific condition, illness, or treatment is covered. This is the authoritative source — never guess coverage.")
    public String checkCoverage(String sessionId, String conditionOrTreatment) {
        System.out.println(">>> checkCoverage called for: " + sessionId + " - " + conditionOrTreatment);
        Optional<PetPolicy> policy = repository.findBySessionId(sessionId);
        if (policy.isEmpty()) return "No policy found for session: " + sessionId;
        PetPolicy p = policy.get();

        String condition = conditionOrTreatment.toLowerCase();
        boolean isPreExisting = p.getPreExistingConditions().toLowerCase()
                .contains(condition);

        System.out.println(">>> Pre-existing: " + p.getPreExistingConditions());
        System.out.println(">>> Is pre-existing match: " + isPreExisting);

        if (isPreExisting) {
            return String.format(
                    "NOT COVERED — %s is a pre-existing condition for %s. " +
                            "Pre-existing conditions are excluded from all Allianz UK policies.",
                    conditionOrTreatment, p.getPetName()
            );
        }

        return String.format(
                "%s is COVERED under %s's %s policy (Policy: %s). " +
                        "Subject to £%.0f excess.",
                conditionOrTreatment, p.getPetName(), p.getPolicyType(),
                p.getPolicyNumber(), p.getExcess()
        );
    }

    @Tool(description = "Calculate the estimated claim payout for a given vet bill amount after applying excess")
    public String calculateClaimPayout(String sessionId, double vetBillAmount) {
        System.out.println(">>> calculateClaimPayout called: £" + vetBillAmount);
        Optional<PetPolicy> policy = repository.findBySessionId(sessionId);
        if (policy.isEmpty()) return "No policy found for session: " + sessionId;
        PetPolicy p = policy.get();

        double payout = Math.max(0, vetBillAmount - p.getExcess());
        double customerPays = Math.min(vetBillAmount, p.getExcess());

        return String.format(
                "Vet Bill: £%.2f | Excess: £%.2f | " +
                        "Estimated Payout: £%.2f | Customer Pays: £%.2f | " +
                        "Policy: %s (%s)",
                vetBillAmount, p.getExcess(), payout, customerPays,
                p.getPolicyNumber(), p.getPolicyType()
        );
    }
}