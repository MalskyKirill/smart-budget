package ru.mephi.malskiy;

import ru.mephi.malskiy.model.User;
import ru.mephi.malskiy.service.FinanceBudgetImpl;
import ru.mephi.malskiy.service.UserServiceImpl;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;

public class SmartBudgetApp {
    public static void main(String[] args) throws IOException {
        UserServiceImpl userService = new UserServiceImpl();
        FinanceBudgetImpl financeService = new FinanceBudgetImpl(userService::getWallet);

        userService.registerUser(new User("kirill", "secret"));
        userService.authUser("kirill", "secret");

//        financeService.addTransactionalIncome("Зарплата", new BigDecimal("150000.555"));
//        financeService.addTransactionalIncome("Вклад", new BigDecimal("10000"));
//        financeService.addBudget("Еда", new BigDecimal("200000"));
//        financeService.addBudget("Аренда", new BigDecimal("40000"));
//
//        financeService.addTransactionalExpense("Еда", new BigDecimal("1500"));
//        financeService.addTransactionalExpense("Еда", new BigDecimal("1000"));
//        financeService.addTransactionalExpense("Аренда", new BigDecimal("10000"));
//
//        System.out.println(financeService.reportBudget());
        //financeService.writeReportBudgetToTxt(Path.of("summary.txt"));
//        userService.saveCurrentUserWallet();

        System.out.println(financeService.reportBudget());
    }
}
