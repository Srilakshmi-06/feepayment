package com.example.feepayment.Controller;

import com.example.feepayment.Entity.*;
import com.example.feepayment.Service.FeeService;
import com.example.feepayment.Service.PaymentService;
import com.example.feepayment.Service.ReceiptService;
import com.example.feepayment.Service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
@RequestMapping("/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private ReceiptService receiptService;

    @Autowired
    private UserService userService;

    @Autowired
    private FeeService feeService;

    /**
     * GET /payments/my-fees
     * Returns pending fees for the logged-in student and dashboard aggregates used by templates.
     */
    @GetMapping("/my-fees")
    public String myFees(Model model, java.security.Principal principal) {
        // Get current user from Spring Security
        User currentUser = userService.getUserByUsername(principal.getName());
        Long studentId = currentUser.getId();

        // Fetch all fee structures and map to StudentFee DTO
        var allFees = feeService.getAllFeeStructures();
        var pending = allFees.stream()
            .map(com.example.feepayment.Entity.StudentFee::new)
            .toList();

        // Recent payments for student
        var payments = paymentService.getPaymentsByUser(studentId);

        // Totals
        java.math.BigDecimal totalFees = allFees.stream()
            .map(f -> f.getAmount())
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

        java.math.BigDecimal paidAmount = payments.stream()
            .map(p -> p.getAmountPaid())
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

        java.math.BigDecimal dueAmount = totalFees.subtract(paidAmount);

        model.addAttribute("pendingFees", pending);
        model.addAttribute("recentPayments", payments.stream().limit(5).toList());
        model.addAttribute("totalFees", totalFees);
        model.addAttribute("paidAmount", paidAmount);
        model.addAttribute("dueAmount", dueAmount);
        model.addAttribute("user", currentUser);

        return "user-dashboard";
    }



    @GetMapping("/form/{feeStructureId}")
    public String paymentForm(@PathVariable Long feeStructureId, 
                            Model model, 
                            java.security.Principal principal) {
        User student = userService.getUserByUsername(principal.getName());
        FeeStructure feeStructure = feeService.getFeeStructureById(feeStructureId);

        if (feeStructure == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Fee structure not found");
        }

        Payment payment = new Payment();
        payment.setStudent(student);
        payment.setFeeStructure(feeStructure);
        payment.setAmountPaid(feeStructure.getAmount());
        payment.setStatus(PaymentStatus.PENDING);

        model.addAttribute("payment", payment);
        model.addAttribute("feeStructure", feeStructure);
        return "payment-form";
    }

    @PostMapping("/process")
    public String processPayment(@ModelAttribute("payment") @Valid Payment payment,
                               BindingResult result,
                               Model model,
                               java.security.Principal principal) {
        if (result.hasErrors()) {
            model.addAttribute("error", "Invalid payment data");
            return "payment-form";
        }

        try {
            // Validate fee structure and amount
            FeeStructure feeStructure = feeService.getFeeStructureById(payment.getFeeStructure().getId());
            if (feeStructure == null) {
                model.addAttribute("error", "Invalid fee structure");
                return "payment-form";
            }

            if (!payment.getAmountPaid().equals(feeStructure.getAmount())) {
                model.addAttribute("error", "Payment amount does not match fee structure");
                return "payment-form";
            }

            // Set payment details
            User student = userService.getUserByUsername(principal.getName());
            payment.setStudent(student);
            payment.setStatus(PaymentStatus.PENDING);
            Payment savedPayment = paymentService.savePayment(payment);

            // Generate receipt
            Receipt receipt = receiptService.generateReceipt(savedPayment.getId());
            if (receipt == null) {
                model.addAttribute("warning", "Payment successful but receipt generation failed");
            }

            model.addAttribute("message", "Payment successful!");
            model.addAttribute("payment", savedPayment);
            model.addAttribute("receipt", receipt);
            return "payment-success";

        } catch (Exception e) {
            model.addAttribute("error", "Payment processing failed: " + e.getMessage());
            return "payment-form";
        }
    }

    @GetMapping("/history")
    public String viewMyPaymentHistory(Model model, java.security.Principal principal) {
        User currentUser = userService.getUserByUsername(principal.getName());
        List<Payment> payments = paymentService.getPaymentsByUser(currentUser.getId());
        model.addAttribute("payments", payments);
        return "payment-history";
    }

    @GetMapping("/admin/history/{studentId}")
    public String viewStudentPaymentHistory(@PathVariable Long studentId, 
                                          Model model, 
                                          HttpSession session) {
        Role userRole = (Role) session.getAttribute("userRole");
        if (userRole != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
        }

        User student = userService.getUserById(studentId);
        if (student == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        }

        List<Payment> payments = paymentService.getPaymentsByUser(studentId);
        model.addAttribute("payments", payments);
        model.addAttribute("student", student);
        return "admin/payment-history";
    }

    @GetMapping("/admin/list")
    public String viewAllPayments(Model model) {
        List<Payment> payments = paymentService.getAllPayments();
        model.addAttribute("payments", payments);
        return "admin-payment-list";
    }
}
