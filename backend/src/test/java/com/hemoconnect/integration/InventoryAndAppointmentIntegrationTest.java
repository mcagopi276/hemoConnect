package com.hemoconnect.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hemoconnect.appointment.BookAppointmentRequest;
import com.hemoconnect.dto.auth.DonorRegisterRequest;
import com.hemoconnect.dto.auth.HospitalRegisterRequest;
import com.hemoconnect.entity.HospitalProfile;
import com.hemoconnect.entity.User;
import com.hemoconnect.entity.enums.*;
import com.hemoconnect.inventory.CreateInventoryBatchRequest;
import com.hemoconnect.inventory.QuarantineReleaseRequest;
import com.hemoconnect.inventory.StockIssueRequest;
import com.hemoconnect.repository.HospitalProfileRepository;
import com.hemoconnect.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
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
class InventoryAndAppointmentIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private HospitalProfileRepository hospitalProfileRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void appointmentDuplicateBooking_and_inventoryQuarantineFlow_shouldEnforceRules() throws Exception {
        // 1. Register & verify hospital directly in test setup
        HospitalRegisterRequest hospReg = new HospitalRegisterRequest();
        hospReg.setFullName("Flow Hospital");
        hospReg.setEmail("flow.hosp@hemoconnect.demo");
        hospReg.setPassword("FlowPass@123");
        hospReg.setPhone("+919877777701");
        hospReg.setHospitalName("Flow Test Blood Bank");
        hospReg.setRegistrationNumber("REG-FLOW-01");
        hospReg.setHospitalType(HospitalType.BLOOD_BANK);
        hospReg.setEmergencyPhone("+912025551111");
        hospReg.setAddressLine("Flow Street");
        hospReg.setCity("Pune");
        hospReg.setState("Maharashtra");
        hospReg.setPostalCode("411001");
        hospReg.setLatitude(new BigDecimal("18.520000"));
        hospReg.setLongitude(new BigDecimal("73.850000"));
        hospReg.setLowStockThresholdUnits(5);

        MvcResult hospRes = mockMvc.perform(post("/api/auth/register/hospital")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(hospReg)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode hospJson = objectMapper.readTree(hospRes.getResponse().getContentAsString());
        long hospitalId = hospJson.get("hospitalProfileId").asLong();
        String hospToken = hospJson.get("accessToken").asText();

        HospitalProfile hp = hospitalProfileRepository.findById(hospitalId).orElseThrow();
        hp.setVerificationStatus(VerificationStatus.VERIFIED);
        User hu = hp.getUser();
        hu.setAccountStatus(AccountStatus.ACTIVE);
        userRepository.save(hu);
        hospitalProfileRepository.save(hp);

        // 2. Register donor & test duplicate appointment prevention
        DonorRegisterRequest donorReg = new DonorRegisterRequest();
        donorReg.setFullName("Flow Donor");
        donorReg.setEmail("flow.donor@hemoconnect.demo");
        donorReg.setPassword("FlowPass@123");
        donorReg.setPhone("+919877777702");
        donorReg.setBloodGroup(BloodGroup.A_POS);
        donorReg.setDateOfBirth(LocalDate.of(1998, 2, 15));
        donorReg.setGender(Gender.FEMALE);
        donorReg.setWeightKg(new BigDecimal("55.00"));
        donorReg.setCity("Pune");
        donorReg.setState("Maharashtra");
        donorReg.setPostalCode("411004");
        donorReg.setLatitude(new BigDecimal("18.525000"));
        donorReg.setLongitude(new BigDecimal("73.855000"));

        MvcResult donorRes = mockMvc.perform(post("/api/auth/register/donor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donorReg)))
                .andExpect(status().isCreated())
                .andReturn();
        String donorToken = objectMapper.readTree(donorRes.getResponse().getContentAsString()).get("accessToken").asText();

        BookAppointmentRequest appt = new BookAppointmentRequest();
        appt.setHospitalId(hospitalId);
        appt.setAppointmentDate(LocalDate.now().plusDays(3));
        appt.setTimeSlot("10:00-11:00");
        appt.setComponentType(ComponentType.PRBC);

        mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + donorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(appt)))
                .andExpect(status().isCreated());

        // Second active booking must fail with 409 Conflict
        mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + donorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(appt)))
                .andExpect(status().isConflict());

        // 3. Test Quarantine Hold -> Release -> Issue Stock
        CreateInventoryBatchRequest batch = new CreateInventoryBatchRequest();
        batch.setBatchNumber("BCH-FLOW-001");
        batch.setBagCode("BAG-FLOW-001");
        batch.setBloodGroup(BloodGroup.A_POS);
        batch.setComponentType(ComponentType.PRBC);
        batch.setUnitsInitial(3);
        batch.setCollectionDate(LocalDate.now());
        batch.setExpiryDate(LocalDate.now().plusDays(40));

        MvcResult invRes = mockMvc.perform(post("/api/inventory")
                        .header("Authorization", "Bearer " + hospToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(batch)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("QUARANTINE"))
                .andReturn();
        long invId = objectMapper.readTree(invRes.getResponse().getContentAsString()).get("id").asLong();

        // Issuing from QUARANTINE must fail (400 Bad Request)
        StockIssueRequest issue = new StockIssueRequest();
        issue.setUnitsToIssue(1);
        mockMvc.perform(post("/api/inventory/" + invId + "/issue")
                        .header("Authorization", "Bearer " + hospToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(issue)))
                .andExpect(status().isBadRequest());

        // Release from quarantine after serology clearance
        QuarantineReleaseRequest release = new QuarantineReleaseRequest();
        release.setTestingStatus(TestingStatus.PASSED);
        release.setReviewedBy("Dr. Flow Officer");
        mockMvc.perform(patch("/api/inventory/" + invId + "/quarantine")
                        .header("Authorization", "Bearer " + hospToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(release)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        // Now issuing succeeds and leaves 2 units
        mockMvc.perform(post("/api/inventory/" + invId + "/issue")
                        .header("Authorization", "Bearer " + hospToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(issue)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unitsAvailable").value(2));
    }
}
