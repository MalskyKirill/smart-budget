package ru.mephi.malskiy.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.mephi.malskiy.dto.BudgetStatDto;
import ru.mephi.malskiy.dto.CategoryStatDto;
import ru.mephi.malskiy.model.Wallet;

class FinanceServiceImplTest {

    private Wallet wallet;
    private FinanceServiceImpl service;

    @BeforeEach
    void setup() {
        wallet = new Wallet();
        service = new FinanceServiceImpl(() -> wallet);
    }

    @Test
    void expense_withoutBudget_cannotExceedBalance() {
        service.addTransactionalIncome("зарплата", new BigDecimal("1000.00"));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.addTransactionalExpense("еда", new BigDecimal("1000.05")));

        assertTrue(ex.getMessage().contains("У вас недостаточно денег"));
    }

    @Test
    void expense_withBudget_cannotExceedBalance() {
        service.addTransactionalIncome("зарплата", new BigDecimal("1000.00"));
        service.addBudget("еда", new BigDecimal("200"));

        service.addTransactionalExpense("еда", new BigDecimal("180.00"));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.addTransactionalExpense("еда", new BigDecimal("60.00")));
        assertTrue(ex.getMessage().contains("Превышен бюджет по категории"));
    }

    @Test
    void addBudget_twice_shouldFail() {
        service.addBudget("еда", new BigDecimal("100.00"));
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.addBudget("еда", new BigDecimal("200.00")));
        assertTrue(ex.getMessage().contains("Бюджет к категории"));
    }

    @Test
    void updateBudget_cannotSetBelowAlreadySpent() {
        service.addTransactionalIncome("зарплата", new BigDecimal("10000.00"));
        service.addBudget("еда", new BigDecimal("100.00"));
        service.addTransactionalExpense("еда", new BigDecimal("90.00"));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.updateBudget("еда", new BigDecimal("50.00")));
        assertTrue(ex.getMessage().contains("Новый бюджет меньше уже потраченного по категории"));
    }

    @Test
    void removeBudget_shouldRemove_onlyBudgetNotTransactions() {
        service.addTransactionalIncome("зарплата", new BigDecimal("1000.00"));
        service.addBudget("еда", new BigDecimal("100.00"));
        service.addTransactionalExpense("еда", new BigDecimal("50.00"));

        service.removeBudget("еда");

        assertNull(service.getBudget("еда"));
        assertEquals(2, service.getTransactions().size());
    }

    @Test
    void categoryStat_shouldAggregateCorrectly() {
        service.addTransactionalIncome("зарплата", new BigDecimal("1000.00"));
        service.addTransactionalIncome("зарплата", new BigDecimal("1000.00"));

        CategoryStatDto stat = service.getCategoryStat("зарплата");
        assertEquals("зарплата", stat.getCategory());
        assertEquals(new BigDecimal("2000.00"), stat.getIncome());
    }

    @Test
    void budgetStat_shouldReturnRemain() {
        service.addTransactionalIncome("зарплата", new BigDecimal("1000.00"));
        service.addBudget("еда", new BigDecimal("200.00"));
        service.addTransactionalExpense("еда", new BigDecimal("50.00"));

        BudgetStatDto dto = service.getBudgetStatByCategory("еда");
        assertEquals(new BigDecimal("200.00"), dto.getBudget());
        assertEquals(new BigDecimal("50.00"), dto.getSpent());
        assertEquals(new BigDecimal("150.00"), dto.getRemain());
    }
}
