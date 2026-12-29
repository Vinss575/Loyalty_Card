package Loyalty.card;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "reward")
public class Reward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "completed_card_id", nullable = false, unique = true)
    private Long completedCardId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private RewardStatus status;

    @Column(name = "earned_at", nullable = false)
    private LocalDateTime earnedAt;

    @Column(name = "redeemed_at")
    private LocalDateTime redeemedAt;

    protected Reward() {
    }

    public Reward(Long customerId, Long completedCardId) {
        this.customerId = customerId;
        this.completedCardId = completedCardId;
        this.status = RewardStatus.AVAILABLE;
        this.earnedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public Long getCompletedCardId() { return completedCardId; }
    public RewardStatus getStatus() { return status; }
    public LocalDateTime getEarnedAt() { return earnedAt; }
    public LocalDateTime getRedeemedAt() { return redeemedAt; }

    public void redeem() {
        this.status = RewardStatus.REDEEMED;
        this.redeemedAt = LocalDateTime.now();
    }
}