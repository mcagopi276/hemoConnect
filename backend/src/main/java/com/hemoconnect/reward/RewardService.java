package com.hemoconnect.reward;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hemoconnect.entity.*;
import com.hemoconnect.entity.enums.NotificationChannel;
import com.hemoconnect.entity.enums.NotificationType;
import com.hemoconnect.entity.enums.RewardTier;
import com.hemoconnect.entity.enums.RewardTransactionType;
import com.hemoconnect.exception.ResourceNotFoundException;
import com.hemoconnect.notification.NotificationService;
import com.hemoconnect.repository.DonorProfileRepository;
import com.hemoconnect.repository.DonorRewardRepository;
import com.hemoconnect.repository.RewardTransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class RewardService {

    private static final Logger log = LoggerFactory.getLogger(RewardService.class);

    private final DonorRewardRepository donorRewardRepository;
    private final RewardTransactionRepository rewardTransactionRepository;
    private final DonorProfileRepository donorProfileRepository;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public RewardService(
            DonorRewardRepository donorRewardRepository,
            RewardTransactionRepository rewardTransactionRepository,
            DonorProfileRepository donorProfileRepository,
            NotificationService notificationService,
            ObjectMapper objectMapper) {
        this.donorRewardRepository = donorRewardRepository;
        this.rewardTransactionRepository = rewardTransactionRepository;
        this.donorProfileRepository = donorProfileRepository;
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void awardForClearedDonation(Donation donation) {
        DonorProfile donor = donation.getDonor();
        DonorReward reward = donorRewardRepository.findByDonorId(donor.getId())
                .orElseGet(() -> {
                    DonorReward nr = new DonorReward();
                    nr.setDonor(donor);
                    nr.setBadgesJson("[]");
                    return donorRewardRepository.save(nr);
                });

        int totalAwarded = 100;
        addTransaction(reward, donation, donation.getCampaign(),
                RewardTransactionType.EARNED_DONATION, 100,
                "Cleared blood donation " + donation.getDonationCode());

        if (donation.getRequest() != null) {
            totalAwarded += 50;
            addTransaction(reward, donation, null,
                    RewardTransactionType.EARNED_EMERGENCY, 50,
                    "Emergency request rapid-response bonus");
        }
        if (donation.getCampaign() != null) {
            totalAwarded += 50;
            addTransaction(reward, donation, donation.getCampaign(),
                    RewardTransactionType.EARNED_CAMPAIGN, 50,
                    "Campaign participation bonus");
        }

        reward.setTotalPoints(reward.getTotalPoints() + totalAwarded);
        reward.setLifetimePoints(reward.getLifetimePoints() + totalAwarded);
        reward.setStreakCount(reward.getStreakCount() + 1);
        reward.setCurrentTier(computeTier(reward.getLifetimePoints()));
        reward.setBadgesJson(updateBadges(reward.getBadgesJson(), donor, donation));
        donorRewardRepository.save(reward);

        notificationService.notifyUser(
                donor.getUser(),
                "Rewards Credited: +" + totalAwarded + " Points!",
                String.format("Thank you for donation %s! You earned %d points (Tier: %s).",
                        donation.getDonationCode(), totalAwarded, reward.getCurrentTier().name()),
                NotificationType.REWARD,
                NotificationChannel.WEBSOCKET,
                "DONOR_REWARD",
                reward.getId()
        );
    }

    @Transactional(readOnly = true)
    public RewardSummaryDto getMyRewards(Long userId) {
        DonorProfile donor = donorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));

        DonorReward reward = donorRewardRepository.findByDonorId(donor.getId())
                .orElseGet(() -> {
                    DonorReward empty = new DonorReward();
                    empty.setDonor(donor);
                    empty.setBadgesJson("[]");
                    return empty;
                });

        RewardSummaryDto dto = new RewardSummaryDto();
        dto.setDonorId(donor.getId());
        dto.setDonorCode(donor.getDonorCode());
        dto.setTotalPoints(reward.getTotalPoints());
        dto.setLifetimePoints(reward.getLifetimePoints());
        dto.setCurrentTier(reward.getCurrentTier());
        dto.setStreakCount(reward.getStreakCount());
        dto.setBadgesJson(reward.getBadgesJson());
        dto.setUpdatedAt(reward.getUpdatedAt());

        if (reward.getId() != null) {
            List<RewardTransactionDto> txs = rewardTransactionRepository
                    .findByDonorRewardIdOrderByCreatedAtDesc(reward.getId(), PageRequest.of(0, 20))
                    .stream()
                    .map(this::toTxDto)
                    .toList();
            dto.setRecentTransactions(txs);
        } else {
            dto.setRecentTransactions(List.of());
        }
        return dto;
    }

    private void addTransaction(
            DonorReward reward, Donation donation, Campaign campaign,
            RewardTransactionType type, int delta, String description) {
        RewardTransaction tx = new RewardTransaction();
        tx.setDonorReward(reward);
        tx.setDonation(donation);
        tx.setCampaign(campaign);
        tx.setTransactionType(type);
        tx.setPointsDelta(delta);
        tx.setDescription(description);
        rewardTransactionRepository.save(tx);
    }

    private RewardTier computeTier(int lifetimePoints) {
        if (lifetimePoints >= 1000) return RewardTier.LIFESAVER_ELITE;
        if (lifetimePoints >= 600) return RewardTier.PLATINUM;
        if (lifetimePoints >= 400) return RewardTier.GOLD;
        if (lifetimePoints >= 200) return RewardTier.SILVER;
        return RewardTier.BRONZE;
    }

    private String updateBadges(String existingJson, DonorProfile donor, Donation donation) {
        try {
            List<Map<String, String>> badges = existingJson != null && !existingJson.isBlank()
                    ? objectMapper.readValue(existingJson, new TypeReference<>() {})
                    : new ArrayList<>();

            String today = LocalDate.now().toString();
            addBadgeIfAbsent(badges, "FIRST_DROP", "First Drop", today);
            if (donation.getRequest() != null) {
                addBadgeIfAbsent(badges, "EMERGENCY_RESPONDER", "Emergency Lifesaver", today);
            }
            if (donation.getCampaign() != null) {
                addBadgeIfAbsent(badges, "CAMPAIGN_HERO", "Campaign Hero", today);
            }
            if (donor.getTotalDonations() >= 5) {
                addBadgeIfAbsent(badges, "FIVE_TIMES_HERO", "5x Donor Champion", today);
            }
            return objectMapper.writeValueAsString(badges);
        } catch (Exception ex) {
            log.warn("Failed updating badges JSON: {}", ex.getMessage());
            return existingJson != null ? existingJson : "[]";
        }
    }

    private void addBadgeIfAbsent(List<Map<String, String>> badges, String code, String name, String date) {
        boolean exists = badges.stream().anyMatch(b -> code.equals(b.get("code")));
        if (!exists) {
            badges.add(Map.of("code", code, "name", name, "earnedAt", date));
        }
    }

    private RewardTransactionDto toTxDto(RewardTransaction tx) {
        RewardTransactionDto dto = new RewardTransactionDto();
        dto.setId(tx.getId());
        dto.setTransactionType(tx.getTransactionType());
        dto.setPointsDelta(tx.getPointsDelta());
        dto.setDescription(tx.getDescription());
        dto.setCreatedAt(tx.getCreatedAt());
        return dto;
    }
}
