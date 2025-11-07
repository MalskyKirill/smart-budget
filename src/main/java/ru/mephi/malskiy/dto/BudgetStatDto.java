package ru.mephi.malskiy.dto;

import java.math.BigDecimal;

public class BudgetStatDto {
    private String category;
    private BigDecimal budget;
    private BigDecimal spent;
    private BigDecimal remain;

    public BudgetStatDto(String category, BigDecimal budget, BigDecimal spent, BigDecimal remain) {
        this.category = category;
        this.budget = budget;
        this.spent = spent;
        this.remain = remain;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public BigDecimal getSpent() {
        return spent;
    }

    public BigDecimal getRemain() {
        return remain;
    }
}
