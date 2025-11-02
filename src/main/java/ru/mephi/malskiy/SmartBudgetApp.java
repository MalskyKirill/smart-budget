package ru.mephi.malskiy;

import ru.mephi.malskiy.model.User;
import ru.mephi.malskiy.model.Wallet;
import ru.mephi.malskiy.service.FinanceBudget;
import ru.mephi.malskiy.service.FinanceBudgetImpl;
import ru.mephi.malskiy.service.UserService;
import ru.mephi.malskiy.service.UserServiceImpl;

import java.math.BigDecimal;

public class SmartBudgetApp {
    public static void main(String[] args) {
        FinanceBudget financeBudget = new FinanceBudgetImpl();
        financeBudget.addBudget("Еда", new BigDecimal("20000"));
        financeBudget.addBudget("Аренда", new BigDecimal("45000"));

        financeBudget.addTransactionalIncome("Зарплата", new BigDecimal("150000.9999"));
        financeBudget.addTransactionalExpense("да", new BigDecimal("140000.6677"));
//        financeBudget.addTransactionalExpense("Еда", new BigDecimal("9000"));
//        financeBudget.addTransactionalExpense("Еда", new BigDecimal("2000"));
        System.out.println(financeBudget.getBudget("Еда"));
        System.out.println(financeBudget.getBalance());
    }
}
