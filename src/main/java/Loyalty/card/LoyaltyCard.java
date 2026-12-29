package Loyalty.card;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "loyalty_card")
public class LoyaltyCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "cycle_number", nullable = false)
    private int cycleNumber;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private CardStatus status;

    @Column(name = "stamp_count", nullable = false)
    private int stampCount;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "expiry_time")
    private LocalDateTime expiryTime;

    @Column(name = "completion_time")
    private LocalDateTime completionTime;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected LoyaltyCard() {
    }

    public LoyaltyCard(Long customerId, int cycleNumber) {
        this.customerId = customerId;
        this.cycleNumber = cycleNumber;
        this.status = CardStatus.ACTIVE;
        this.stampCount = 0;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public int getCycleNumber() { return cycleNumber; }
    public CardStatus getStatus() { return status; }
    public int getStampCount() { return stampCount; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getExpiryTime() { return expiryTime; }
    public LocalDateTime getCompletionTime() { return completionTime; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setStatus(CardStatus status) { this.status = status; }
    public void setStampCount(int stampCount) { this.stampCount = stampCount; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public void setExpiryTime(LocalDateTime expiryTime) { this.expiryTime = expiryTime; }
    public void setCompletionTime(LocalDateTime completionTime) { this.completionTime = completionTime; }
}