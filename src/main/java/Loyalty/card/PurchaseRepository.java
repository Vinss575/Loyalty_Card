package Loyalty.card;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    boolean existsByBillReference(String billReference);

    List<Purchase> findByCustomerIdOrderByIdDesc(Long customerId);
}