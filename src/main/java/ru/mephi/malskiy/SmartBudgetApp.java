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
        UserServiceImpl userService = new UserServiceImpl();
        FinanceBudgetImpl financeService = new FinanceBudgetImpl(userService::getWallet);

        userService.registerUser(new User("kirill", "secret"));
        userService.authUser("kirill", "secret");

        financeService.addTransactionalIncome("Зарплата", new BigDecimal("150000"));
        financeService.addBudget("Еда", new BigDecimal("20000"));
        financeService.addTransactionalExpense("Еда", new BigDecimal("1500"));
    }
}
