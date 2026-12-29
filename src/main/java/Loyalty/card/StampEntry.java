package Loyalty.card;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "stamp_entry")
public class StampEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "card_id", nullable = false)
    private Long cardId;

    @Column(name = "purchase_id", nullable = false)
    private Long purchaseId;

    @Column(name = "quantity_change", nullable = false)
    private int quantityChange;

    @Column(name = "reverses_entry_id")
    private Long reversesEntryId;

    @Column(name = "correction_reason", length = 255)
    private String correctionReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected StampEntry() {
    }

    public StampEntry(Long cardId, Long purchaseId, int quantityChange) {
        this.cardId = cardId;
        this.purchaseId = purchaseId;
        this.quantityChange = quantityChange;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public Long getCardId() { return cardId; }
    public Long getPurchaseId() { return purchaseId; }
    public int getQuantityChange() { return quantityChange; }
    public Long getReversesEntryId() { return reversesEntryId; }
    public String getCorrectionReason() { return correctionReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void markAsCorrection(Long reversesEntryId, String reason) {
        this.reversesEntryId = reversesEntryId;
        this.correctionReason = reason;
    }
}