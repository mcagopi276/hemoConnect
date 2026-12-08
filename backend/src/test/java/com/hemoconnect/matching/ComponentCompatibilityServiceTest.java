package com.hemoconnect.matching;

import com.hemoconnect.entity.BloodCompatibility;
import com.hemoconnect.entity.enums.*;
import com.hemoconnect.exception.BusinessRuleException;
import com.hemoconnect.repository.BloodCompatibilityRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComponentCompatibilityServiceTest {

    @Mock
    private BloodCompatibilityRepository compatibilityRepository;

    @InjectMocks
    private ComponentCompatibilityService service;

    @Test
    void plasmaCompatibility_shouldFollowInverseAboRuleSeparatelyFromPrbc() {
        BloodCompatibility abPlasma = new BloodCompatibility();
        abPlasma.setComponentType(ComponentType.PLASMA);
        abPlasma.setDonorBloodGroup(BloodGroup.AB_POS);
        abPlasma.setRecipientBloodGroup(BloodGroup.O_POS);
        abPlasma.setCompatibilityLevel(CompatibilityLevel.COMPATIBLE);
        abPlasma.setPriorityRank(2);
        abPlasma.setValidationStatus(ValidationStatus.VALIDATED);

        when(compatibilityRepository.findByComponentTypeAndRecipientBloodGroupAndValidationStatusOrderByPriorityRankAsc(
                ComponentType.PLASMA, BloodGroup.O_POS, ValidationStatus.VALIDATED))
                .thenReturn(List.of(abPlasma));

        Map<BloodGroup, BloodCompatibility> rules =
                service.getValidatedRulesForRecipient(ComponentType.PLASMA, BloodGroup.O_POS);

        assertThat(rules).containsKey(BloodGroup.AB_POS);
        assertThat(rules.get(BloodGroup.AB_POS).getComponentType()).isEqualTo(ComponentType.PLASMA);
    }

    @Test
    void getValidatedRulesForRecipient_shouldThrowWhenNoValidatedRulesExist() {
        when(compatibilityRepository.findByComponentTypeAndRecipientBloodGroupAndValidationStatusOrderByPriorityRankAsc(
                ComponentType.WHOLE_BLOOD, BloodGroup.AB_NEG, ValidationStatus.VALIDATED))
                .thenReturn(List.of());

        assertThatThrownBy(() -> service.getValidatedRulesForRecipient(ComponentType.WHOLE_BLOOD, BloodGroup.AB_NEG))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("No validated blood compatibility rules");
    }
}
