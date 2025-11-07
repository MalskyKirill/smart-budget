package ru.mephi.malskiy.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Objects;
import ru.mephi.malskiy.model.BudgetBook;
import ru.mephi.malskiy.model.Wallet;
import ru.mephi.malskiy.model.WalletSnapshot;

public final class WalletPersistenceGson {
    public static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDataTimeAdapter())
            .serializeNulls()
            .setPrettyPrinting()
            .create();

    public static void save(Wallet wallet, Path path) throws IOException {
        Objects.requireNonNull(wallet, "wallet");
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        WalletSnapshot walletSnapshot = new WalletSnapshot(
                new LinkedHashMap<>(wallet.getBudgetBook().asMap()),
                new ArrayList<>(wallet.getTransactionList()));
        Files.writeString(path, GSON.toJson(walletSnapshot));
    }

    public static Wallet load(Path path) throws IOException {
        Wallet wallet = new Wallet();
        if (path == null || !Files.exists(path)) {
            System.out.println("Файл с данными о кошельке пользователя не найден");
            return wallet;
        }

        String json = Files.readString(path);
        WalletSnapshot walletSnapshot = GSON.fromJson(json, WalletSnapshot.class);

        BudgetBook budgetBook = new BudgetBook();
        if (walletSnapshot.budgets() != null) {
            for (var e : walletSnapshot.budgets().entrySet()) {
                budgetBook.addBudget(e.getKey(), e.getValue());
            }
        }
        wallet.setBudgetBook(budgetBook);

        if (walletSnapshot.transactions() != null) {
            wallet.setTransactionList(walletSnapshot.transactions());
        }

        return wallet;
    }
}
