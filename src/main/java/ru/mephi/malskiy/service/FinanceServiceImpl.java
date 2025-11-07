package ru.mephi.malskiy.service;

import com.google.gson.Gson;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import ru.mephi.malskiy.dto.BalanceDto;
import ru.mephi.malskiy.dto.BudgetStatDto;
import ru.mephi.malskiy.dto.CategoryStatDto;
import ru.mephi.malskiy.model.*;
import ru.mephi.malskiy.util.UtilFinance;
import ru.mephi.malskiy.util.WalletPersistenceGson;

public class FinanceServiceImpl implements FinanceService {
    private Supplier<Wallet> walletSupplier;
    private final Path dataDir = java.nio.file.Paths.get("report");
    private final BigDecimal EIGHTY_PERCENT = new BigDecimal("0.80");

    public FinanceServiceImpl(Supplier<Wallet> walletSupplier) {
        this.walletSupplier = walletSupplier;
    }

    // Добавляет транзакцию дохода в указанную категорию.
    @Override
    public void addTransactionalIncome(String category, BigDecimal amount) {
        UtilFinance.checkCategory(category);
        UtilFinance.checkAmount(amount);

        BigDecimal amt = UtilFinance.normalizeAmount(amount);
        wallet().addTransactional(new Transaction(category, amt, CategoryType.INCOME));
    }

    // Добавляет транзакцию расхода, проверяет лимиты бюджета и доступный баланс.
    // Печатает предупреждения при достижении лимитов.
    @Override
    public void addTransactionalExpense(String category, BigDecimal amount) {
        UtilFinance.checkCategory(category);
        UtilFinance.checkAmount(amount);

        BigDecimal amt = UtilFinance.normalizeAmount(amount);

        BigDecimal balanceBefore = balance().getBalance();
        BigDecimal balanceAfterHyp = balanceBefore.subtract(amt);
        if (balanceBefore.signum() > 0 && balanceAfterHyp.signum() == 0) {
            System.out.println("-!-Баланс станет нулевым после операции на " + amt.toPlainString());
        }

        BigDecimal budget = wallet().getBudget(category);
        if (budget != null) {
            BigDecimal spent = sumForCategory(category, CategoryType.EXPENSE);
            BigDecimal afterTransactional = spent.add(amt);

            maybeNotifyBudgetThreshold(category, spent, afterTransactional, getBudget(category));

            if (afterTransactional.compareTo(budget) > 0) {
                throw new IllegalStateException(
                        "Превышен бюджет по категории '%s', лимит '%s', осталось '%s', хотите потратить '%s'"
                                .formatted(category, budget, spent, amt));
            }
        }

        BigDecimal balance = balance().getBalance();
        if (amt.compareTo(balance) > 0) {
            throw new IllegalStateException(
                    "У вас недостаточно денег, доступно '%s', хотите потратить '%s'".formatted(balance, amt));
        }

        wallet().addTransactional((new Transaction(category, amt, CategoryType.EXPENSE)));
    }

    // Возвращает список всех транзакций.
    @Override
    public List<Transaction> getTransactions() {
        return List.copyOf(wallet().getTransactionList());
    }

    // Добавляет бюджет к категории.
    @Override
    public void addBudget(String category, BigDecimal limit) {
        UtilFinance.checkCategory(category);
        UtilFinance.checkAmount(limit);

        if (budgetCategories().contains(category)) {
            throw new IllegalArgumentException("Бюджет к категории '%s' уже задан".formatted(category));
        }

        BigDecimal lim = UtilFinance.normalizeAmount(limit);
        wallet().addBudget(category, lim);
    }

    // Обновляет лимит бюджета категории.
    @Override
    public void updateBudget(String category, BigDecimal newLimit) {
        UtilFinance.checkCategory(category);
        UtilFinance.checkAmount(newLimit);
        if (!budgetCategories().contains(category)) {
            throw new IllegalArgumentException("Категория '%s' не найдена".formatted(category));
        }

        BigDecimal lim = UtilFinance.normalizeAmount(newLimit);

        BigDecimal spent = sumForCategory(category, CategoryType.EXPENSE);
        if (lim.compareTo(spent) < 0) {
            throw new IllegalStateException(
                    "Новый бюджет меньше уже потраченного по категории '%s': потрачено %s, бюджет %s"
                            .formatted(category, spent, lim));
        }
        wallet().addBudget(category, lim);
    }

    // Удаляет бюджет у категории.
    @Override
    public void removeBudget(String category) {
        UtilFinance.checkCategory(category);
        if (!budgetCategories().contains(category)) {
            throw new IllegalArgumentException("Категория '%s' не найдена".formatted(category));
        }

        wallet().getBudgetBook().removeBudget(category);
    }

    // Возвращает бюджет для категории.
    @Override
    public BigDecimal getBudget(String category) {
        return wallet().getBudget(category);
    }

    // Возвращает категории, для которых задан бюджет.
    @Override
    public Set<String> budgetCategories() {
        return wallet().getBudgetBook().getCategories();
    }

    // Считает общий доход, расход и баланс.
    @Override
    public BalanceDto balance() {
        BigDecimal income = total(CategoryType.INCOME);
        BigDecimal expense = total(CategoryType.EXPENSE);
        BigDecimal balance = income.subtract(expense);

        return new BalanceDto(income, expense, balance);
    }

    // Возвращает статистику по категории.
    @Override
    public CategoryStatDto getCategoryStat(String category) {
        UtilFinance.checkCategory(category);

        BigDecimal income = sumForCategory(category, CategoryType.INCOME);
        BigDecimal expense = sumForCategory(category, CategoryType.EXPENSE);

        return new CategoryStatDto(category, income, expense);
    }

    // Возвращает статистику бюджета по категории.
    @Override
    public BudgetStatDto getBudgetStatByCategory(String category) {
        UtilFinance.checkCategory(category);

        BigDecimal budget = getBudget(category);
        if (budget == null) {
            throw new IllegalArgumentException("Для категории '%s' бюджет не задан".formatted(category));
        }

        BigDecimal spent = sumForCategory(category, CategoryType.EXPENSE);
        BigDecimal remain = budget.subtract(spent);

        return new BudgetStatDto(category, budget, spent, remain);
    }

    // Возвращает список статистик по всем категориям с бюджетами.
    @Override
    public List<BudgetStatDto> getAllBudgetStats() {
        return budgetCategories().stream()
                .sorted()
                .map(this::getBudgetStatByCategory)
                .collect(Collectors.toList());
    }

    // Формирует текстовый отчёт по бюджетам, доходам и расходам.
    @Override
    public String reportBudget() {
        StringBuilder stringBuilder = new StringBuilder();
        BigDecimal totalIncome = total(CategoryType.INCOME);
        stringBuilder.append("Общий доход: ").append(fmt(totalIncome)).append("\n");

        Map<String, BigDecimal> incomeByCategory = mapIncomeByCategory();

        if (!incomeByCategory.isEmpty()) {
            stringBuilder.append("Доходы по категориям: \n");
            incomeByCategory.forEach(
                    (cat, sum) -> stringBuilder.append(" - ").append(cat).append(": ").append(fmt(sum)).append("\n"));
        }

        BigDecimal totalExpense = total(CategoryType.EXPENSE);
        stringBuilder.append("Общие расходы: ").append(fmt(totalExpense)).append("\n");

        List<BudgetStatDto> expenseBudgetsByCategory = getAllBudgetStats();
        if (!expenseBudgetsByCategory.isEmpty()) {
            stringBuilder.append("Бюджет по категориям:\n");
            expenseBudgetsByCategory.stream()
                    .forEach(
                            cat -> {
                                BigDecimal budget = cat.getBudget();
                                BigDecimal spent = cat.getSpent();
                                BigDecimal remain = cat.getRemain();
                                stringBuilder
                                        .append(" - ")
                                        .append(cat.getCategory())
                                        .append(": ")
                                        .append(fmt(budget))
                                        .append(", ")
                                        .append("Потрачено: ")
                                        .append(fmt(spent))
                                        .append(", ")
                                        .append("Оставшийся бюджет: ")
                                        .append(fmt(remain))
                                        .append("\n");
                            });
        }

        return stringBuilder.toString();
    }

    // Записывает текстовый отчёт в файл .txt
    @Override
    public void writeReportBudgetToTxt(String login) throws IOException {
        Path path = reportFile(login, "txt");
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        Files.writeString(path, reportBudget());
    }

    // Записывает отчёт в формате JSON в файл .json.
    @Override
    public void writeReportBudgetJson(String login) throws IOException {
        Path path = reportFile(login, "json");
        if (path.getParent() != null)
            Files.createDirectories(path.getParent());
        String json = reportBudgetJson();
        Files.writeString(path, json);
    }

    // Возвращает общую сумму доход/расход.
    private BigDecimal total(CategoryType categoryType) {
        return wallet().getTransactionList().stream()
                .filter(t -> t.getCategoryType() == categoryType)
                .map(Transaction::getAmount)
                .reduce(UtilFinance.normalizeAmount(BigDecimal.ZERO), BigDecimal::add);
    }

    // Возвращает сумму доход/расход для категории
    private BigDecimal sumForCategory(String category, CategoryType type) {
        return getTransactions().stream()
                .filter(t -> t.getCategoryType() == type)
                .filter(t -> t.getCategory().equals(category))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Мапа доходов по категориям
    private Map<String, BigDecimal> mapIncomeByCategory() {
        return getTransactions().stream()
                .filter(t -> t.getCategoryType() == CategoryType.INCOME)
                .collect(
                        Collectors.groupingBy(
                                Transaction::getCategory,
                                Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));
    }

    // Возвращает кошелек текущего пользователя
    private Wallet wallet() {
        return walletSupplier.get();
    }

    // Форматирует число в строку
    private String fmt(BigDecimal amount) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getInstance(Locale.UK);
        df.applyPattern("#,###.##");
        return df.format(amount);
    }

    // Возвращает путь к файлу отчёта.
    private Path reportFile(String login, String format) {
        return dataDir.resolve(login + ".budget" + "." + format);
    }

    // Собирает и сериализует JSON-отчёт
    private String reportBudgetJson() {
        BigDecimal totalIncome = total(CategoryType.INCOME);
        BigDecimal totalExpense = total(CategoryType.EXPENSE);

        Map<String, BigDecimal> incomeByCategory = new LinkedHashMap<>(mapIncomeByCategory());

        List<BudgetStatDto> expenseBudgetsByCategory = getAllBudgetStats();
        List<BudgetItemJson> budgetItems = expenseBudgetsByCategory.stream()
                .map(
                        b -> new BudgetItemJson(b.getCategory(), b.getBudget(), b.getSpent(), b.getRemain()))
                .toList();

        BudgetReportJson report = new BudgetReportJson(totalIncome, incomeByCategory, totalExpense, budgetItems);

        Gson gson = WalletPersistenceGson.GSON;

        return gson.toJson(report);
    }

    // Печатает предупреждения при достижении 80% и 100% бюджета.
    private void maybeNotifyBudgetThreshold(
            String category, BigDecimal spent, BigDecimal afterTransactional, BigDecimal budget) {
        if (budget == null)
            return;

        BigDecimal threshold = budget.multiply(EIGHTY_PERCENT);

        if (spent.compareTo(threshold) < 0 && afterTransactional.compareTo(threshold) >= 0) {
            System.out.println(
                    "-!-Категория '"
                            + category
                            + "': израсходовано ≥ 80% бюджета ("
                            + fmt(afterTransactional)
                            + " из "
                            + fmt(budget)
                            + ")");
        }

        if (afterTransactional.compareTo(budget) == 0) {
            System.out.println("-!-Категория '" + category + "': бюджет исчерпан (" + fmt(budget) + ")");
        }
    }
}
