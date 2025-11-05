package ru.mephi.malskiy.model;

import ru.mephi.malskiy.util.UtilFinance;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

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

    public Map<String, BigDecimal> asMap() {
        return Collections.unmodifiableMap(budgetBook);
    }

    public void removeBudget(String category) {
        budgetBook.remove(category);
    }

    @Override
    public String toString() {
        return "BudgetBook{" +
            "budgetBook=" + budgetBook +
            '}';
    }
}
