package com.hari.petguardagent.service;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class RiskAssessmentService {

    // Breed risk profiles — in production this would be actuarial data
    private static final Map<String, BreedRisk> BREED_RISKS = Map.ofEntries(
            Map.entry("golden retriever", new BreedRisk("MODERATE", 45.0,
                    "Hip dysplasia, cancer risk. Regular check-ups recommended.")),
            Map.entry("labrador", new BreedRisk("MODERATE", 43.0,
                    "Obesity tendency, hip dysplasia. Active breed.")),
            Map.entry("french bulldog", new BreedRisk("HIGH", 75.0,
                    "Brachycephalic syndrome, breathing issues, spine problems.")),
            Map.entry("bulldog", new BreedRisk("HIGH", 80.0,
                    "Breathing difficulties, skin fold infections, joint problems.")),
            Map.entry("pug", new BreedRisk("HIGH", 72.0,
                    "Breathing issues, eye problems, obesity tendency.")),
            Map.entry("german shepherd", new BreedRisk("MODERATE", 50.0,
                    "Hip dysplasia, degenerative myelopathy risk.")),
            Map.entry("british shorthair", new BreedRisk("LOW", 25.0,
                    "Generally healthy breed. Obesity tendency in older cats.")),
            Map.entry("persian", new BreedRisk("MODERATE", 40.0,
                    "Breathing issues, kidney disease, dental problems.")),
            Map.entry("siamese", new BreedRisk("LOW", 28.0,
                    "Generally healthy. Dental issues in later life.")),
            Map.entry("mixed breed", new BreedRisk("LOW", 30.0,
                    "Generally healthier due to genetic diversity."))
    );

    @Tool(description = "Assess the insurance risk for a new pet based on species, breed, and age. Returns risk level, recommended policy, and estimated monthly premium.")
    public String assessRisk(String species, String breed, int ageInYears) {
        System.out.println(">>> assessRisk called: " + species + " " + breed + " age=" + ageInYears);

        BreedRisk risk = BREED_RISKS.getOrDefault(
                breed.toLowerCase(),
                new BreedRisk("MODERATE", 40.0, "Standard risk profile for this breed.")
        );

        // Age adjustment
        double ageFactor = 1.0;
        String ageNote = "";
        if (ageInYears <= 1) {
            ageFactor = 0.9; // puppies/kittens slightly cheaper
            ageNote = "Young pet discount applied.";
        } else if (ageInYears >= 8) {
            ageFactor = 1.5; // senior pets more expensive
            ageNote = "Senior pet loading applied (20% co-insurance for claims).";
        } else if (ageInYears >= 5) {
            ageFactor = 1.2;
            ageNote = "Mature pet loading applied.";
        }

        double monthlyPremium = risk.basePremium() * ageFactor;

        // Recommend policy based on risk
        String recommendedPolicy;
        String policyReason;
        if (risk.riskLevel().equals("HIGH")) {
            recommendedPolicy = "Lifetime";
            policyReason = "High-risk breed needs ongoing condition cover year after year.";
        } else if (ageInYears >= 7) {
            recommendedPolicy = "Lifetime";
            policyReason = "Senior pets benefit from Lifetime cover for ongoing conditions.";
        } else {
            recommendedPolicy = "Annual";
            policyReason = "Good balance of cover and cost for this breed and age.";
        }

        return String.format(
                "Risk Assessment Complete | " +
                        "Species: %s | Breed: %s | Age: %d years | " +
                        "Risk Level: %s | " +
                        "Breed Notes: %s | " +
                        "%s | " +
                        "Recommended Policy: %s | Reason: %s | " +
                        "Estimated Monthly Premium: £%.2f | " +
                        "Excess: £%s",
                species, breed, ageInYears,
                risk.riskLevel(),
                risk.notes(),
                ageNote.isEmpty() ? "Standard age profile." : ageNote,
                recommendedPolicy, policyReason,
                monthlyPremium,
                risk.riskLevel().equals("HIGH") ? "100" : "150"
        );
    }

    @Tool(description = "Compare the three Allianz UK policy types — Lifetime, Annual, and Accident Only — for a customer considering their pet's risk profile.")
    public String comparePolicies(String riskLevel) {
        System.out.println(">>> comparePolicies called for risk: " + riskLevel);
        return String.format(
                "Policy Comparison for %s risk pet: | " +
                        "LIFETIME: £15,000/condition/year, ongoing conditions covered forever, " +
                        "best for %s | " +
                        "ANNUAL: £5,000/condition/year, conditions covered for 12 months only, " +
                        "good for low-medium risk | " +
                        "ACCIDENT ONLY: £3,000/accident, no illness cover, lowest cost option | " +
                        "Recommendation: %s",
                riskLevel,
                riskLevel.equals("HIGH") ? "high-risk or senior pets" : "most pets",
                riskLevel.equals("HIGH") ?
                        "Lifetime — high-risk breeds develop ongoing conditions that need year-on-year cover" :
                        "Annual — good value for healthy, low-medium risk pets"
        );
    }

    public record BreedRisk(String riskLevel, double basePremium, String notes) {}
}