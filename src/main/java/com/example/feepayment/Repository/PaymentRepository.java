package com.example.feepayment.Repository;

import com.example.feepayment.Entity.Payment;
import com.example.feepayment.Entity.PaymentStatus;
import com.example.feepayment.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByStudent(User student);
    List<Payment> findByStatus(PaymentStatus status);
    Optional<Payment> findByGatewayPaymentId(String gatewayPaymentId);
    List<Payment> findByStudentId(Long studentId);
}
