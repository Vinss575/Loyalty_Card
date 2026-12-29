package Loyalty.card;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface LoyaltyCardRepository extends JpaRepository<LoyaltyCard, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<LoyaltyCard> findByCustomerIdAndStatus(Long customerId, CardStatus status);

    Optional<LoyaltyCard> findTopByCustomerIdOrderByCycleNumberDesc(Long customerId);
    java.util.List<LoyaltyCard> findByCustomerIdOrderByCycleNumberDesc(Long customerId);
}