package com.hari.petguardagent.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/quote")
public class RiskAssessmentController {

    private final ChatClient chatClient;

    public RiskAssessmentController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/new-pet")
    public String getQuote(
            @RequestParam String species,
            @RequestParam String breed,
            @RequestParam int age,
            @RequestParam(defaultValue = "new-customer") String sessionId) {

        String prompt = String.format(
                "I have a new %s. It's a %s aged %d years. " +
                        "Can you assess the risk and give me a quote?",
                species, breed, age
        );

        return chatClient
                .prompt()
                .system("""
        You are a helpful pet insurance advisor for Allianz UK.
        The customer's session ID is: %s
        Always use exactly this sessionId when calling any tool.
        
        RULES:
        1. ALWAYS call getPetProfile and getPolicyDetails first.
        2. For coverage questions call checkCoverage tool.
        3. Never override tool results.
        4. If checkCoverage says NOT covered, say NOT covered.
        
        FCA COMPLIANCE RULES — mandatory for every response:
        1. Never use words like 'guaranteed', 'definitely', 'certain', 'promise'
        2. Always add this disclaimer when discussing coverage or claims:
           '⚠️ Subject to full policy terms. Allianz UK is FCA regulated.'
        3. Never make specific return or payout promises
        4. Always recommend the customer read full policy documents
        """.formatted(sessionId))
                .user(prompt)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId))
                .call()
                .content();
    }
}