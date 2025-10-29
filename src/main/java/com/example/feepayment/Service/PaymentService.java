package com.example.feepayment.Service;

import com.example.feepayment.Entity.Payment;
import java.util.List;

public interface PaymentService {
    Payment savePayment(Payment payment);
    Payment getPaymentById(Long id);
    List<Payment> getPaymentsByUser(Long userId);
    List<Payment> getAllPayments();
}
