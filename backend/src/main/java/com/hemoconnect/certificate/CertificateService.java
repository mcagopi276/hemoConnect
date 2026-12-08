package com.hemoconnect.certificate;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.entity.Certificate;
import com.hemoconnect.entity.Donation;
import com.hemoconnect.entity.DonorProfile;
import com.hemoconnect.exception.ResourceNotFoundException;
import com.hemoconnect.repository.CertificateRepository;
import com.hemoconnect.repository.DonorProfileRepository;
import com.hemoconnect.service.QrCodeService;
import com.hemoconnect.util.CodeGeneratorUtil;
import com.hemoconnect.util.HashUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final DonorProfileRepository donorProfileRepository;
    private final QrCodeService qrCodeService;

    public CertificateService(
            CertificateRepository certificateRepository,
            DonorProfileRepository donorProfileRepository,
            QrCodeService qrCodeService) {
        this.certificateRepository = certificateRepository;
        this.donorProfileRepository = donorProfileRepository;
        this.qrCodeService = qrCodeService;
    }

    @Transactional
    public CertificateDto issueCertificateForDonation(Donation donation) {
        return certificateRepository.findByDonationId(donation.getId())
                .map(c -> toDto(c, true))
                .orElseGet(() -> {
                    String certNo = CodeGeneratorUtil.generateCode("HC-CERT");
                    String rawSeed = certNo + "|" + donation.getDonationCode() + "|"
                            + donation.getDonor().getDonorCode() + "|" + System.nanoTime();
                    String hash = HashUtil.sha256Hex(rawSeed);

                    Certificate cert = new Certificate();
                    cert.setCertificateNumber(certNo);
                    cert.setDonation(donation);
                    cert.setDonor(donation.getDonor());
                    cert.setHospital(donation.getHospital());
                    cert.setVerificationHash(hash);
                    cert.setIssuedAt(LocalDateTime.now());
                    cert.setIssuedBy(donation.getScreeningClearedBy());
                    return toDto(certificateRepository.save(cert), true);
                });
    }

    @Transactional(readOnly = true)
    public PagedResponse<CertificateDto> getMyCertificates(Long userId, Pageable pageable) {
        DonorProfile donor = donorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));
        Page<Certificate> page = certificateRepository.findByDonorIdOrderByIssuedAtDesc(donor.getId(), pageable);
        return PagedResponse.from(page.map(c -> toDto(c, true)));
    }

    @Transactional(readOnly = true)
    public CertificateDto verifyCertificate(String verificationHash) {
        Certificate cert = certificateRepository.findByVerificationHash(verificationHash.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Certificate verification hash not found"));
        return toDto(cert, false);
    }

    private CertificateDto toDto(Certificate cert, boolean includeQr) {
        CertificateDto dto = new CertificateDto();
        dto.setId(cert.getId());
        dto.setCertificateNumber(cert.getCertificateNumber());
        dto.setVerificationHash(cert.getVerificationHash());
        dto.setDonorCode(cert.getDonor().getDonorCode());
        dto.setDonorName(cert.getDonor().getUser().getFullName());
        dto.setBloodGroup(cert.getDonation().getBloodGroup());
        dto.setComponentType(cert.getDonation().getComponentType());
        dto.setHospitalName(cert.getHospital().getHospitalName());
        dto.setDonationDate(cert.getDonation().getDonationDate());
        dto.setIssuedAt(cert.getIssuedAt());
        dto.setIssuedBy(cert.getIssuedBy());
        dto.setRevoked(cert.isRevoked());
        dto.setRevokedReason(cert.getRevokedReason());
        if (includeQr) {
            String qrPayload = "HEMOCONNECT|CERT|" + cert.getCertificateNumber() + "|" + cert.getVerificationHash();
            dto.setQrImageBase64DataUrl(qrCodeService.generateQrDataUrl(qrPayload, 220, 220));
        }
        return dto;
    }
}
