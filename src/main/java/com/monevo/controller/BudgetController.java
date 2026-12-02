
package com.monevo.controller;

import com.monevo.service.BudgetService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.YearMonth;

@Controller
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @PostMapping("/budget/save")
    public String saveBudget(
            @RequestParam String month,
            @RequestParam double budgetAmount,
            RedirectAttributes redirectAttributes) {

        if (budgetAmount <= 0 || !Double.isFinite(budgetAmount)) {
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Please enter a valid budget amount!");
            return "redirect:/";
        }

        try {
            YearMonth.parse(month);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Please select a valid month!");
            return "redirect:/";
        }

        budgetService.saveBudget(month, budgetAmount);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Monthly budget saved successfully!");

        return "redirect:/";
    }
}
