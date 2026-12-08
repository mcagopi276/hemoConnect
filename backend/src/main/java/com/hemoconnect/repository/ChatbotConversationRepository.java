package com.hemoconnect.repository;

import com.hemoconnect.entity.ChatbotConversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChatbotConversationRepository extends JpaRepository<ChatbotConversation, Long> {
    Optional<ChatbotConversation> findByConversationUuid(String conversationUuid);
    Page<ChatbotConversation> findByUserIdOrderByLastMessageAtDesc(Long userId, Pageable pageable);
}
