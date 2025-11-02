package ru.mephi.malskiy.service;

import ru.mephi.malskiy.model.CategoryType;
import ru.mephi.malskiy.model.Transaction;
import ru.mephi.malskiy.model.Wallet;
import ru.mephi.malskiy.util.UtilFinance;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FinanceBudgetImpl implements FinanceBudget{
    Wallet wallet = new Wallet();

    @Override
    public void addTransactionalIncome(String category, BigDecimal amount) {
        UtilFinance.checkCategory(category);
        UtilFinance.checkAmount(amount);
        wallet.addTransactional(new Transaction(category, UtilFinance.normalizeAmount(amount), CategoryType.INCOME));
    }

    @Override
    public void addTransactionalExpense(String category, BigDecimal amount) {
        UtilFinance.checkCategory(category);
        UtilFinance.checkAmount(amount);

        BigDecimal budget = wallet.getBudget(category);
        if (budget != null) {
            BigDecimal spent = spellForCategory(category);
            BigDecimal afterTransactional = spent.add(amount);

            if (afterTransactional.compareTo(budget) > 0) {
                throw new IllegalStateException("Превышен бюджет по категории '%s', лимит '%s', осталось '%s', хотите потратить '%s'"
                    .formatted(category, budget, spent, amount));
            }
        }

        BigDecimal balance = getBalance();
        if(amount.compareTo(balance) > 0) {
            throw new IllegalStateException("У вас недостаточно денег, доступно '%s', хотите потратить '%s'"
                .formatted(balance, amount));
        }

        wallet.addTransactional((new Transaction(category, UtilFinance.normalizeAmount(amount), CategoryType.EXPENSE)));
    }

    @Override
    public List<Transaction> getTransactions() {
        return wallet.getTransactionList();
    }

    @Override
    public void addBudget(String category, BigDecimal limit) {
        wallet.addBudget(category, limit);
    }

    @Override
    public BigDecimal getBudget(String category) {
        return wallet.getBudget(category);
    }

    @Override
    public Set<String> budgetCategories() {
        return wallet.getBudgetBook().getCategories();
    }

    @Override
    public BigDecimal getBalance() {
        BigDecimal income = total(CategoryType.INCOME);
        BigDecimal expense = total(CategoryType.EXPENSE);
        return income.subtract(expense);
    }

    private BigDecimal total(CategoryType categoryType) {
        return wallet.getTransactionList().stream()
            .filter(t -> t.getCategoryType() == categoryType)
            .map(Transaction::getAmount)
            .reduce(UtilFinance.normalizeAmount(BigDecimal.ZERO), BigDecimal::add);

    }

    private BigDecimal spellForCategory(String category) {
        return getTransactions().stream()
            .filter(t -> t.getCategoryType() == CategoryType.EXPENSE)
            .filter(t -> t.getCategory().equals(category))
            .map(Transaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
