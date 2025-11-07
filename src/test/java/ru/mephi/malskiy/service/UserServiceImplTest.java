package ru.mephi.malskiy.service;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.mephi.malskiy.model.CategoryType;
import ru.mephi.malskiy.model.Transaction;
import ru.mephi.malskiy.model.User;
import ru.mephi.malskiy.model.Wallet;
import ru.mephi.malskiy.util.WalletPersistenceGson;

class UserServiceImplTest {

    private UserServiceImpl service;
    private Path walletDir;

    @BeforeEach
    void setUp() throws IOException {
        service = new UserServiceImpl();
        walletDir = Paths.get("wallet");
        Files.createDirectories(walletDir);

        try (var ds = Files.newDirectoryStream(walletDir, "*.wallet.json")) {
            for (Path p : ds) {
                Files.deleteIfExists(p);
            }
        }
    }

    @Test
    void registerUser_success() {
        User user = new User("kirill", "123");
        User saved = service.registerUser(user);

        assertEquals("kirill", saved.getLogin());
        assertThrows(IllegalStateException.class, () -> service.registerUser(new User("kirill", "1")));
    }

    @Test
    void authUser_userNotFound_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.authUser("kirill", "123"));
    }

    @Test
    void authUser_wrongPassword_throws() {
        service.registerUser(new User("kirill", "123"));
        assertThrows(IllegalArgumentException.class, () -> service.authUser("kirill", "321"));
    }

    @Test
    void logout_withoutLogin_throws() {
        assertThrows(IllegalStateException.class, service::logout);
    }

    @Test
    void logout_afterLogin_clearsCurrentUser() {
        service.registerUser(new User("kirill", "123"));
        service.authUser("kirill", "123");

        service.logout();
        assertThrows(IllegalStateException.class, service::getUser); // после logout пользователя нет
    }

    @Test
    void getUser_afterLogin_returnsCurrentUser() {
        service.registerUser(new User("kirill", "123"));
        User authed = service.authUser("kirill", "123");

        User current = service.getUser();
        assertSame(authed, current);
        assertEquals("kirill", current.getLogin());
    }

    @Test
    void load_returnsEmptyWallet_whenFileDoesNotExist_andPrintsMessage() throws Exception {
        String login = "kirill";
        Path file = walletDir.resolve(login + ".wallet.json");
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outBuf));
        try {
            Wallet w = WalletPersistenceGson.load(file);
            assertNotNull(w);
            assertTrue(w.getTransactionList().isEmpty());
            assertTrue(w.getBudgetBook().getCategories().isEmpty());

            String out = outBuf.toString();
            assertTrue(out.contains("Файл с данными о кошельке пользователя не найден"));
        }
        finally {
            System.setOut(originalOut);
        }
    }

    @Test
    void authUser_success_loadsWalletFromFile() throws Exception {
        String login = "kirill";
        String pwd = "123";
        service.registerUser(new User(login, pwd));

        Wallet wallet = new Wallet();
        wallet.addBudget("еда", new BigDecimal("200.00"));
        wallet.addTransactional(new Transaction("еда", new BigDecimal("50.00"), CategoryType.EXPENSE));
        wallet.addTransactional(
                new Transaction("зарплата", new BigDecimal("1000.00"), CategoryType.INCOME));

        Path file = walletDir.resolve(login + ".wallet.json");
        WalletPersistenceGson.save(wallet, file);

        User authed = service.authUser(login, pwd);

        Wallet loaded = authed.getWallet();

        assertEquals(new BigDecimal("200.00"), loaded.getBudget("еда"));
        assertEquals(2, loaded.getTransactionList().size());

        assertTrue(
                loaded.getTransactionList().stream()
                        .anyMatch(
                                t -> t.getCategoryType() == CategoryType.EXPENSE
                                        && t.getCategory().equals("еда")
                                        && t.getAmount().compareTo(new BigDecimal("50.00")) == 0));

        assertTrue(
                loaded.getTransactionList().stream()
                        .anyMatch(
                                t -> t.getCategoryType() == CategoryType.INCOME
                                        && t.getCategory().equals("зарплата")
                                        && t.getAmount().compareTo(new BigDecimal("1000.00")) == 0));
    }
}
