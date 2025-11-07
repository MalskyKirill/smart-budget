package ru.mephi.malskiy.dto;

import java.math.BigDecimal;

public class CategoryStatDto {
    private String category;
    private BigDecimal income;
    private BigDecimal expense;

    public CategoryStatDto(String category, BigDecimal income, BigDecimal expense) {
        this.category = category;
        this.income = income;
        this.expense = expense;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getIncome() {
        return income;
    }

    public BigDecimal getExpense() {
        return expense;
    }
}
