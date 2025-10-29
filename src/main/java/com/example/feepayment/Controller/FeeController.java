package com.example.feepayment.Controller;

import com.example.feepayment.Entity.FeeStructure;
import com.example.feepayment.Entity.Role;
import com.example.feepayment.Service.FeeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
@RequestMapping("/admin/fees")
public class FeeController {

    @Autowired
    private FeeService feeService;



    @GetMapping
    public String listFees(Model model) {
        try {
            List<FeeStructure> fees = feeService.getAllFeeStructures();
            model.addAttribute("fees", fees);
            return "admin-fees";
        } catch (Exception e) {
            model.addAttribute("error", "Error fetching fee structures: " + e.getMessage());
            return "admin-fees";
        }
    }

    @GetMapping("/add")
    public String addFeeForm(Model model) {
        model.addAttribute("fee", new FeeStructure());
        return "fee-form";
    }

    @PostMapping("/save")
    public String saveFee(@ModelAttribute("fee") FeeStructure feeStructure, 
                         BindingResult result,
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("error", "Invalid fee structure data");
            return "fee-form";
        }

        try {
            feeService.saveFeeStructure(feeStructure);
            return "redirect:/admin/fees";
        } catch (Exception e) {
            model.addAttribute("error", "Error saving fee structure: " + e.getMessage());
            return "fee-form";
        }
    }

    @GetMapping("/edit/{id}")
    public String editFee(@PathVariable Long id, Model model) {
        try {
            FeeStructure fee = feeService.getFeeStructureById(id);
            if (fee == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Fee structure not found");
            }
            model.addAttribute("fee", fee);
            return "fee-form";
        } catch (Exception e) {
            model.addAttribute("error", "Error fetching fee structure: " + e.getMessage());
            return "admin-fees";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteFee(@PathVariable Long id, Model model) {
        try {
            feeService.deleteFeeStructure(id);
            return "redirect:/admin/fees";
        } catch (Exception e) {
            model.addAttribute("error", "Error deleting fee structure: " + e.getMessage());
            return "redirect:/admin/fees";
        }
    }
}
