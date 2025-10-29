package com.example.feepayment.Repository;
import com.example.feepayment.Entity.Payment;
import com.example.feepayment.Entity.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    Optional<Receipt> findByPayment(Payment payment);
    Optional<Receipt> findByReceiptNumber(String receiptNumber);

}
