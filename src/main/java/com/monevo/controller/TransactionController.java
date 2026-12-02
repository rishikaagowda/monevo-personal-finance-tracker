
package com.monevo.controller;

import com.monevo.model.Transaction;
import com.monevo.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/transactions/save")
    public String saveTransaction(
            @Valid @ModelAttribute Transaction transaction,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "redirect:/#transaction-form";
        }

        transactionService.saveTransaction(transaction);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Transaction added successfully!");

        return "redirect:/";
    }

    @GetMapping("/transactions/edit/{id}")
    public String editTransaction(
            @PathVariable Long id, Model model) {

        model.addAttribute(
                "transaction",
                transactionService.getTransactionById(id));

        return "edit";
    }

    @PostMapping("/transactions/update/{id}")
    public String updateTransaction(
            @PathVariable Long id,
            @Valid @ModelAttribute Transaction transaction,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("errors", result.getAllErrors());
            return "edit";
        }

        transactionService.updateTransaction(id, transaction);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Transaction updated successfully!");

        return "redirect:/";
    }

    @PostMapping("/transactions/delete/{id}")
    public String deleteTransaction(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        transactionService.deleteTransaction(id);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Transaction deleted successfully!");

        return "redirect:/";
    }
}
