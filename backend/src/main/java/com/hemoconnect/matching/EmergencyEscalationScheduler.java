package com.hemoconnect.matching;

import com.hemoconnect.entity.BloodRequest;
import com.hemoconnect.entity.DonorMatch;
import com.hemoconnect.entity.enums.MatchStatus;
import com.hemoconnect.entity.enums.RequestStatus;
import com.hemoconnect.entity.enums.UrgencyLevel;
import com.hemoconnect.event.EmergencyAlertTriggeredEvent;
import com.hemoconnect.repository.BloodRequestRepository;
import com.hemoconnect.repository.DonorMatchRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Periodically checks active CRITICAL/URGENT requests that have not yet received
 * sufficient donor acceptances and automatically expands their search radius.
 */
@Component
public class EmergencyEscalationScheduler {

    private static final Logger log = LoggerFactory.getLogger(EmergencyEscalationScheduler.class);

    private final BloodRequestRepository bloodRequestRepository;
    private final DonorMatchRepository donorMatchRepository;
    private final DonorMatchingService donorMatchingService;
    private final ApplicationEventPublisher eventPublisher;

    public EmergencyEscalationScheduler(
            BloodRequestRepository bloodRequestRepository,
            DonorMatchRepository donorMatchRepository,
            DonorMatchingService donorMatchingService,
            ApplicationEventPublisher eventPublisher) {
        this.bloodRequestRepository = bloodRequestRepository;
        this.donorMatchRepository = donorMatchRepository;
        this.donorMatchingService = donorMatchingService;
        this.eventPublisher = eventPublisher;
    }

    @Scheduled(fixedDelay = 300000)
    @Transactional
    public void escalateUnansweredEmergencies() {
        LocalDateTime now = LocalDateTime.now();
        List<BloodRequest> overdue = bloodRequestRepository.findByStatusInAndResponseDeadlineBefore(
                List.of(RequestStatus.OPEN, RequestStatus.MATCHING),
                now
        );

        for (BloodRequest req : overdue) {
            if (req.getUrgencyLevel() == UrgencyLevel.NORMAL) {
                continue;
            }
            long accepted = donorMatchRepository.countByRequestIdAndMatchStatus(req.getId(), MatchStatus.ACCEPTED);
            if (accepted >= req.getUnitsRequired()) {
                continue;
            }
            if (req.getSearchRadiusKm() < 50) {
                int newRadius = req.getSearchRadiusKm() < 10 ? 10 : (req.getSearchRadiusKm() < 25 ? 25 : 50);
                req.setSearchRadiusKm(newRadius);
                req.setEscalationLevel(req.getEscalationLevel() + 1);
                req.setEscalatedAt(now);
                req.setResponseDeadline(now.plusHours(2));
                bloodRequestRepository.save(req);

                List<DonorMatch> newMatches = donorMatchingService.generateMatchesForRequest(req);
                eventPublisher.publishEvent(new EmergencyAlertTriggeredEvent(req, newMatches, req.getEscalationLevel(), newRadius));
                log.info("Auto-escalated emergency request {} to {} km (new matches: {})",
                        req.getRequestCode(), newRadius, newMatches.size());
            }
        }
    }
}
