package ru.mephi.malskiy.model;

import ru.mephi.malskiy.util.UtilFinance;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class BudgetBook {
    private Map<String, BigDecimal> budgetBook = new HashMap<>();

    public void addBudget(String category, BigDecimal amount) {
        budgetBook.put(category, UtilFinance.normalizeAmount(amount));
    }

    public BigDecimal getBudget(String category) {
       return budgetBook.get(category);
    }

    public Set<String> getCategories() {
        return budgetBook.keySet();
    }
}
