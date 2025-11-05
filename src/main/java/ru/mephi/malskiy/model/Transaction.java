package ru.mephi.malskiy.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class Transaction {
    private String category;
    private BigDecimal amount;
    private CategoryType categoryType;

    private LocalDateTime timeStamp;

    public Transaction(String category, BigDecimal amount, CategoryType categoryType) {
        this.category = category;
        this.amount = amount;
        this.categoryType = categoryType;
        this.timeStamp = LocalDateTime.now();
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public CategoryType getCategoryType() {
        return categoryType;
    }

}
