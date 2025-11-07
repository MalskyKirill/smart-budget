package ru.mephi.malskiy;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SmartBudgetAppTest {

    private InputStream originalIn;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() {
        originalIn = System.in;
        originalOut = System.out;
    }

    @AfterEach
    void tearDown() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    @Test
    void helpCommand_beforeAuth_printsLoginHelp() {
        String output = runApp(List.of("help", "exit"));

        assertTrue(output.contains("Доступные команды:"));
        assertTrue(output.contains("reg <login> <password>             — регистрация"));
        assertTrue(output.contains("auth <login> <password>            — вход в учетную запись"));
        assertTrue(output.contains("exit                               — выход из приложения"));
    }

    @Test
    void incomeFlow_afterAuth_updatesBalance() throws IOException {
        String login = "kirill";
        Path walletFile = Path.of("wallet", login + ".wallet.json");

        deleteIfExists(walletFile);

        String output;
        try {
            output = runApp(
                    List.of(
                            "reg",
                            login,
                            "123",
                            "auth",
                            login,
                            "123",
                            "income",
                            "зарплата",
                            "100.50",
                            "balance",
                            "logout",
                            "exit"));
        }
        finally {
            deleteIfExists(walletFile);
            Path walletDir = walletFile.getParent();
            if (walletDir != null && Files.isDirectory(walletDir) && isDirectoryEmpty(walletDir)) {
                Files.delete(walletDir);
            }
        }

        assertTrue(output.contains("Пользователь зарегистрирован."));
        assertTrue(output.contains("Пользователь вошел в систему."));
        assertTrue(output.contains("Добавлен доход в категорию зарплата"));
        assertTrue(output.contains("Доход: 100.50, Расход: 0.00, Баланс: 100.50"));
    }

    private void deleteIfExists(Path path) throws IOException {
        if (path != null && Files.exists(path)) {
            Files.delete(path);
        }
    }

    private boolean isDirectoryEmpty(Path dir) throws IOException {
        try (var stream = Files.list(dir)) {
            return stream.findAny().isEmpty();
        }
    }

    private String runApp(List<String> inputs) {
        String joined = String.join(System.lineSeparator(), inputs) + System.lineSeparator();
        ByteArrayInputStream in = new ByteArrayInputStream(joined.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setIn(in);
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
        try {
            SmartBudgetApp.main(new String[0]);
        }
        finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return out.toString(StandardCharsets.UTF_8);
    }
}
