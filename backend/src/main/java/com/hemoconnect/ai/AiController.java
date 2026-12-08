package com.hemoconnect.ai;

import com.hemoconnect.security.CustomUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final GroundedChatbotService chatbotService;
    private final StockPredictionService stockPredictionService;

    public AiController(GroundedChatbotService chatbotService, StockPredictionService stockPredictionService) {
        this.chatbotService = chatbotService;
        this.stockPredictionService = stockPredictionService;
    }

    @PostMapping("/chatbot/message")
    public ResponseEntity<ChatbotResponse> sendChatbotMessage(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody ChatbotRequest request) {
        return ResponseEntity.ok(chatbotService.sendMessage(principal.getId(), request));
    }

    @GetMapping("/chatbot/conversations/{conversationUuid}/messages")
    public ResponseEntity<List<ChatbotMessageDto>> getConversationMessages(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable String conversationUuid) {
        return ResponseEntity.ok(chatbotService.getConversationMessages(principal.getId(), conversationUuid));
    }

    @PostMapping("/predictions/forecast")
    @PreAuthorize("hasAnyRole('HOSPITAL', 'ADMIN')")
    public ResponseEntity<StockPredictionDto> generateForecast(@Valid @RequestBody StockPredictionRequest request) {
        return ResponseEntity.ok(stockPredictionService.generateForecast(request));
    }

    @GetMapping("/predictions")
    @PreAuthorize("hasAnyRole('HOSPITAL', 'ADMIN')")
    public ResponseEntity<List<StockPredictionDto>> listPredictions(@RequestParam(required = false) Long hospitalId) {
        return ResponseEntity.ok(stockPredictionService.listPredictions(hospitalId));
    }
}
