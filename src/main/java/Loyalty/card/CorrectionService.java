package Loyalty.card;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class CorrectionService {

    private final PurchaseRepository purchaseRepository;
    private final StampEntryRepository stampEntryRepository;
    private final LoyaltyCardRepository cardRepository;
    private final RewardRepository rewardRepository;
    private final AuditEventRepository auditEventRepository;

    public CorrectionService(PurchaseRepository purchaseRepository,
                             StampEntryRepository stampEntryRepository,
                             LoyaltyCardRepository cardRepository,
                             RewardRepository rewardRepository,
                             AuditEventRepository auditEventRepository) {
        this.purchaseRepository = purchaseRepository;
        this.stampEntryRepository = stampEntryRepository;
        this.cardRepository = cardRepository;
        this.rewardRepository = rewardRepository;
        this.auditEventRepository = auditEventRepository;
    }

    @Transactional
    public Purchase reverseLatestPurchase(Long customerId, String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("A reason is required.");
        }
        String cleanReason = reason.trim();

        Purchase target = null;
        List<StampEntry> entries = List.of();
        for (Purchase p : purchaseRepository.findByCustomerIdOrderByIdDesc(customerId)) {
            List<StampEntry> found = stampEntryRepository.findByPurchaseId(p.getId());
            boolean alreadyReversed = found.stream().anyMatch(e -> e.getQuantityChange() < 0);
            if (!alreadyReversed) {
                target = p;
                entries = found;
                break;
            }
        }
        if (target == null) {
            throw new IllegalArgumentException("There is no purchase to reverse.");
        }

        List<StampEntry> original = entries.stream()
                .filter(e -> e.getQuantityChange() > 0)
                .sorted(Comparator.comparing(StampEntry::getCardId))
                .toList();

        for (StampEntry e : original) {
            LoyaltyCard card = cardRepository.findById(e.getCardId()).orElseThrow();
            if (card.getStatus() == CardStatus.COMPLETED) {
                Optional<Reward> reward = rewardRepository.findByCompletedCardId(card.getId());
                if (reward.isPresent() && reward.get().getStatus() == RewardStatus.REDEEMED) {
                    throw new IllegalArgumentException(
                            "Cannot reverse bill " + target.getBillReference()
                                    + ": the reward it earned was already redeemed.");
                }
            }
        }

        Long lowestCardId = original.get(0).getCardId();

        for (StampEntry e : original) {
            LoyaltyCard card = cardRepository.findById(e.getCardId()).orElseThrow();
            int newCount = card.getStampCount() - e.getQuantityChange();

            if (card.getStatus() == CardStatus.COMPLETED) {
                rewardRepository.findByCompletedCardId(card.getId())
                        .ifPresent(rewardRepository::delete);
                card.setStatus(CardStatus.ACTIVE);
                card.setCompletionTime(null);
            }

            card.setStampCount(newCount);
            if (newCount == 0) {
                card.setStartTime(null);
                card.setExpiryTime(null);
                if (!card.getId().equals(lowestCardId)) {
                    card.setStatus(CardStatus.EXPIRED);
                }
            }
            cardRepository.save(card);

            StampEntry reversal = new StampEntry(card.getId(), target.getId(), -e.getQuantityChange());
            reversal.markAsCorrection(e.getId(), cleanReason);
            stampEntryRepository.save(reversal);
        }

        auditEventRepository.save(new AuditEvent(
                "PURCHASE_REVERSED", customerId, target.getId(),
                "Bill " + target.getBillReference() + ": " + cleanReason));
        return target;
    }
}