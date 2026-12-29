package Loyalty.card;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RewardRepository extends JpaRepository<Reward, Long> {

    List<Reward> findByCustomerIdOrderByEarnedAtDesc(Long customerId);

    Optional<Reward> findByCompletedCardId(Long completedCardId);
}