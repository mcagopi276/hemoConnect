package com.hemoconnect.ai;

import com.hemoconnect.entity.enums.LanguageCode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ChatbotRequest {
    private String conversationUuid;

    @NotBlank(message = "Message cannot be empty")
    @Size(max = 1000)
    private String message;

    private LanguageCode language = LanguageCode.en;

    public String getConversationUuid() { return conversationUuid; }
    public void setConversationUuid(String conversationUuid) { this.conversationUuid = conversationUuid; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public LanguageCode getLanguage() { return language; }
    public void setLanguage(LanguageCode language) { this.language = language; }
}
