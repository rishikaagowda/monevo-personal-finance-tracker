
package com.monevo.controller;

import com.monevo.model.Transaction;
import com.monevo.service.TransactionService;
import com.monevo.service.BudgetService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Controller
public class HomeController {

    private final TransactionService transactionService;
    private final BudgetService budgetService;

    public HomeController(
            TransactionService transactionService,
            BudgetService budgetService) {

        this.transactionService = transactionService;
        this.budgetService = budgetService;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) String filterMonth,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            Model model) {

        List<Transaction> transactions =
                transactionService.getAllTransactions();

        // SELECTED MONTH
        YearMonth parsedMonth;

        try {
            parsedMonth = (month == null || month.isBlank())
                    ? YearMonth.now()
                    : YearMonth.parse(month);
        } catch (Exception e) {
            parsedMonth = YearMonth.now();
        }

        final YearMonth selectedMonth = parsedMonth;

        // OVERALL TOTALS
        double totalIncome = transactions.stream()
                .filter(t -> "INCOME".equalsIgnoreCase(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalExpenses = transactions.stream()
                .filter(t -> "EXPENSE".equalsIgnoreCase(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        double balance = totalIncome - totalExpenses;

        // FILTER TRANSACTIONS FOR SELECTED MONTH
        List<Transaction> monthlyTransactions = transactions.stream()
                .filter(t -> t.getDate() != null)
                .filter(t -> YearMonth.from(t.getDate()).equals(selectedMonth))
                .toList();

        // MONTHLY OVERVIEW
        double monthlyIncome = monthlyTransactions.stream()
                .filter(t -> "INCOME".equalsIgnoreCase(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        double monthlyExpenses = monthlyTransactions.stream()
                .filter(t -> "EXPENSE".equalsIgnoreCase(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        double monthlySavings = monthlyIncome - monthlyExpenses;

        // SMART BUDGET TRACKER
        double budgetAmount =
                budgetService.getBudgetForMonth(selectedMonth.toString());

        double remainingBudget = budgetAmount - monthlyExpenses;

        double budgetPercentage = budgetAmount > 0
                ? (monthlyExpenses / budgetAmount) * 100 : 0;

        double budgetProgress = Math.min(budgetPercentage, 100);

        boolean budgetWarning =
                budgetAmount > 0 && budgetPercentage >= 80;

        boolean budgetExceeded =
                budgetAmount > 0 && monthlyExpenses > budgetAmount;

        // INCOME VS EXPENSES CHART
        List<String> chartLabels = new ArrayList<>();
        List<Double> incomeData = new ArrayList<>();
        List<Double> expenseData = new ArrayList<>();

        chartLabels.add(selectedMonth.toString());
        incomeData.add(monthlyIncome);
        expenseData.add(monthlyExpenses);

        // EXPENSE CATEGORY BREAKDOWN
        Map<String, Double> categoryTotals = new TreeMap<>();

        for (Transaction t : monthlyTransactions) {

            if ("EXPENSE".equalsIgnoreCase(t.getType())) {

                String expenseCategory = t.getCategory() == null
                        || t.getCategory().isBlank()
                        ? "Other" : t.getCategory();

                categoryTotals.merge(
                        expenseCategory,
                        t.getAmount(),
                        Double::sum
                );
            }
        }

        List<String> categoryLabels =
                new ArrayList<>(categoryTotals.keySet());

        List<Double> categoryAmounts =
                new ArrayList<>(categoryTotals.values());

        // TOP SPENDING CATEGORY
        String topExpenseCategory = "No expenses yet";
        double topExpenseCategoryAmount = 0;

        if (!categoryTotals.isEmpty()) {

            Map.Entry<String, Double> topCategory =
                    categoryTotals.entrySet().stream()
                            .max(Map.Entry.comparingByValue())
                            .orElse(null);

            if (topCategory != null) {
                topExpenseCategory = topCategory.getKey();
                topExpenseCategoryAmount = topCategory.getValue();
            }
        }

        // LARGEST EXPENSE
        String largestExpenseDescription = "No expenses recorded";
        double largestExpenseAmount = 0;

        Transaction largestExpense = monthlyTransactions.stream()
                .filter(t -> "EXPENSE".equalsIgnoreCase(t.getType()))
                .max(Comparator.comparingDouble(Transaction::getAmount))
                .orElse(null);

        if (largestExpense != null) {

            largestExpenseAmount = largestExpense.getAmount();

            largestExpenseDescription =
                    largestExpense.getDescription() == null
                            || largestExpense.getDescription().isBlank()
                            ? largestExpense.getCategory()
                            : largestExpense.getDescription();
        }

        // SAVINGS RATE
        double savingsRate = monthlyIncome > 0
                ? (monthlySavings / monthlyIncome) * 100 : 0;

        // RECENT TRANSACTIONS FILTERS

        final String selectedFilterMonth =
                filterMonth == null ? "" : filterMonth.trim();

        final String selectedSearch =
                search == null ? "" : search.trim();

        final String selectedType =
                type == null ? "" : type.trim();

        final String selectedCategory =
                category == null ? "" : category.trim();

        List<Transaction> filteredTransactions = transactions.stream()

                // MONTH FILTER
                .filter(t -> selectedFilterMonth.isBlank()
                        || (t.getDate() != null
                        && YearMonth.from(t.getDate()).toString()
                        .equals(selectedFilterMonth)))

                // TYPE FILTER
                .filter(t -> selectedType.isBlank()
                        || selectedType.equalsIgnoreCase(t.getType()))

                // CATEGORY FILTER
                .filter(t -> selectedCategory.isBlank()
                        || selectedCategory.equalsIgnoreCase(t.getCategory()))

                // SEARCH FILTER
                .filter(t -> selectedSearch.isBlank()
                        || (t.getDescription() != null
                        && t.getDescription().toLowerCase()
                        .contains(selectedSearch.toLowerCase()))
                        || (t.getCategory() != null
                        && t.getCategory().toLowerCase()
                        .contains(selectedSearch.toLowerCase())))

                .toList();

        // SEND DATA TO DASHBOARD

        model.addAttribute("transactions", filteredTransactions);

        model.addAttribute("search", selectedSearch);
        model.addAttribute("selectedFilterMonth", selectedFilterMonth);
        model.addAttribute("selectedType", selectedType);
        model.addAttribute("selectedCategory", selectedCategory);

        model.addAttribute("totalIncome", totalIncome);
        model.addAttribute("totalExpenses", totalExpenses);
        model.addAttribute("balance", balance);

        model.addAttribute("monthlyIncome", monthlyIncome);
        model.addAttribute("monthlyExpenses", monthlyExpenses);
        model.addAttribute("monthlySavings", monthlySavings);
        model.addAttribute("selectedMonth", selectedMonth.toString());

        model.addAttribute("chartLabels", chartLabels);
        model.addAttribute("incomeData", incomeData);
        model.addAttribute("expenseData", expenseData);

        model.addAttribute("categoryLabels", categoryLabels);
        model.addAttribute("categoryAmounts", categoryAmounts);

        model.addAttribute("budgetAmount", budgetAmount);
        model.addAttribute("remainingBudget", remainingBudget);
        model.addAttribute("budgetPercentage", budgetPercentage);
        model.addAttribute("budgetProgress", budgetProgress);
        model.addAttribute("budgetWarning", budgetWarning);
        model.addAttribute("budgetExceeded", budgetExceeded);

        model.addAttribute("topExpenseCategory", topExpenseCategory);
        model.addAttribute("topExpenseCategoryAmount", topExpenseCategoryAmount);
        model.addAttribute("largestExpenseDescription", largestExpenseDescription);
        model.addAttribute("largestExpenseAmount", largestExpenseAmount);
        model.addAttribute("savingsRate", savingsRate);

        return "index";
    }
}
