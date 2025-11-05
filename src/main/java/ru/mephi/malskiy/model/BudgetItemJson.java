package ru.mephi.malskiy.model;

import java.math.BigDecimal;

public record BudgetItemJson(
    String category,
    BigDecimal budget,
    BigDecimal spent,
    BigDecimal remaining
) {}
