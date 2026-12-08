package com.hemoconnect.ai;

import com.hemoconnect.config.AppProperties;
import com.hemoconnect.entity.ChatbotConversation;
import com.hemoconnect.entity.ChatbotMessage;
import com.hemoconnect.entity.User;
import com.hemoconnect.entity.enums.ChatbotSourceMode;
import com.hemoconnect.entity.enums.LanguageCode;
import com.hemoconnect.entity.enums.SenderType;
import com.hemoconnect.exception.ResourceNotFoundException;
import com.hemoconnect.exception.UnauthorizedAccessException;
import com.hemoconnect.repository.ChatbotConversationRepository;
import com.hemoconnect.repository.ChatbotMessageRepository;
import com.hemoconnect.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * Grounded blood-donation FAQ & process assistant.
 * Always prioritizes the verified multilingual knowledge base and never invents
 * unverified medical diagnoses or eligibility certifications.
 */
@Service
public class GroundedChatbotService {

    private static final Logger log = LoggerFactory.getLogger(GroundedChatbotService.class);

    private final VerifiedKnowledgeBaseService kbService;
    private final ChatbotConversationRepository conversationRepository;
    private final ChatbotMessageRepository messageRepository;
    private final UserRepository userRepository;
    private final AppProperties appProperties;
    private final RestTemplate restTemplate = new RestTemplate();

    public GroundedChatbotService(
            VerifiedKnowledgeBaseService kbService,
            ChatbotConversationRepository conversationRepository,
            ChatbotMessageRepository messageRepository,
            UserRepository userRepository,
            AppProperties appProperties) {
        this.kbService = kbService;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.appProperties = appProperties;
    }

    @Transactional
    public ChatbotResponse sendMessage(Long userId, ChatbotRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LanguageCode lang = req.getLanguage() != null ? req.getLanguage() : user.getPreferredLanguage();

        ChatbotConversation conversation;
        if (req.getConversationUuid() != null && !req.getConversationUuid().isBlank()) {
            conversation = conversationRepository.findByConversationUuid(req.getConversationUuid().trim())
                    .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));
            if (!conversation.getUser().getId().equals(userId)) {
                throw new UnauthorizedAccessException("Cannot access another user's conversation");
            }
        } else {
            conversation = new ChatbotConversation();
            conversation.setConversationUuid("conv-" + UUID.randomUUID());
            conversation.setUser(user);
            conversation.setLanguage(lang);
            conversation.setTopic("Blood Donation Guidance");
            conversation = conversationRepository.save(conversation);
        }

        ChatbotMessage userMsg = new ChatbotMessage();
        userMsg.setConversation(conversation);
        userMsg.setSenderType(SenderType.USER);
        userMsg.setMessageText(req.getMessage().trim());
        userMsg.setDisclaimerShown(false);
        messageRepository.save(userMsg);

        Optional<VerifiedKnowledgeBaseService.KbMatch> kbMatch = kbService.findBestMatch(req.getMessage(), lang);

        String replyText;
        ChatbotSourceMode sourceMode;
        String kbCode = null;
        BigDecimal confidence;

        if (kbMatch.isPresent()) {
            replyText = kbMatch.get().answer();
            sourceMode = ChatbotSourceMode.VERIFIED_KB;
            kbCode = kbMatch.get().articleCode();
            confidence = BigDecimal.valueOf(kbMatch.get().confidence()).setScale(3, RoundingMode.HALF_UP);
        } else if (isLlmConfigured()) {
            Optional<String> llmReply = queryGroundedLlm(req.getMessage(), lang);
            if (llmReply.isPresent()) {
                replyText = llmReply.get();
                sourceMode = ChatbotSourceMode.LLM_GROUNDED;
                confidence = new BigDecimal("0.780");
            } else {
                replyText = safeFallbackMessage(lang);
                sourceMode = ChatbotSourceMode.FALLBACK_SAFE;
                confidence = new BigDecimal("0.500");
            }
        } else {
            replyText = safeFallbackMessage(lang);
            sourceMode = ChatbotSourceMode.FALLBACK_SAFE;
            confidence = new BigDecimal("0.500");
        }

        String disclaimer = disclaimerForLanguage(lang);

        ChatbotMessage botMsg = new ChatbotMessage();
        botMsg.setConversation(conversation);
        botMsg.setSenderType(SenderType.BOT);
        botMsg.setMessageText(replyText);
        botMsg.setSourceMode(sourceMode);
        botMsg.setKbArticleCode(kbCode);
        botMsg.setConfidenceScore(confidence);
        botMsg.setDisclaimerShown(true);
        messageRepository.save(botMsg);

        ChatbotResponse response = new ChatbotResponse();
        response.setConversationUuid(conversation.getConversationUuid());
        response.setLanguage(lang);
        response.setReply(replyText);
        response.setSourceMode(sourceMode);
        response.setKbArticleCode(kbCode);
        response.setConfidenceScore(confidence);
        response.setMedicalDisclaimer(disclaimer);
        return response;
    }

    @Transactional(readOnly = true)
    public List<ChatbotMessageDto> getConversationMessages(Long userId, String conversationUuid) {
        ChatbotConversation conv = conversationRepository.findByConversationUuid(conversationUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));
        if (!conv.getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("Cannot access another user's conversation");
        }
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conv.getId())
                .stream()
                .map(m -> {
                    ChatbotMessageDto dto = new ChatbotMessageDto();
                    dto.setId(m.getId());
                    dto.setSenderType(m.getSenderType());
                    dto.setMessageText(m.getMessageText());
                    dto.setSourceMode(m.getSourceMode());
                    dto.setKbArticleCode(m.getKbArticleCode());
                    dto.setConfidenceScore(m.getConfidenceScore());
                    dto.setDisclaimerShown(m.isDisclaimerShown());
                    dto.setCreatedAt(m.getCreatedAt());
                    return dto;
                })
                .toList();
    }

    private boolean isLlmConfigured() {
        return appProperties.getAi().isLlmEnabled()
                && appProperties.getAi().getLlmApiUrl() != null && !appProperties.getAi().getLlmApiUrl().isBlank()
                && appProperties.getAi().getLlmApiKey() != null && !appProperties.getAi().getLlmApiKey().isBlank();
    }

    @SuppressWarnings("unchecked")
    private Optional<String> queryGroundedLlm(String userMessage, LanguageCode lang) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(appProperties.getAi().getLlmApiKey());

            String systemPrompt = "You are HemoConnect's blood donation assistant. Respond in language '" + lang.name()
                    + "'. Only answer general blood donation process questions. Never diagnose medical conditions or certify donor eligibility.";

            Map<String, Object> body = Map.of(
                    "model", appProperties.getAi().getLlmModel() != null ? appProperties.getAi().getLlmModel() : "gpt-4o-mini",
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userMessage)
                    ),
                    "temperature", 0.2
            );
            ResponseEntity<Map> resp = restTemplate.postForEntity(
                    appProperties.getAi().getLlmApiUrl(), new HttpEntity<>(body, headers), Map.class);
            if (resp.getBody() != null && resp.getBody().get("choices") instanceof List<?> choices && !choices.isEmpty()) {
                Map<String, Object> first = (Map<String, Object>) choices.get(0);
                Map<String, Object> msg = (Map<String, Object>) first.get("message");
                if (msg != null && msg.get("content") != null) {
                    return Optional.of(String.valueOf(msg.get("content")));
                }
            }
        } catch (Exception ex) {
            log.warn("Optional LLM fallback failed safely: {}", ex.getMessage());
        }
        return Optional.empty();
    }

    private String safeFallbackMessage(LanguageCode lang) {
        return switch (lang) {
            case hi -> "मैं केवल सत्यापित रक्तदान प्रक्रिया, पात्रता अंतराल (90-दिन का प्रारंभिक फ़िल्टर), घटक अनुकूलता और प्रमाणपत्र जानकारी में सहायता कर सकता हूँ। कृपया विशिष्ट चिकित्सीय सलाह के लिए अपने नजदीकी प्रमाणित रक्त-बैंक चिकित्सक से संपर्क करें।";
            case mr -> "मी फक्त प्रमाणित रक्तदान प्रक्रिया, पात्रता कालावधी (९० दिवसांचा प्राथमिक फिल्टर), घटक सुसंगतता आणि प्रमाणपत्र माहितीबाबत मदत करू शकतो. वैद्यकीय सल्ल्यासाठी कृपया जवळच्या प्रमाणित रक्तपेढीतील डॉक्टरांशी संपर्क साधा.";
            default -> "I can answer verified questions about donor eligibility guidelines, the 90-day prototype scheduling filter, component compatibility (PRBC/Plasma/Platelets), pre/post-donation care, and QR certificates. For specific clinical questions, please consult a qualified blood-bank medical officer.";
        };
    }

    private String disclaimerForLanguage(LanguageCode lang) {
        return switch (lang) {
            case hi -> "अस्वीकरण: यह जानकारी केवल शैक्षिक व प्रक्रिया सहायता के लिए है। यह चिकित्सीय निदान या अंतिम दाता पात्रता प्रमाणन नहीं है।";
            case mr -> "अस्वीकरण: ही माहिती फक्त मार्गदर्शनासाठी आहे. हे वैद्यकीय निदान किंवा अंतिम पात्रता प्रमाणपत्र नाही.";
            default -> "Disclaimer: Informational guidance only. HemoConnect AI does not provide medical diagnosis or certify final donor eligibility.";
        };
    }
}
