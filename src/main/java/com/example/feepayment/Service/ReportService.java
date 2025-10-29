package com.example.feepayment.Service;

import java.util.Date;

public interface ReportService {
    // Generate summary report for all payments in a date range
    byte[] generatePaymentSummaryReport(Date startDate, Date endDate);
    
    // Generate detailed fee collection report
    byte[] generateFeeCollectionReport(Date startDate, Date endDate);
    
    // Generate student payment history report
    byte[] generateStudentPaymentReport(Long studentId, Date startDate, Date endDate);
}
