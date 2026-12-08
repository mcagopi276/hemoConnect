package com.hemoconnect.entity;

import com.hemoconnect.entity.enums.LanguageCode;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "chatbot_conversations")
public class ChatbotConversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "conversation_uuid", nullable = false, unique = true, length = 64)
    private String conversationUuid;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 5)
    private LanguageCode language = LanguageCode.en;

    @Column(length = 100)
    private String topic;

    @Column(name = "started_at", nullable = false, updatable = false)
    private Instant startedAt;

    @Column(name = "last_message_at", nullable = false)
    private Instant lastMessageAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.startedAt = now;
        this.lastMessageAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.lastMessageAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getConversationUuid() { return conversationUuid; }
    public void setConversationUuid(String conversationUuid) { this.conversationUuid = conversationUuid; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public LanguageCode getLanguage() { return language; }
    public void setLanguage(LanguageCode language) { this.language = language; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getLastMessageAt() { return lastMessageAt; }
    public void setLastMessageAt(Instant lastMessageAt) { this.lastMessageAt = lastMessageAt; }
}
