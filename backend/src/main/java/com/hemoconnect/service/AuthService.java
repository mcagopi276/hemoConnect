package com.hemoconnect.service;

import com.hemoconnect.config.AppProperties;
import com.hemoconnect.dto.auth.AuthResponse;
import com.hemoconnect.dto.auth.DonorRegisterRequest;
import com.hemoconnect.dto.auth.HospitalRegisterRequest;
import com.hemoconnect.dto.auth.LoginRequest;
import com.hemoconnect.entity.DonorProfile;
import com.hemoconnect.entity.DonorReward;
import com.hemoconnect.entity.HospitalProfile;
import com.hemoconnect.entity.User;
import com.hemoconnect.entity.enums.*;
import com.hemoconnect.exception.BusinessRuleException;
import com.hemoconnect.exception.DuplicateResourceException;
import com.hemoconnect.exception.ResourceNotFoundException;
import com.hemoconnect.repository.DonorProfileRepository;
import com.hemoconnect.repository.DonorRewardRepository;
import com.hemoconnect.repository.HospitalProfileRepository;
import com.hemoconnect.repository.UserRepository;
import com.hemoconnect.security.CustomUserPrincipal;
import com.hemoconnect.security.JwtTokenProvider;
import com.hemoconnect.util.CodeGeneratorUtil;
import com.hemoconnect.util.GeoMaskingUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.Map;

@Service
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 15;

    private final UserRepository userRepository;
    private final DonorProfileRepository donorProfileRepository;
    private final HospitalProfileRepository hospitalProfileRepository;
    private final DonorRewardRepository donorRewardRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AppProperties appProperties;
    private final LoginHistoryService loginHistoryService;
    private final AuditLogService auditLogService;

    public AuthService(
            UserRepository userRepository,
            DonorProfileRepository donorProfileRepository,
            HospitalProfileRepository hospitalProfileRepository,
            DonorRewardRepository donorRewardRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            AppProperties appProperties,
            LoginHistoryService loginHistoryService,
            AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.donorProfileRepository = donorProfileRepository;
        this.hospitalProfileRepository = hospitalProfileRepository;
        this.donorRewardRepository = donorRewardRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.appProperties = appProperties;
        this.loginHistoryService = loginHistoryService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public AuthResponse registerDonor(DonorRegisterRequest req, HttpServletRequest httpRequest) {
        validateUniqueEmailAndPhone(req.getEmail(), req.getPhone());

        int age = Period.between(req.getDateOfBirth(), LocalDate.now()).getYears();
        if (age < 18 || age > 65) {
            throw new BusinessRuleException("Donor age must be between 18 and 65 years for initial prototype registration.");
        }

        User user = new User();
        user.setEmail(req.getEmail().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setFullName(req.getFullName().trim());
        user.setPhone(req.getPhone().trim());
        user.setRole(UserRole.DONOR);
        user.setPreferredLanguage(req.getPreferredLanguage() != null ? req.getPreferredLanguage() : LanguageCode.en);
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setEmailVerified(true);
        user = userRepository.save(user);

        int gapDays = appProperties.getMatching().getDefaultDonationGapDays();
        DonorProfile profile = new DonorProfile();
        profile.setUser(user);
        profile.setDonorCode(CodeGeneratorUtil.generateCode("HC-DNR"));
        profile.setBloodGroup(req.getBloodGroup());
        profile.setDateOfBirth(req.getDateOfBirth());
        profile.setGender(req.getGender());
        profile.setWeightKg(req.getWeightKg());
        profile.setAddressLine(req.getAddressLine() != null ? req.getAddressLine().trim() : null);
        profile.setCity(req.getCity().trim());
        profile.setState(req.getState().trim());
        profile.setPostalCode(req.getPostalCode().trim());
        profile.setLatitude(req.getLatitude());
        profile.setLongitude(req.getLongitude());
        profile.setApproxLatitude(GeoMaskingUtil.maskCoordinate(req.getLatitude()));
        profile.setApproxLongitude(GeoMaskingUtil.maskCoordinate(req.getLongitude()));
        profile.setConfiguredGapDays(gapDays);
        profile.setQrToken(CodeGeneratorUtil.generateQrToken());
        profile.setLastDonationDate(req.getLastDonationDate());

        if (req.getLastDonationDate() != null) {
            LocalDate nextEligible = req.getLastDonationDate().plusDays(gapDays);
            profile.setNextEligibleDate(nextEligible);
            if (nextEligible.isAfter(LocalDate.now())) {
                profile.setScreeningStatus(ScreeningStatus.TEMPORARILY_DEFERRED);
                profile.setDeferralReason("Initial " + gapDays + "-day prototype donation gap not yet completed");
                profile.setDeferralUntilDate(nextEligible);
            } else {
                profile.setScreeningStatus(ScreeningStatus.PROTOTYPE_ELIGIBLE);
            }
        } else {
            profile.setScreeningStatus(ScreeningStatus.PROTOTYPE_ELIGIBLE);
        }
        profile = donorProfileRepository.save(profile);

        DonorReward reward = new DonorReward();
        reward.setDonor(profile);
        reward.setBadgesJson("[]");
        donorRewardRepository.save(reward);

        auditLogService.logEvent(
                user, "DONOR_REGISTERED", "DONOR_PROFILE", profile.getId(),
                Map.of("donorCode", profile.getDonorCode(), "bloodGroup", profile.getBloodGroup().name()),
                AuditSeverity.INFO, httpRequest
        );

        return buildAuthResponse(user, profile.getId(), null, null);
    }

    @Transactional
    public AuthResponse registerHospital(HospitalRegisterRequest req, HttpServletRequest httpRequest) {
        validateUniqueEmailAndPhone(req.getEmail(), req.getPhone());
        if (hospitalProfileRepository.existsByRegistrationNumber(req.getRegistrationNumber().trim())) {
            throw new DuplicateResourceException("A hospital with this registration/license number already exists");
        }

        User user = new User();
        user.setEmail(req.getEmail().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setFullName(req.getFullName().trim());
        user.setPhone(req.getPhone().trim());
        user.setRole(UserRole.HOSPITAL);
        user.setPreferredLanguage(req.getPreferredLanguage() != null ? req.getPreferredLanguage() : LanguageCode.en);
        user.setAccountStatus(AccountStatus.PENDING_VERIFICATION);
        user.setEmailVerified(true);
        user = userRepository.save(user);

        HospitalProfile hospital = new HospitalProfile();
        hospital.setUser(user);
        hospital.setHospitalCode(CodeGeneratorUtil.generateCode("HC-HSP"));
        hospital.setHospitalName(req.getHospitalName().trim());
        hospital.setRegistrationNumber(req.getRegistrationNumber().trim());
        hospital.setHospitalType(req.getHospitalType());
        hospital.setHasBloodBank(req.isHasBloodBank());
        hospital.setContactPersonName(req.getFullName().trim());
        hospital.setEmergencyPhone(req.getEmergencyPhone().trim());
        hospital.setAddressLine(req.getAddressLine().trim());
        hospital.setCity(req.getCity().trim());
        hospital.setState(req.getState().trim());
        hospital.setPostalCode(req.getPostalCode().trim());
        hospital.setLatitude(req.getLatitude());
        hospital.setLongitude(req.getLongitude());
        hospital.setLowStockThresholdUnits(req.getLowStockThresholdUnits());
        hospital.setVerificationStatus(VerificationStatus.PENDING);
        hospital = hospitalProfileRepository.save(hospital);

        auditLogService.logEvent(
                user, "HOSPITAL_REGISTERED", "HOSPITAL_PROFILE", hospital.getId(),
                Map.of("hospitalCode", hospital.getHospitalCode(), "registrationNumber", hospital.getRegistrationNumber()),
                AuditSeverity.INFO, httpRequest
        );

        return buildAuthResponse(user, null, hospital.getId(), hospital.getVerificationStatus());
    }

    @Transactional(noRollbackFor = {BadCredentialsException.class, DisabledException.class, LockedException.class})
    public AuthResponse login(LoginRequest req, HttpServletRequest httpRequest) {
        String email = req.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(email).orElse(null);

        if (user == null) {
            loginHistoryService.recordAttempt(null, email, LoginStatus.FAILED_BAD_CREDENTIALS, httpRequest);
            throw new BadCredentialsException("Invalid email or password");
        }

        if (user.getAccountStatus() == AccountStatus.SUSPENDED || user.getAccountStatus() == AccountStatus.DEACTIVATED) {
            loginHistoryService.recordAttempt(user, email, LoginStatus.FAILED_INACTIVE, httpRequest);
            throw new DisabledException("Account is " + user.getAccountStatus().name().toLowerCase());
        }

        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
            loginHistoryService.recordAttempt(user, email, LoginStatus.FAILED_LOCKED, httpRequest);
            throw new LockedException("Account temporarily locked due to multiple failed login attempts. Try again later.");
        }

        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                user.setLockedUntil(LocalDateTime.now().plusMinutes(LOCK_DURATION_MINUTES));
            }
            userRepository.save(user);
            loginHistoryService.recordAttempt(user, email, LoginStatus.FAILED_BAD_CREDENTIALS, httpRequest);
            throw new BadCredentialsException("Invalid email or password");
        }

        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        loginHistoryService.recordAttempt(user, email, LoginStatus.SUCCESS, httpRequest);

        Long donorProfileId = null;
        Long hospitalProfileId = null;
        VerificationStatus verificationStatus = null;

        if (user.getRole() == UserRole.DONOR) {
            donorProfileId = donorProfileRepository.findByUserId(user.getId()).map(DonorProfile::getId).orElse(null);
        } else if (user.getRole() == UserRole.HOSPITAL) {
            HospitalProfile hp = hospitalProfileRepository.findByUserId(user.getId()).orElse(null);
            if (hp != null) {
                hospitalProfileId = hp.getId();
                verificationStatus = hp.getVerificationStatus();
            }
        }

        return buildAuthResponse(user, donorProfileId, hospitalProfileId, verificationStatus);
    }

    @Transactional(readOnly = true)
    public AuthResponse getCurrentUser(CustomUserPrincipal principal) {
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Long donorId = donorProfileRepository.findByUserId(user.getId()).map(DonorProfile::getId).orElse(null);
        HospitalProfile hp = hospitalProfileRepository.findByUserId(user.getId()).orElse(null);

        AuthResponse response = new AuthResponse();
        response.setUserId(user.getId());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setRole(user.getRole());
        response.setPreferredLanguage(user.getPreferredLanguage());
        response.setAccountStatus(user.getAccountStatus());
        response.setDonorProfileId(donorId);
        if (hp != null) {
            response.setHospitalProfileId(hp.getId());
            response.setHospitalVerificationStatus(hp.getVerificationStatus());
        }
        return response;
    }

    private void validateUniqueEmailAndPhone(String email, String phone) {
        if (userRepository.existsByEmailIgnoreCase(email.trim())) {
            throw new DuplicateResourceException("An account with this email already exists");
        }
        if (userRepository.existsByPhone(phone.trim())) {
            throw new DuplicateResourceException("An account with this phone number already exists");
        }
    }

    private AuthResponse buildAuthResponse(User user, Long donorId, Long hospitalId, VerificationStatus verificationStatus) {
        CustomUserPrincipal principal = new CustomUserPrincipal(user);
        String jwt = jwtTokenProvider.generateToken(principal);

        AuthResponse response = new AuthResponse();
        response.setAccessToken(jwt);
        response.setExpiresInMs(jwtTokenProvider.getExpirationMs());
        response.setUserId(user.getId());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setRole(user.getRole());
        response.setPreferredLanguage(user.getPreferredLanguage());
        response.setAccountStatus(user.getAccountStatus());
        response.setDonorProfileId(donorId);
        response.setHospitalProfileId(hospitalId);
        response.setHospitalVerificationStatus(verificationStatus);
        return response;
    }
}
