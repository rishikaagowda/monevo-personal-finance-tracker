
package com.monevo.service;

import com.monevo.model.Budget;
import com.monevo.repository.BudgetRepository;
import org.springframework.stereotype.Service;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;

    public BudgetService(BudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

    public double getBudgetForMonth(String monthKey) {
        return budgetRepository.findByMonthKey(monthKey)
                .map(Budget::getAmount)
                .orElse(0.0);
    }

    public void saveBudget(String monthKey, double amount) {

        Budget budget = budgetRepository.findByMonthKey(monthKey)
                .orElseGet(Budget::new);

        budget.setMonthKey(monthKey);
        budget.setAmount(amount);

        budgetRepository.save(budget);
    }
}
