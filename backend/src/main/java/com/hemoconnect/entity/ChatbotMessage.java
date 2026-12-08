package com.hemoconnect.entity;

import com.hemoconnect.entity.enums.ChatbotSourceMode;
import com.hemoconnect.entity.enums.SenderType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "chatbot_messages")
public class ChatbotMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false)
    private ChatbotConversation conversation;

    @Enumerated(EnumType.STRING)
    @Column(name = "sender_type", nullable = false, length = 10)
    private SenderType senderType;

    @Column(name = "message_text", nullable = false, columnDefinition = "TEXT")
    private String messageText;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_mode", length = 20)
    private ChatbotSourceMode sourceMode;

    @Column(name = "kb_article_code", length = 50)
    private String kbArticleCode;

    @Column(name = "confidence_score", precision = 4, scale = 3)
    private BigDecimal confidenceScore;

    @Column(name = "disclaimer_shown", nullable = false)
    private boolean disclaimerShown = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ChatbotConversation getConversation() { return conversation; }
    public void setConversation(ChatbotConversation conversation) { this.conversation = conversation; }
    public SenderType getSenderType() { return senderType; }
    public void setSenderType(SenderType senderType) { this.senderType = senderType; }
    public String getMessageText() { return messageText; }
    public void setMessageText(String messageText) { this.messageText = messageText; }
    public ChatbotSourceMode getSourceMode() { return sourceMode; }
    public void setSourceMode(ChatbotSourceMode sourceMode) { this.sourceMode = sourceMode; }
    public String getKbArticleCode() { return kbArticleCode; }
    public void setKbArticleCode(String kbArticleCode) { this.kbArticleCode = kbArticleCode; }
    public BigDecimal getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(BigDecimal confidenceScore) { this.confidenceScore = confidenceScore; }
    public boolean isDisclaimerShown() { return disclaimerShown; }
    public void setDisclaimerShown(boolean disclaimerShown) { this.disclaimerShown = disclaimerShown; }
    public Instant getCreatedAt() { return createdAt; }
}
