//package com.hari.petguardagent.advisor;
//
//import org.springframework.ai.chat.client.advisor.api.AdvisedRequest;
//import org.springframework.ai.chat.client.advisor.api.AdvisedResponse;
//import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
//import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
//import org.springframework.ai.chat.messages.AssistantMessage;
//import org.springframework.ai.chat.model.ChatResponse;
//import org.springframework.ai.chat.model.Generation;
//
//import java.util.List;
//
//public class FCAComplianceAdvisor implements CallAdvisor {
//
//    private static final List<String> PROHIBITED_PHRASES = List.of(
//            "guaranteed", "100% covered", "always covered",
//            "never be rejected", "definitely covered", "promise"
//    );
//
//    private static final String FCA_DISCLAIMER =
//            "\n\n⚠️ Regulatory Notice: This information is for guidance only. " +
//                    "Final claim decisions are subject to full policy terms and conditions. " +
//                    "Allianz UK is authorised and regulated by the Financial Conduct Authority.";
//
//    private static final List<String> COVERAGE_KEYWORDS = List.of(
//            "covered", "coverage", "claim", "payout", "policy"
//    );
//
//    @Override
//    public AdvisedResponse adviseCall(AdvisedRequest request, CallAdvisorChain chain) {
//        // Let the response generate first
//        AdvisedResponse response = chain.nextCall(request);
//
//        String responseText = response.response()
//                .getResult()
//                .getOutput()
//                .getText();
//
//        System.out.println(">>> FCA Compliance Advisor checking response...");
//
//        // Check prohibited phrases
//        for (String phrase : PROHIBITED_PHRASES) {
//            if (responseText.toLowerCase().contains(phrase.toLowerCase())) {
//                System.out.println(">>> FCA VIOLATION: '" + phrase + "' detected and removed");
//                responseText = responseText.replaceAll("(?i)" + phrase,
//                        "[REMOVED - regulatory compliance]");
//            }
//        }
//
//        // Add disclaimer if coverage discussed
//        boolean needsDisclaimer = COVERAGE_KEYWORDS.stream()
//                .anyMatch(k -> responseText.toLowerCase().contains(k));
//
//        if (needsDisclaimer && !responseText.contains("Regulatory Notice")) {
//            System.out.println(">>> FCA Compliance Advisor adding disclaimer");
//            responseText = responseText + FCA_DISCLAIMER;
//        }
//
//        System.out.println(">>> FCA Compliance check complete");
//
//        // Rebuild response with modified text
//        Generation modified = new Generation(new AssistantMessage(responseText));
//        ChatResponse modifiedChat = new ChatResponse(List.of(modified));
//        return new AdvisedResponse(modifiedChat, response.adviseContext());
//    }
//
//    @Override
//    public String getName() {
//        return "FCAComplianceAdvisor";
//    }
//
//    @Override
//    public int getOrder() {
//        return 0;
//    }
//}