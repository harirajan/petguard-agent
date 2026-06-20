package com.hari.petguardagent.config;

import com.hari.petguardagent.service.ClaimsService;
import com.hari.petguardagent.service.PetProfileService;
import com.hari.petguardagent.service.RiskAssessmentService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ChatConfig {

    @Bean
    public ChatMemory chatMemory(JdbcChatMemoryRepository repository) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(repository)
                .maxMessages(10)
                .build();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder,
                                 ChatMemory chatMemory,
                                 PetProfileService petProfileService,
                                 ClaimsService claimsService,
                                 RiskAssessmentService riskAssessmentService,
                                 SimpleVectorStore vectorStore) {

        // FCA prohibited phrases — SafeGuardAdvisor blocks requests containing these
        SafeGuardAdvisor fcaAdvisor = SafeGuardAdvisor.builder()
                .sensitiveWords(List.of(
                        "guaranteed payout",
                        "definitely covered",
                        "always pay out",
                        "never rejected"
                ))
                .failureResponse(
                        "I'm unable to make guarantees about claim outcomes. " +
                                "All claims are assessed subject to full policy terms and conditions. " +
                                "Allianz UK is authorised and regulated by the Financial Conduct Authority."
                )
                .build();
        return builder
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        QuestionAnswerAdvisor.builder(vectorStore).build()
//                        ,
//                        fcaAdvisor
                )
                .defaultTools(petProfileService, claimsService, riskAssessmentService)
                .build();
    }
}