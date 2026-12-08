package com.hemoconnect.matching;

import com.hemoconnect.dto.request.BloodCompatibilityRuleDto;
import com.hemoconnect.entity.BloodCompatibility;
import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ComponentType;
import com.hemoconnect.entity.enums.ValidationStatus;
import com.hemoconnect.exception.BusinessRuleException;
import com.hemoconnect.exception.ResourceNotFoundException;
import com.hemoconnect.repository.BloodCompatibilityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Manages component-specific blood transfusion compatibility rules.
 * Red-cell (PRBC), Whole Blood, Plasma, Platelets, and Cryoprecipitate rules
 * are handled strictly separately and must carry VALIDATED status.
 */
@Service
public class ComponentCompatibilityService {

    private final BloodCompatibilityRepository compatibilityRepository;

    public ComponentCompatibilityService(BloodCompatibilityRepository compatibilityRepository) {
        this.compatibilityRepository = compatibilityRepository;
    }

    @Transactional(readOnly = true)
    public Map<BloodGroup, BloodCompatibility> getValidatedRulesForRecipient(
            ComponentType componentType,
            BloodGroup recipientBloodGroup) {
        List<BloodCompatibility> rules = compatibilityRepository
                .findByComponentTypeAndRecipientBloodGroupAndValidationStatusOrderByPriorityRankAsc(
                        componentType, recipientBloodGroup, ValidationStatus.VALIDATED);

        if (rules.isEmpty()) {
            throw new BusinessRuleException("No validated blood compatibility rules found for component "
                    + componentType + " and recipient group " + recipientBloodGroup);
        }

        return rules.stream().collect(Collectors.toMap(
                BloodCompatibility::getDonorBloodGroup,
                Function.identity(),
                (a, b) -> a.getPriorityRank() <= b.getPriorityRank() ? a : b
        ));
    }

    @Transactional(readOnly = true)
    public List<BloodCompatibilityRuleDto> getRulesByComponent(ComponentType componentType) {
        return compatibilityRepository.findByComponentTypeOrderByPriorityRankAsc(componentType)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public BloodCompatibilityRuleDto validateRule(Long ruleId, String validatorName, String credential, ValidationStatus status) {
        BloodCompatibility rule = compatibilityRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("Compatibility rule not found"));
        rule.setValidationStatus(status);
        rule.setValidatedByName(validatorName);
        rule.setValidatedByCredential(credential);
        rule.setValidatedAt(LocalDateTime.now());
        return toDto(compatibilityRepository.save(rule));
    }

    private BloodCompatibilityRuleDto toDto(BloodCompatibility entity) {
        BloodCompatibilityRuleDto dto = new BloodCompatibilityRuleDto();
        dto.setId(entity.getId());
        dto.setComponentType(entity.getComponentType());
        dto.setDonorBloodGroup(entity.getDonorBloodGroup());
        dto.setRecipientBloodGroup(entity.getRecipientBloodGroup());
        dto.setCompatibilityLevel(entity.getCompatibilityLevel());
        dto.setPriorityRank(entity.getPriorityRank());
        dto.setRequiresMedicalReview(entity.isRequiresMedicalReview());
        dto.setValidationStatus(entity.getValidationStatus());
        dto.setValidatedByName(entity.getValidatedByName());
        dto.setValidatedByCredential(entity.getValidatedByCredential());
        dto.setValidatedAt(entity.getValidatedAt());
        dto.setGuidelineReference(entity.getGuidelineReference());
        dto.setClinicalNotes(entity.getClinicalNotes());
        return dto;
    }
}
