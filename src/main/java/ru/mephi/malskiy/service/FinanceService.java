package ru.mephi.malskiy.service;

import ru.mephi.malskiy.dto.BalanceDto;
import ru.mephi.malskiy.dto.BudgetStatDto;
import ru.mephi.malskiy.dto.CategoryStatDto;
import ru.mephi.malskiy.model.Transaction;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

public interface FinanceService {
    void addTransactionalIncome(String category, BigDecimal amount);

    void addTransactionalExpense(String category, BigDecimal amount);

    List<Transaction> getTransactions();

    void addBudget(String category, BigDecimal limit);

    void updateBudget(String category, BigDecimal newLimit);

    void removeBudget(String category);

    BigDecimal getBudget(String category);

    Set<String> budgetCategories();

    BalanceDto balance();

    CategoryStatDto getCategoryStat(String category);

    BudgetStatDto getBudgetStatByCategory(String category);

    List<BudgetStatDto> getAllBudgetStats();

    String reportBudget();

    void writeReportBudgetToTxt(String login) throws IOException;

    void writeReportBudgetJson(String login) throws IOException;
}
