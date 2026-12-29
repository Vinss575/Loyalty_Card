package Loyalty.card;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "purchase")
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "bill_reference", nullable = false, unique = true, length = 50)
    private String billReference;

    @Column(name = "qualifying_quantity", nullable = false)
    private int qualifyingQuantity;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Purchase() {
    }

    public Purchase(Long customerId, String billReference, int qualifyingQuantity) {
        this.customerId = customerId;
        this.billReference = billReference;
        this.qualifyingQuantity = qualifyingQuantity;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public String getBillReference() { return billReference; }
    public int getQualifyingQuantity() { return qualifyingQuantity; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}