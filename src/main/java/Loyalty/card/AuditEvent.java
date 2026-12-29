package Loyalty.card;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_event")
public class AuditEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String action;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "purchase_id")
    private Long purchaseId;

    @Column(nullable = false, length = 255)
    private String reason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected AuditEvent() {
    }

    public AuditEvent(String action, Long customerId, Long purchaseId, String reason) {
        this.action = action;
        this.customerId = customerId;
        this.purchaseId = purchaseId;
        this.reason = reason;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public String getAction() { return action; }
    public Long getCustomerId() { return customerId; }
    public Long getPurchaseId() { return purchaseId; }
    public String getReason() { return reason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}