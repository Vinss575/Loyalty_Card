package Loyalty.card;

import Loyalty.customer.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public  class StampService {

    public static final int STAMPS_PER_CARD = 9;
    public static final int EARNING_DAYS = 45;

    private final CustomerRepository customerRepository;
    private final LoyaltyCardRepository cardRepository;
    private final PurchaseRepository purchaseRepository;
    private final StampEntryRepository stampEntryRepository;
    private final RewardRepository rewardRepository;

    public StampService(CustomerRepository customerRepository,
                        LoyaltyCardRepository cardRepository,
                        PurchaseRepository purchaseRepository,
                        StampEntryRepository stampEntryRepository,
                        RewardRepository rewardRepository) {
        this.customerRepository = customerRepository;
        this.cardRepository = cardRepository;
        this.purchaseRepository = purchaseRepository;
        this.stampEntryRepository = stampEntryRepository;
        this.rewardRepository = rewardRepository;
    }

    @Transactional
    public Purchase recordPurchase(Long customerId, String billReference, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        if (!customerRepository.existsById(customerId)) {
            throw new IllegalArgumentException("Customer not found");
        }
        if (purchaseRepository.existsByBillReference(billReference)) {
            throw new IllegalArgumentException("Bill already recorded: " + billReference);
        }

        LocalDateTime now = LocalDateTime.now();
        Purchase purchase = purchaseRepository.save(new Purchase(customerId, billReference, quantity));

        int remaining = quantity;
        while (remaining > 0) {
            LoyaltyCard card = cardRepository
                    .findByCustomerIdAndStatus(customerId, CardStatus.ACTIVE)
                    .orElseGet(() -> cardRepository.save(
                            new LoyaltyCard(customerId, nextCycleNumber(customerId))));

            if (card.getStampCount() > 0 && card.getExpiryTime() != null
                    && now.isAfter(card.getExpiryTime())) {
                card.setStatus(CardStatus.EXPIRED);
                cardRepository.save(card);
                continue;
            }

            if (card.getStampCount() == 0) {
                card.setStartTime(now);
                card.setExpiryTime(now.plusDays(EARNING_DAYS));
            }

            int space = STAMPS_PER_CARD - card.getStampCount();
            int added = Math.min(space, remaining);
            card.setStampCount(card.getStampCount() + added);
            stampEntryRepository.save(new StampEntry(card.getId(), purchase.getId(), added));
            remaining -= added;

            if (card.getStampCount() == STAMPS_PER_CARD) {
                card.setStatus(CardStatus.COMPLETED);
                card.setCompletionTime(now);
                cardRepository.save(card);
                rewardRepository.save(new Reward(customerId, card.getId()));
            } else {
                cardRepository.save(card);
            }
        }
        return purchase;
    }

    private int nextCycleNumber(Long customerId) {
        return cardRepository.findTopByCustomerIdOrderByCycleNumberDesc(customerId)
                .map(c -> c.getCycleNumber() + 1)
                .orElse(1);
    }
}