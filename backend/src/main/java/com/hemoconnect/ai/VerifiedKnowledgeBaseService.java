package com.hemoconnect.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hemoconnect.entity.enums.LanguageCode;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;

@Service
public class VerifiedKnowledgeBaseService {

    private static final Logger log = LoggerFactory.getLogger(VerifiedKnowledgeBaseService.class);

    private final ObjectMapper objectMapper;
    private List<Map<String, Object>> articles = List.of();

    public VerifiedKnowledgeBaseService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void loadKb() {
        try (InputStream is = new ClassPathResource("kb/blood_donation_faq_kb.json").getInputStream()) {
            this.articles = objectMapper.readValue(is, new TypeReference<>() {});
            log.info("Loaded {} verified multilingual KB articles", articles.size());
        } catch (Exception ex) {
            log.warn("Could not load FAQ KB JSON: {}", ex.getMessage());
            this.articles = List.of();
        }
    }

    public Optional<KbMatch> findBestMatch(String query, LanguageCode language) {
        if (query == null || query.isBlank() || articles.isEmpty()) {
            return Optional.empty();
        }
        String normalized = query.toLowerCase(Locale.ROOT);
        String langKey = language != null ? language.name() : "en";

        Map<String, Object> bestArticle = null;
        int bestHits = 0;

        for (Map<String, Object> article : articles) {
            @SuppressWarnings("unchecked")
            List<String> keywords = (List<String>) article.getOrDefault("keywords", List.of());
            int hits = 0;
            for (String kw : keywords) {
                if (normalized.contains(kw.toLowerCase(Locale.ROOT))) {
                    hits++;
                }
            }
            if (hits > bestHits) {
                bestHits = hits;
                bestArticle = article;
            }
        }

        if (bestArticle == null || bestHits == 0) {
            return Optional.empty();
        }

        @SuppressWarnings("unchecked")
        Map<String, String> localized = (Map<String, String>) bestArticle.getOrDefault(
                langKey, bestArticle.get("en"));
        double confidence = Math.min(0.98, 0.72 + (bestHits * 0.08));
        return Optional.of(new KbMatch(
                String.valueOf(bestArticle.get("code")),
                localized.get("answer"),
                confidence
        ));
    }

    public List<Map<String, Object>> getAllArticles() {
        return articles;
    }

    public record KbMatch(String articleCode, String answer, double confidence) {}
}
