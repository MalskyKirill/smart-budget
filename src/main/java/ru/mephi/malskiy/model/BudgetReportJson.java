package ru.mephi.malskiy.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record BudgetReportJson(
        BigDecimal totalIncome,
        Map<String, BigDecimal> incomeByCategory,
        BigDecimal totalExpense,
        List<BudgetItemJson> budgets) {
}
