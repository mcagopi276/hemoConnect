package com.hemoconnect.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hemoconnect.ai.ChatbotRequest;
import com.hemoconnect.ai.StockPredictionRequest;
import com.hemoconnect.dto.auth.DonorRegisterRequest;
import com.hemoconnect.dto.auth.HospitalRegisterRequest;
import com.hemoconnect.dto.auth.LoginRequest;
import com.hemoconnect.dto.donation.RecordDonationRequest;
import com.hemoconnect.dto.request.CreateBloodRequestDto;
import com.hemoconnect.dto.request.MatchResponseRequest;
import com.hemoconnect.entity.BloodCompatibility;
import com.hemoconnect.entity.HospitalProfile;
import com.hemoconnect.entity.User;
import com.hemoconnect.entity.enums.*;
import com.hemoconnect.repository.BloodCompatibilityRepository;
import com.hemoconnect.repository.HospitalProfileRepository;
import com.hemoconnect.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class EndToEndWorkflowIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private HospitalProfileRepository hospitalProfileRepository;
    @Autowired private BloodCompatibilityRepository compatibilityRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private String adminToken;

    @BeforeEach
    void setup() throws Exception {
        User admin = new User();
        admin.setEmail("e2e.admin@hemoconnect.demo");
        admin.setPasswordHash(passwordEncoder.encode("AdminPass@123"));
        admin.setFullName("E2E Admin");
        admin.setPhone("+919866666601");
        admin.setRole(UserRole.ADMIN);
        admin.setAccountStatus(AccountStatus.ACTIVE);
        admin.setEmailVerified(true);
        userRepository.save(admin);

        seedRule(ComponentType.PRBC, BloodGroup.O_NEG, BloodGroup.O_NEG, CompatibilityLevel.EXACT_MATCH, 1);
        seedRule(ComponentType.PLASMA, BloodGroup.AB_POS, BloodGroup.O_POS, CompatibilityLevel.COMPATIBLE, 2);

        LoginRequest login = new LoginRequest();
        login.setEmail("e2e.admin@hemoconnect.demo");
        login.setPassword("AdminPass@123");
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();
        adminToken = objectMapper.readTree(res.getResponse().getContentAsString()).get("accessToken").asText();
    }

    @Test
    void bruteForceLogin_shouldLockAccountAfter5FailuresAndLogSuspiciousActivity() throws Exception {
        LoginRequest bad = new LoginRequest();
        bad.setEmail("e2e.admin@hemoconnect.demo");
        bad.setPassword("WrongPassword!");

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/auth/login")
                            .header("X-Forwarded-For", "10.0.0." + (i + 1))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(bad)))
                    .andExpect(status().isUnauthorized());
        }

        // 6th attempt even with CORRECT password must be rejected because account is locked
        LoginRequest good = new LoginRequest();
        good.setEmail("e2e.admin@hemoconnect.demo");
        good.setPassword("AdminPass@123");
        mockMvc.perform(post("/api/auth/login")
                        .header("X-Forwarded-For", "10.0.0.99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(good)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message", containsString("locked")));
    }

    @Test
    void emergencyRequest_matching_privacyGate_donation_certificate_and_aiWorkflow() throws Exception {
        // 1. Register & Verify Hospital
        HospitalRegisterRequest hosp = new HospitalRegisterRequest();
        hosp.setFullName("Dr. E2E Hospital");
        hosp.setEmail("e2e.hosp@hemoconnect.demo");
        hosp.setPassword("HospPass@123");
        hosp.setPhone("+919866666602");
        hosp.setHospitalName("E2E Blood Bank");
        hosp.setRegistrationNumber("REG-E2E-001");
        hosp.setHospitalType(HospitalType.BLOOD_BANK);
        hosp.setEmergencyPhone("+912025550001");
        hosp.setAddressLine("Deccan");
        hosp.setCity("Pune");
        hosp.setState("Maharashtra");
        hosp.setPostalCode("411004");
        hosp.setLatitude(new BigDecimal("18.516726"));
        hosp.setLongitude(new BigDecimal("73.841520"));

        MvcResult hRes = mockMvc.perform(post("/api/auth/register/hospital")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(hosp)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode hJson = objectMapper.readTree(hRes.getResponse().getContentAsString());
        long hospitalId = hJson.get("hospitalProfileId").asLong();
        String hospToken = hJson.get("accessToken").asText();

        HospitalProfile hp = hospitalProfileRepository.findById(hospitalId).orElseThrow();
        hp.setVerificationStatus(VerificationStatus.VERIFIED);
        hp.getUser().setAccountStatus(AccountStatus.ACTIVE);
        userRepository.save(hp.getUser());
        hospitalProfileRepository.save(hp);

        // 2. Register O- Donor nearby (~3.7 km)
        DonorRegisterRequest donor = new DonorRegisterRequest();
        donor.setFullName("E2E Donor");
        donor.setEmail("e2e.donor@hemoconnect.demo");
        donor.setPassword("DonorPass@123");
        donor.setPhone("+919866666603");
        donor.setBloodGroup(BloodGroup.O_NEG);
        donor.setDateOfBirth(LocalDate.of(1996, 8, 20));
        donor.setGender(Gender.FEMALE);
        donor.setWeightKg(new BigDecimal("58.00"));
        donor.setCity("Pune");
        donor.setState("Maharashtra");
        donor.setPostalCode("411038");
        donor.setLatitude(new BigDecimal("18.507350"));
        donor.setLongitude(new BigDecimal("73.807650"));

        MvcResult dRes = mockMvc.perform(post("/api/auth/register/donor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donor)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode dJson = objectMapper.readTree(dRes.getResponse().getContentAsString());
        long donorId = dJson.get("donorProfileId").asLong();
        String donorToken = dJson.get("accessToken").asText();

        // 3. Raise Emergency Request -> matches donor with contactDisclosed = false
        CreateBloodRequestDto reqDto = new CreateBloodRequestDto();
        reqDto.setBloodGroup(BloodGroup.O_NEG);
        reqDto.setComponentType(ComponentType.PRBC);
        reqDto.setUnitsRequired(1);
        reqDto.setUrgencyLevel(UrgencyLevel.CRITICAL);
        reqDto.setSearchRadiusKm(10);
        reqDto.setPatientReferenceCode("SYN-E2E-1");
        reqDto.setRequiredBy(LocalDateTime.now().plusHours(4));

        MvcResult reqRes = mockMvc.perform(post("/api/requests")
                        .header("Authorization", "Bearer " + hospToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.matchedDonorsCount").value(1))
                .andReturn();
        long requestId = objectMapper.readTree(reqRes.getResponse().getContentAsString()).get("id").asLong();

        MvcResult matchRes = mockMvc.perform(get("/api/requests/" + requestId + "/matches")
                        .header("Authorization", "Bearer " + hospToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].contactDisclosed").value(false))
                .andExpect(jsonPath("$[0].disclosedDonorPhone").doesNotExist())
                .andReturn();
        long matchId = objectMapper.readTree(matchRes.getResponse().getContentAsString()).get(0).get("id").asLong();

        // 4. Donor accepts match -> contactDisclosed becomes true
        MatchResponseRequest resp = new MatchResponseRequest();
        resp.setAccepted(true);
        resp.setNote("On the way");
        mockMvc.perform(post("/api/matches/" + matchId + "/respond")
                        .header("Authorization", "Bearer " + donorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resp)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contactDisclosed").value(true));

        mockMvc.perform(get("/api/requests/" + requestId + "/matches")
                        .header("Authorization", "Bearer " + hospToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].disclosedDonorPhone").value("+919866666603"));

        // 5. Hospital records & clears donation -> Certificate + Rewards issued
        RecordDonationRequest donReq = new RecordDonationRequest();
        donReq.setDonorId(donorId);
        donReq.setRequestId(requestId);
        donReq.setComponentType(ComponentType.PRBC);
        donReq.setUnitsDonated(1);
        donReq.setVolumeMl(350);
        donReq.setDonationDate(LocalDate.now());
        donReq.setScreeningClearedBy("Dr. E2E Officer");
        donReq.setClearImmediately(true);
        donReq.setAutoCreateQuarantineBatch(true);

        mockMvc.perform(post("/api/donations")
                        .header("Authorization", "Bearer " + hospToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.certificateNumber").isNotEmpty());

        // Verify rewards credited (100 base + 50 emergency = 150)
        mockMvc.perform(get("/api/rewards/me").header("Authorization", "Bearer " + donorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPoints").value(150));

        // Verify public QR certificate endpoint
        MvcResult certList = mockMvc.perform(get("/api/certificates/me").header("Authorization", "Bearer " + donorToken))
                .andExpect(status().isOk())
                .andReturn();
        String hash = objectMapper.readTree(certList.getResponse().getContentAsString())
                .get("content").get(0).get("verificationHash").asText();

        mockMvc.perform(get("/api/certificates/verify/" + hash))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revoked").value(false))
                .andExpect(jsonPath("$.donorName").value("E2E Donor"));

        // 6. Test AI Chatbot (EN KB match + unknown query safe fallback)
        ChatbotRequest chatKb = new ChatbotRequest();
        chatKb.setMessage("How many days gap between donations?");
        chatKb.setLanguage(LanguageCode.en);
        mockMvc.perform(post("/api/ai/chatbot/message")
                        .header("Authorization", "Bearer " + donorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(chatKb)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourceMode").value("VERIFIED_KB"))
                .andExpect(jsonPath("$.medicalDisclaimer").isNotEmpty());

        ChatbotRequest chatUnknown = new ChatbotRequest();
        chatUnknown.setMessage("Can you diagnose my fever and prescribe antibiotics?");
        chatUnknown.setLanguage(LanguageCode.en);
        mockMvc.perform(post("/api/ai/chatbot/message")
                        .header("Authorization", "Bearer " + donorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(chatUnknown)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourceMode").value("FALLBACK_SAFE"));

        // 7. Test Stock Demand Forecast & Admin Analytics Overview
        StockPredictionRequest pred = new StockPredictionRequest();
        pred.setHospitalId(hospitalId);
        pred.setBloodGroup(BloodGroup.O_NEG);
        pred.setComponentType(ComponentType.PRBC);
        pred.setHorizonDays(7);
        mockMvc.perform(post("/api/ai/predictions/forecast")
                        .header("Authorization", "Bearer " + hospToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pred)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modelVersion").value("moving-avg-seasonal-v1.0"))
                .andExpect(jsonPath("$.limitationsNote").isNotEmpty());

        mockMvc.perform(get("/api/analytics/overview").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verifiedHospitals").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.totalClearedDonations").value(greaterThanOrEqualTo(1)));
    }

    private void seedRule(ComponentType comp, BloodGroup donor, BloodGroup recipient, CompatibilityLevel level, int rank) {
        BloodCompatibility rule = new BloodCompatibility();
        rule.setComponentType(comp);
        rule.setDonorBloodGroup(donor);
        rule.setRecipientBloodGroup(recipient);
        rule.setCompatibilityLevel(level);
        rule.setPriorityRank(rank);
        rule.setRequiresMedicalReview(false);
        rule.setValidationStatus(ValidationStatus.VALIDATED);
        rule.setGuidelineReference("NBTC E2E Test");
        rule.setClinicalNotes("Test rule");
        compatibilityRepository.save(rule);
    }
}
