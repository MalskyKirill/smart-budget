package ru.mephi.malskiy.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Wallet {
    private List<Transaction> transactionList;
    private BudgetBook budgetBook;

    public Wallet() {
        this.transactionList = new ArrayList<>();
        this.budgetBook = new BudgetBook();
    }

    public void setTransactionList(List<Transaction> transactionList) {
        this.transactionList = transactionList;
    }

    public void setBudgetBook(BudgetBook budgetBook) {
        this.budgetBook = budgetBook;
    }

    public List<Transaction> getTransactionList() {
        return transactionList;
    }

    public BudgetBook getBudgetBook() {
        return budgetBook;
    }

    public void addTransactional(Transaction transaction) {
        transactionList.add(transaction);
    }

    public void addBudget(String category, BigDecimal limit) {
        budgetBook.addBudget(category, limit);
    }

    public BigDecimal getBudget(String category) {
        return budgetBook.getBudget(category);
    }
}
