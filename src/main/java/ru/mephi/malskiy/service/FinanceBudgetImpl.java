package ru.mephi.malskiy.service;


import ru.mephi.malskiy.dto.BalanceDto;
import ru.mephi.malskiy.dto.BudgetStatDto;
import ru.mephi.malskiy.dto.CategoryStatDto;
import ru.mephi.malskiy.model.CategoryType;
import ru.mephi.malskiy.model.Transaction;
import ru.mephi.malskiy.model.Wallet;
import ru.mephi.malskiy.util.UtilFinance;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class FinanceBudgetImpl implements FinanceBudget{
    private Supplier<Wallet> walletSupplier;
    public FinanceBudgetImpl(Supplier<Wallet> walletSupplier) {
        this.walletSupplier = walletSupplier;
    }

    @Override
    public void addTransactionalIncome(String category, BigDecimal amount) {
        UtilFinance.checkCategory(category);
        UtilFinance.checkAmount(amount);

        BigDecimal amt = UtilFinance.normalizeAmount(amount);
        wallet().addTransactional(new Transaction(category, amt, CategoryType.INCOME));
    }

    @Override
    public void addTransactionalExpense(String category, BigDecimal amount) {
        UtilFinance.checkCategory(category);
        UtilFinance.checkAmount(amount);

        BigDecimal amt = UtilFinance.normalizeAmount(amount);

        BigDecimal budget = wallet().getBudget(category);
        if (budget != null) {
            BigDecimal spent = sumForCategory(category, CategoryType.EXPENSE);
            BigDecimal afterTransactional = spent.add(amt);

            if (afterTransactional.compareTo(budget) > 0) {
                throw new IllegalStateException("Превышен бюджет по категории '%s', лимит '%s', осталось '%s', хотите потратить '%s'"
                    .formatted(category, budget, spent, amt));
            }
        } else {
            BigDecimal balance = balance().getBalance();
            if(amt.compareTo(balance) > 0) {
                throw new IllegalStateException("У вас недостаточно денег, доступно '%s', хотите потратить '%s'"
                    .formatted(balance, amt));
            }
        }

        wallet().addTransactional((new Transaction(category, amt, CategoryType.EXPENSE)));
    }

    @Override
    public List<Transaction> getTransactions() {
        return List.copyOf(wallet().getTransactionList());
    }

    @Override
    public void addBudget(String category, BigDecimal limit) {
        UtilFinance.checkCategory(category);
        UtilFinance.checkAmount(limit);

        BigDecimal lim = UtilFinance.normalizeAmount(limit);
        wallet().addBudget(category, lim);
    }

    @Override
    public BigDecimal getBudget(String category) {
        return wallet().getBudget(category);
    }

    @Override
    public Set<String> budgetCategories() {
        return wallet().getBudgetBook().getCategories();
    }

    @Override
    public BalanceDto balance() {
        BigDecimal income = total(CategoryType.INCOME);
        BigDecimal expense = total(CategoryType.EXPENSE);
        BigDecimal balance = income.subtract(expense);

        return new BalanceDto(income, expense, balance);
    }

    @Override
    public CategoryStatDto getCategoryStat(String category) {
        UtilFinance.checkCategory(category);

        BigDecimal income = sumForCategory(category, CategoryType.INCOME);
        BigDecimal expense = sumForCategory(category, CategoryType.EXPENSE);

        return new CategoryStatDto(category, income, expense);
    }

    public BudgetStatDto getBudgetStatByCategory(String category) {
        UtilFinance.checkCategory(category);

        BigDecimal budget = getBudget(category);
        if (budget == null) {
            throw new IllegalArgumentException("Для категории '" + category + "' бюджет не задан");
        }

        BigDecimal spent = sumForCategory(category, CategoryType.EXPENSE);
        BigDecimal remain = budget.subtract(spent);

        return new BudgetStatDto(category, budget, spent, remain);
    }

    public List<BudgetStatDto> getAllBudgetStats() {
        return budgetCategories().stream()
            .sorted()
            .map(this::getBudgetStatByCategory)
            .collect(Collectors.toList());
    }

    private BigDecimal total(CategoryType categoryType) {
        return wallet().getTransactionList().stream()
            .filter(t -> t.getCategoryType() == categoryType)
            .map(Transaction::getAmount)
            .reduce(UtilFinance.normalizeAmount(BigDecimal.ZERO), BigDecimal::add);

    }

    private BigDecimal sumForCategory(String category, CategoryType type) {
        return getTransactions().stream()
            .filter(t -> t.getCategoryType() == type)
            .filter(t -> t.getCategory().equals(category))
            .map(Transaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Wallet wallet() {
        return walletSupplier.get();
    }
}
