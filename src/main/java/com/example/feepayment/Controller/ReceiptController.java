package com.example.feepayment.Controller;

import com.example.feepayment.Entity.Receipt;
import com.example.feepayment.Entity.Role;
import com.example.feepayment.Entity.User;
import com.example.feepayment.Service.ReceiptService;
import com.example.feepayment.Service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
@RequestMapping("/receipts")
public class ReceiptController {

    @Autowired
    private ReceiptService receiptService;

    @Autowired
    private UserService userService;

    private void checkReceiptAccess(Receipt receipt, HttpSession session) {
        if (receipt == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Receipt not found");
        }

        Role userRole = (Role) session.getAttribute("userRole");
        Long userId = (Long) session.getAttribute("userId");

        // Admins can access all receipts
        if (userRole == Role.ADMIN) {
            return;
        }

        // Students can only access their own receipts
        if (userRole == Role.STUDENT && 
            receipt.getPayment().getStudent().getId().equals(userId)) {
            return;
        }

        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
    }

    @GetMapping("/my-receipts")
    public String viewMyReceipts(Model model, java.security.Principal principal) {
        User currentUser = userService.getUserByUsername(principal.getName());
        List<Receipt> receipts = getAllReceiptsForStudent(currentUser.getId());
        
        model.addAttribute("receipts", receipts);
        model.addAttribute("user", currentUser);
        return "my-receipts";
    }

    @GetMapping("/admin/student/{studentId}")
    public String viewStudentReceipts(@PathVariable Long studentId, 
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

        List<Receipt> receipts = getAllReceiptsForStudent(studentId);
        model.addAttribute("receipts", receipts);
        model.addAttribute("student", student);
        return "receipt/student-receipts";
    }

    @GetMapping("/view/{id}")
    public String viewReceipt(@PathVariable Long id, Model model, HttpSession session) {
        Receipt receipt = receiptService.getReceiptById(id);
        checkReceiptAccess(receipt, session);
        
        model.addAttribute("receipt", receipt);
        return "receipt/view";
    }

    @GetMapping("/download/{id}")
    public void downloadReceipt(@PathVariable Long id, 
                              HttpServletResponse response,
                              HttpSession session) {
        Receipt receipt = receiptService.getReceiptById(id);
        checkReceiptAccess(receipt, session);

        if (receipt.getPdfData() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Receipt PDF not found");
        }

        response.setContentType(MediaType.APPLICATION_PDF_VALUE);
        response.setHeader("Content-Disposition", 
                         "attachment; filename=\"receipt-" + receipt.getReceiptNumber() + ".pdf\"");

        try {
            response.getOutputStream().write(receipt.getPdfData());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
                                           "Error downloading receipt");
        }
    }

    @GetMapping("/admin/list")
    public String viewAllReceipts(Model model) {
        List<Receipt> receipts = receiptService.getAllReceipts();
        model.addAttribute("receipts", receipts);
        return "admin-receipt-list";
    }

    private List<Receipt> getAllReceiptsForStudent(Long studentId) {
        // Get all receipts and filter by student ID
        return receiptService.getAllReceipts().stream()
                .filter(r -> r.getPayment().getStudent().getId().equals(studentId))
                .toList();
    }
}
