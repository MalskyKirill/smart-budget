package ru.mephi.malskiy.model;

import java.math.BigDecimal;
import java.util.*;
import ru.mephi.malskiy.util.UtilFinance;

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
}
