package ru.mephi.malskiy;

import ru.mephi.malskiy.dto.BalanceDto;
import ru.mephi.malskiy.dto.BudgetStatDto;
import ru.mephi.malskiy.dto.CategoryStatDto;
import ru.mephi.malskiy.model.User;
import ru.mephi.malskiy.service.FinanceBudgetImpl;
import ru.mephi.malskiy.service.UserServiceImpl;

import java.math.BigDecimal;

public class SmartBudgetApp {
    public static void main(String[] args) {
        UserServiceImpl userService = new UserServiceImpl();
        FinanceBudgetImpl financeService = new FinanceBudgetImpl(userService::getWallet);

        userService.registerUser(new User("kirill", "secret"));
        userService.authUser("kirill", "secret");

        financeService.addTransactionalIncome("Зарплата", new BigDecimal("150000"));
        financeService.addBudget("Еда", new BigDecimal("20000"));
        financeService.addBudget("Аренда", new BigDecimal("40000"));

        financeService.addTransactionalExpense("Еда", new BigDecimal("1500"));
        financeService.addTransactionalExpense("Еда", new BigDecimal("1500"));
        financeService.addTransactionalExpense("Аренда", new BigDecimal("10000"));

        BalanceDto balance = financeService.balance();
        System.out.println("Баланс: " + balance.getBalance());
        System.out.println("Доход: " + balance.getIncome());
        System.out.println("Расход: " + balance.getExpense() + "\n");

        BudgetStatDto food = financeService.getBudgetStatByCategory("Еда");
        System.out.println("Категория: " + food.getCategory());
        System.out.println("Бюджет: " + food.getBudget());
        System.out.println("Потрачено: " + food.getSpent());
        System.out.println("Осталось: " + food.getRemain() + "\n");

        for (BudgetStatDto b : financeService.getAllBudgetStats()) {
            System.out.println("Категория: " + b.getCategory());
            System.out.println("Бюджет: " + b.getBudget());
            System.out.println("Потрачено: " + b.getSpent());
            System.out.println("Осталось: " + b.getRemain() + "\n");
        }
    }
}
