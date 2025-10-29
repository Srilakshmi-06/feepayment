package com.example.feepayment.Service;

import com.example.feepayment.Entity.Receipt;
import java.util.List;

public interface ReceiptService {
    Receipt generateReceipt(Long paymentId);
    Receipt getReceiptById(Long id);
    List<Receipt> getAllReceipts();
}
