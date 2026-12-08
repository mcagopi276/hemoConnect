package com.hemoconnect.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Jwt jwt = new Jwt();
    private final Cors cors = new Cors();
    private final Mail mail = new Mail();
    private final Matching matching = new Matching();
    private final RateLimit rateLimit = new RateLimit();
    private final Seed seed = new Seed();
    private final BootstrapAdmin bootstrapAdmin = new BootstrapAdmin();
    private final Ai ai = new Ai();

    public Jwt getJwt() { return jwt; }
    public Cors getCors() { return cors; }
    public Mail getMail() { return mail; }
    public Matching getMatching() { return matching; }
    public RateLimit getRateLimit() { return rateLimit; }
    public Seed getSeed() { return seed; }
    public BootstrapAdmin getBootstrapAdmin() { return bootstrapAdmin; }
    public Ai getAi() { return ai; }

    public static class Jwt {
        private String secret;
        private long expirationMs = 86400000L;

        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }
        public long getExpirationMs() { return expirationMs; }
        public void setExpirationMs(long expirationMs) { this.expirationMs = expirationMs; }
    }

    public static class Cors {
        private List<String> allowedOrigins = List.of(
                "http://localhost:5173",
                "http://127.0.0.1:5173",
                "http://localhost:3000",
                "http://127.0.0.1:3000"
        );

        public List<String> getAllowedOrigins() { return allowedOrigins; }
        public void setAllowedOrigins(List<String> allowedOrigins) { this.allowedOrigins = allowedOrigins; }
    }

    public static class Mail {
        private boolean enabled = false;
        private String from = "noreply@hemoconnect.demo";

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getFrom() { return from; }
        public void setFrom(String from) { this.from = from; }
    }

    public static class Matching {
        private int defaultDonationGapDays = 90;
        private int defaultSearchRadiusKm = 10;

        public int getDefaultDonationGapDays() { return defaultDonationGapDays; }
        public void setDefaultDonationGapDays(int defaultDonationGapDays) { this.defaultDonationGapDays = defaultDonationGapDays; }
        public int getDefaultSearchRadiusKm() { return defaultSearchRadiusKm; }
        public void setDefaultSearchRadiusKm(int defaultSearchRadiusKm) { this.defaultSearchRadiusKm = defaultSearchRadiusKm; }
    }

    public static class RateLimit {
        private int authRequestsPerMinute = 15;
        private int searchRequestsPerMinute = 60;

        public int getAuthRequestsPerMinute() { return authRequestsPerMinute; }
        public void setAuthRequestsPerMinute(int authRequestsPerMinute) { this.authRequestsPerMinute = authRequestsPerMinute; }
        public int getSearchRequestsPerMinute() { return searchRequestsPerMinute; }
        public void setSearchRequestsPerMinute(int searchRequestsPerMinute) { this.searchRequestsPerMinute = searchRequestsPerMinute; }
    }

    public static class Seed {
        private boolean enabled = true;
        private String demoPassword = "";

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getDemoPassword() { return demoPassword; }
        public void setDemoPassword(String demoPassword) { this.demoPassword = demoPassword; }
    }

    public static class BootstrapAdmin {
        private boolean enabled = false;
        private String email = "";
        private String password = "";
        private String fullName = "HemoConnect System Admin";
        private String phone = "";

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }

    public static class Ai {
        private boolean llmEnabled = false;
        private String llmApiUrl;
        private String llmApiKey;
        private String llmModel;

        public boolean isLlmEnabled() { return llmEnabled; }
        public void setLlmEnabled(boolean llmEnabled) { this.llmEnabled = llmEnabled; }
        public String getLlmApiUrl() { return llmApiUrl; }
        public void setLlmApiUrl(String llmApiUrl) { this.llmApiUrl = llmApiUrl; }
        public String getLlmApiKey() { return llmApiKey; }
        public void setLlmApiKey(String llmApiKey) { this.llmApiKey = llmApiKey; }
        public String getLlmModel() { return llmModel; }
        public void setLlmModel(String llmModel) { this.llmModel = llmModel; }
    }
}
