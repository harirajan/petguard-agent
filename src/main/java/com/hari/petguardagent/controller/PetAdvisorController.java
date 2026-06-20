package com.hari.petguardagent.controller;

import com.hari.petguardagent.service.PetProfileService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pet")
public class PetAdvisorController {

    private final ChatClient chatClient;
    private final PetProfileService petProfileService;

    public PetAdvisorController(ChatClient chatClient,  PetProfileService petProfileService) {
        this.chatClient = chatClient;
        this.petProfileService = petProfileService;
    }

    @GetMapping("/ask")
    public String ask(
            @RequestParam String question,
            @RequestParam(defaultValue = "hari-pet") String sessionId) {

        // If question is about coverage, force the tool call explicitly
        String enhancedQuestion = question;
        if (question.toLowerCase().contains("cover") ||
                question.toLowerCase().contains("treat") ||
                question.toLowerCase().contains("claim") ||
                question.toLowerCase().contains("diabetes") ||
                question.toLowerCase().contains("surgery") ||
                question.toLowerCase().contains("illness")) {
            enhancedQuestion = question +
                    " Please call checkCoverage tool with sessionId=" + sessionId +
                    " and report the EXACT tool result word for word.";
        }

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
                .user(enhancedQuestion)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId))
                .call()
                .content();
    }

    @GetMapping("/test-tool")
    public String testTool() {
        return petProfileService.checkCoverage("jane-pet", "diabetes");
    }
}