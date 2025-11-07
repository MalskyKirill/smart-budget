package ru.mephi.malskiy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import ru.mephi.malskiy.dto.BalanceDto;
import ru.mephi.malskiy.dto.BudgetStatDto;
import ru.mephi.malskiy.dto.CategoryStatDto;
import ru.mephi.malskiy.model.User;
import ru.mephi.malskiy.service.FinanceService;
import ru.mephi.malskiy.service.FinanceServiceImpl;
import ru.mephi.malskiy.service.UserService;
import ru.mephi.malskiy.service.UserServiceImpl;

public class SmartBudgetApp {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        UserService userService = new UserServiceImpl();
        FinanceService financeService = new FinanceServiceImpl(userService::getWallet);

        System.out.println(
                "Приложение SmartBudget (консольная версия). Если нужна помощь введите 'help' для списка команд.");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("Введите команду > ");
                if (!scanner.hasNextLine())
                    break;

                String cmd = scanner.nextLine().trim();
                if (cmd.isEmpty())
                    continue;

                boolean isAuth = isAuth(userService);

                try {
                    if (!isAuth) {
                        switch (cmd) {
                            case "help" -> printHelpLogin();

                            case "reg" -> {
                                System.out.println("РЕГИСТРАЦИЯ");
                                System.out.print("Введите логин > ");
                                String login = scanner.nextLine().trim();

                                System.out.print("Введите пароль > ");
                                String password = scanner.nextLine().trim();

                                userService.registerUser(new User(login, password));
                                System.out.println("Пользователь зарегистрирован.");
                            }

                            case "auth" -> {
                                System.out.println("Авторизация");
                                System.out.print("Введите логин > ");
                                String login = scanner.nextLine().trim();

                                System.out.print("Введите пароль > ");
                                String password = scanner.nextLine().trim();

                                userService.authUser(login, password);
                                System.out.println("Пользователь вошел в систему.");
                                System.out.println("Введите help что бы посмотреть возможности сервиса.");
                            }

                            case "exit" -> {
                                System.out.println("Завершаем работу приложения.");
                                return;
                            }

                            default -> {
                                System.out.println("Вы не вошли в систему.");
                                System.out.println("Доступные команды сейчас: register, login, help, exit");
                            }
                        }

                        continue;
                    }

                    switch (cmd) {
                        case "help" -> printHelpApp();

                        case "logout" -> {
                            System.out.println("Выполняем выход из учетной записи и сохраняем кошелёк");
                            userService.saveCurrentUserWallet();
                            userService.logout();
                            System.out.println("Пользователь вышел из систему.");
                        }

                        case "income" -> {
                            System.out.print("Введите категорию доходов > ");
                            String category = scanner.nextLine().trim();

                            System.out.print("Введите сумму дохода (число > 0, разделитель — точка) > ");
                            BigDecimal amount = parseAmount(scanner.nextLine().trim());

                            financeService.addTransactionalIncome(category, amount);
                            System.out.println("Добавлен доход в категорию " + category);
                        }

                        case "expense" -> {
                            System.out.print("Введите категорию расхода > ");
                            String category = scanner.nextLine().trim();

                            System.out.print("Введите сумму расхода (число > 0, разделитель — точка) > ");
                            BigDecimal amount = parseAmount(scanner.nextLine().trim());

                            financeService.addTransactionalExpense(category, amount);
                            System.out.println("Добавлен расход в категорию " + category);
                        }

                        case "set_budget" -> {
                            System.out.print("Введите категорию бюджета > ");
                            String category = scanner.nextLine().trim();

                            System.out.print("Введите лимит бюджета (число ≥ 0) ");
                            BigDecimal limit = parseAmount(scanner.nextLine().trim());

                            financeService.addBudget(category, limit);
                            System.out.println("Установлен бюджет в категории " + category);
                        }

                        case "update_budget" -> {
                            System.out.print("Обновление бюджета, введите категорию для обновления > ");
                            String category = scanner.nextLine().trim();

                            System.out.print("Новый лимит (число ≥ 0, нельзя меньше уже потраченного) > ");
                            java.math.BigDecimal newLimit = parseAmount(scanner.nextLine().trim());

                            financeService.updateBudget(category, newLimit);
                            System.out.println("Бюджет обновлён.");
                        }

                        case "remove_budget" -> {
                            System.out.println("Введите категорию, у которой нужно удалить бюджет > ");
                            String category = scanner.nextLine().trim();

                            financeService.removeBudget(category);
                            System.out.println("Бюджет удалён.");
                        }

                        case "balance" -> {
                            System.out.println("Итоговые суммы за всё время:");
                            BalanceDto balance = financeService.balance();
                            System.out.printf(
                                    "Доход: %s, Расход: %s, Баланс: %s%n",
                                    balance.getIncome(), balance.getExpense(), balance.getBalance());
                        }

                        case "cat_stat" -> {
                            System.out.print("Введите категорию по каторой вы хотите получить статистику >");
                            String category = scanner.nextLine().trim();

                            CategoryStatDto categoryStat = financeService.getCategoryStat(category);
                            System.out.printf(
                                    "Категория: %s, Доход: %s, Расход: %s%n",
                                    categoryStat.getCategory(), categoryStat.getIncome(), categoryStat.getExpense());
                        }

                        case "get_budgets" -> {
                            System.out.println("Бюджеты по категориям и остатки:");
                            List<BudgetStatDto> list = financeService.getAllBudgetStats();
                            if (list.isEmpty()) {
                                System.out.println("— Бюджеты не заданы.");
                            }
                            else {
                                list.forEach(
                                        b -> System.out.printf(
                                                "%s: лимит=%s, потрачено=%s, остаток=%s%n",
                                                b.getCategory(), b.getBudget(), b.getSpent(), b.getRemain()));
                            }
                        }

                        case "report_budgets" -> {
                            System.out.println("Вывести отчет:");
                            System.out.println(financeService.reportBudget());
                        }

                        case "save_txt" -> {
                            System.out.println("Сохраняем отчет по бюджету в формате .txt в папку budget");
                            financeService.writeReportBudgetToTxt(userService.getUser().getLogin());
                            System.out.println("Отчет сохранет");
                        }

                        case "save_json" -> {
                            System.out.println("Сохраняем отчет по бюджету в формате .json в папку budget");
                            financeService.writeReportBudgetJson(userService.getUser().getLogin());
                            System.out.println("Отчет сохранет");
                        }

                        default -> System.out.println("Неизвестная команда. Введите 'help'.");
                    }

                }
                catch (Exception e) {
                    System.out.println("\u001B[31mОшибка: " + e.getMessage() + "\u001B[0m");
                }
                finally {
                    System.out.flush();
                }
            }
        }
    }

    private static BigDecimal parseAmount(String amount) {
        try {
            return new BigDecimal(amount);
        }
        catch (RuntimeException e) {
            throw new IllegalArgumentException(
                    "Неверная сумма: '%s' (используйте точку как десятичный разделитель)".formatted(amount));
        }
    }

    private static boolean isAuth(UserService userService) {
        try {
            return userService.getUser() != null;
        }
        catch (Exception e) {
            return false;
        }
    }

    private static void printHelpLogin() {
        System.out.println(
                """
                        Доступные команды:
                          reg <login> <password>             — регистрация
                          auth <login> <password>            — вход в учетную запись
                          exit                               — выход из приложения
                        """);
    }

    private static void printHelpApp() {
        System.out.println(
                """
                        Доступные команды:
                          logout                             — выход из учётной записи
                          income <category> <amount>         — добавить доход
                          expense <category> <amount>        — добавить расход
                          set_budget <category> <limit>      — установить бюджет
                          update_budget <category> <limit>   - обновить бюджет
                          remove_budget <category>           - удалить бюджет
                          balance                            — показать суммы (доход/расход/баланс)
                          cat_stat <category>                — статистика по категории
                          get_budgets                        — бюджеты + остатки
                          report_budgets                     — сформировать отчет по бюджету
                          save_txt                           — сохранить бюджет в формате txt
                          save_json                          — сохранить бюджет в формате json
                        """);
    }
}
