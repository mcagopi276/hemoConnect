package com.hemoconnect.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hemoconnect.dto.auth.DonorRegisterRequest;
import com.hemoconnect.dto.auth.HospitalRegisterRequest;
import com.hemoconnect.dto.auth.LoginRequest;
import com.hemoconnect.entity.User;
import com.hemoconnect.entity.enums.*;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthAndSecurityIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private String adminToken;

    @BeforeEach
    void setupAdmin() throws Exception {
        User admin = new User();
        admin.setEmail("testadmin@hemoconnect.demo");
        admin.setPasswordHash(passwordEncoder.encode("AdminPass@123"));
        admin.setFullName("Test Admin");
        admin.setPhone("+919899999901");
        admin.setRole(UserRole.ADMIN);
        admin.setAccountStatus(AccountStatus.ACTIVE);
        admin.setEmailVerified(true);
        userRepository.save(admin);

        LoginRequest login = new LoginRequest();
        login.setEmail("testadmin@hemoconnect.demo");
        login.setPassword("AdminPass@123");

        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        adminToken = json.get("accessToken").asText();
    }

    @Test
    void donorRegistrationAndRoleBasedAccess_shouldEnforceJwtAndRbac() throws Exception {
        DonorRegisterRequest reg = new DonorRegisterRequest();
        reg.setFullName("Integration Donor");
        reg.setEmail("donor.int@hemoconnect.demo");
        reg.setPassword("DonorPass@123");
        reg.setPhone("+919899999902");
        reg.setBloodGroup(BloodGroup.O_NEG);
        reg.setDateOfBirth(LocalDate.of(1997, 5, 10));
        reg.setGender(Gender.MALE);
        reg.setWeightKg(new BigDecimal("68.00"));
        reg.setCity("Pune");
        reg.setState("Maharashtra");
        reg.setPostalCode("411004");
        reg.setLatitude(new BigDecimal("18.516726"));
        reg.setLongitude(new BigDecimal("73.841520"));

        MvcResult regRes = mockMvc.perform(post("/api/auth/register/donor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("DONOR"))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();

        String donorToken = objectMapper.readTree(regRes.getResponse().getContentAsString()).get("accessToken").asText();

        // Donor can read own profile
        mockMvc.perform(get("/api/donors/me").header("Authorization", "Bearer " + donorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bloodGroup").value("O_NEG"));

        // Donor is forbidden from Admin endpoints
        mockMvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + donorToken))
                .andExpect(status().isForbidden());

        // Unauthenticated request is rejected with 401
        mockMvc.perform(get("/api/donors/me"))
                .andExpect(status().isUnauthorized());

        // Admin can access admin endpoint
        mockMvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void hospitalRegistration_shouldStartPendingAndRequireAdminVerification() throws Exception {
        HospitalRegisterRequest reg = new HospitalRegisterRequest();
        reg.setFullName("Hospital Director");
        reg.setEmail("hosp.int@hemoconnect.demo");
        reg.setPassword("HospPass@123");
        reg.setPhone("+919899999903");
        reg.setHospitalName("Integration Test Hospital");
        reg.setRegistrationNumber("REG-INT-2026");
        reg.setHospitalType(HospitalType.CHARITABLE);
        reg.setEmergencyPhone("+912025559999");
        reg.setAddressLine("10 Health Way");
        reg.setCity("Pune");
        reg.setState("Maharashtra");
        reg.setPostalCode("411001");
        reg.setLatitude(new BigDecimal("18.520400"));
        reg.setLongitude(new BigDecimal("73.856700"));

        MvcResult regRes = mockMvc.perform(post("/api/auth/register/hospital")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.hospitalVerificationStatus").value("PENDING"))
                .andReturn();

        JsonNode json = objectMapper.readTree(regRes.getResponse().getContentAsString());
        long hospitalId = json.get("hospitalProfileId").asLong();
        String hospToken = json.get("accessToken").asText();

        // Pending hospital cannot search donors
        mockMvc.perform(get("/api/donors/search").header("Authorization", "Bearer " + hospToken))
                .andExpect(status().isForbidden());

        // Admin verifies hospital
        mockMvc.perform(patch("/api/admin/hospitals/" + hospitalId + "/verify")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"verificationStatus\":\"VERIFIED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verificationStatus").value("VERIFIED"));

        // Verified hospital can now search donors
        mockMvc.perform(get("/api/donors/search").header("Authorization", "Bearer " + hospToken))
                .andExpect(status().isOk());
    }

    @Test
    void invalidEnumOrMalformedPayload_shouldReturnBadRequestInsteadOfServerError() throws Exception {
        mockMvc.perform(post("/api/auth/register/hospital")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"hospitalType\":\"INVALID_ENUM_VALUE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
