package com.example.feepayment.Service;

import com.example.feepayment.Entity.Payment;
import com.example.feepayment.Entity.Receipt;
import com.example.feepayment.Repository.PaymentRepository;
import com.example.feepayment.Repository.ReceiptRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReceiptServiceImpl implements ReceiptService {

    private final ReceiptRepository receiptRepository;
    private final PaymentRepository paymentRepository;

    public ReceiptServiceImpl(ReceiptRepository receiptRepository, PaymentRepository paymentRepository) {
        this.receiptRepository = receiptRepository;
        this.paymentRepository = paymentRepository;
    }

    @Override
    public Receipt generateReceipt(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId).orElse(null);
        if (payment == null) return null;

        Receipt receipt = new Receipt();
        receipt.setPayment(payment);
        receipt.setReceiptNumber("REC" + System.currentTimeMillis());
        receipt.setGeneratedAt(LocalDateTime.now());
        // Note: totalAmount is handled by the Payment association
        return receiptRepository.save(receipt);
    }

    @Override
    public Receipt getReceiptById(Long id) {
        return receiptRepository.findById(id).orElse(null);
    }

    @Override
    public List<Receipt> getAllReceipts() {
        return receiptRepository.findAll();
    }
}
