package com.hari.petguardagent.service;

import com.hari.petguardagent.entity.Claim;
import com.hari.petguardagent.repository.ClaimRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

@Service
public class ClaimsService {

    private final ClaimRepository claimRepository;

    public ClaimsService(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }

    @Tool(description = "Register a new insurance claim for a customer. Call this after confirming coverage and calculating payout. Returns a claim reference number.")
    public String registerClaim(
            String sessionId,
            String conditionOrTreatment,
            double vetBillAmount,
            double estimatedPayout) {

        System.out.println(">>> registerClaim called for: " + sessionId);

        // Generate claim reference
        String claimRef = "CLM-" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                "-" + String.format("%04d", new Random().nextInt(9999));

        Claim claim = new Claim();
        claim.setSessionId(sessionId);
        claim.setClaimReference(claimRef);
        claim.setCondition(conditionOrTreatment);
        claim.setVetBillAmount(vetBillAmount);
        claim.setEstimatedPayout(estimatedPayout);
        claim.setStatus("SUBMITTED");
        claim.setSubmittedAt(LocalDateTime.now().toString());
        claimRepository.save(claim);

        return String.format(
                "Claim registered successfully! | " +
                        "Claim Reference: %s | " +
                        "Condition: %s | " +
                        "Vet Bill: £%.2f | " +
                        "Estimated Payout: £%.2f | " +
                        "Status: SUBMITTED | " +
                        "Next Steps: Submit your vet invoice within 90 days. " +
                        "Allianz will assess within 5 working days.",
                claimRef, conditionOrTreatment, vetBillAmount, estimatedPayout
        );
    }

    @Tool(description = "Get all claims history for a customer")
    public String getClaimsHistory(String sessionId) {
        System.out.println(">>> getClaimsHistory called for: " + sessionId);
        var claims = claimRepository.findBySessionId(sessionId);
        if (claims.isEmpty()) return "No claims found for this policy.";

        StringBuilder sb = new StringBuilder("Claims History:\n");
        for (Claim c : claims) {
            sb.append(String.format(
                    "| Ref: %s | Condition: %s | Bill: £%.2f | Payout: £%.2f | Status: %s | Date: %s\n",
                    c.getClaimReference(), c.getCondition(),
                    c.getVetBillAmount(), c.getEstimatedPayout(),
                    c.getStatus(), c.getSubmittedAt()
            ));
        }
        return sb.toString();
    }
}