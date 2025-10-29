package com.example.feepayment.Service;

import com.example.feepayment.Entity.Payment;
import com.example.feepayment.Entity.PaymentStatus;
import com.example.feepayment.Repository.PaymentRepository;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;

@Service
public class ReportServiceImpl implements ReportService {

    private final PaymentRepository paymentRepository;

    public ReportServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    public byte[] generatePaymentSummaryReport(Date startDate, Date endDate) {
        // Get all payments in the date range
        List<Payment> payments = paymentRepository.findAll().stream()
            .filter(p -> !p.getCreatedAt().toLocalDate().isBefore(startDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate())
                && !p.getCreatedAt().toLocalDate().isAfter(endDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate()))
            .toList();

        // TODO: Generate PDF report with payment summary
        // This is a placeholder - implement actual PDF generation
        return new byte[0];
    }

    @Override
    public byte[] generateFeeCollectionReport(Date startDate, Date endDate) {
        // Get all successful payments in the date range
        List<Payment> successfulPayments = paymentRepository.findAll().stream()
            .filter(p -> p.getStatus() == PaymentStatus.SUCCESS)
            .filter(p -> !p.getCreatedAt().toLocalDate().isBefore(startDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate())
                && !p.getCreatedAt().toLocalDate().isAfter(endDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate()))
            .toList();

        // TODO: Generate PDF report with fee collection details
        // This is a placeholder - implement actual PDF generation
        return new byte[0];
    }

    @Override
    public byte[] generateStudentPaymentReport(Long studentId, Date startDate, Date endDate) {
        // Get all payments for the specific student in the date range
        List<Payment> studentPayments = paymentRepository.findAll().stream()
            .filter(p -> p.getStudent().getId().equals(studentId))
            .filter(p -> !p.getCreatedAt().toLocalDate().isBefore(startDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate())
                && !p.getCreatedAt().toLocalDate().isAfter(endDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate()))
            .toList();

        // TODO: Generate PDF report with student payment history
        // This is a placeholder - implement actual PDF generation
        return new byte[0];
    }
}
