package ru.mephi.malskiy.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record WalletSnapshot(Map<String, BigDecimal> budgets, List<Transaction> transactions) {
}
