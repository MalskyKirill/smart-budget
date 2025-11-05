package ru.mephi.malskiy.service;

import ru.mephi.malskiy.model.User;
import ru.mephi.malskiy.model.Wallet;
import ru.mephi.malskiy.storage.UserStorage;
import ru.mephi.malskiy.util.WalletPersistenceGson;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Optional;

public class UserServiceImpl implements UserService{
    private UserStorage storage = new UserStorage();
    private User currentUser;
    private final Path dataDir = java.nio.file.Paths.get("wallet");

    @Override
    public User authUser(String login, String password) {
        if (currentUser != null) {
            throw new IllegalStateException("В системе уже есть зарегистрированый пользователь");
        }

        User user = Optional.ofNullable(storage.userStorage.get(login))
            .orElseThrow(() -> new IllegalArgumentException("Пользователь в хранилище не найден"));

        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Пароль не верен");
        }

        try {
            Wallet loadWallet = WalletPersistenceGson.load(walletFile(user.getLogin()));
            user.getWallet().setBudgetBook(loadWallet.getBudgetBook());
            user.getWallet().setTransactionList(loadWallet.getTransactionList());
        } catch (IOException e) {
            throw new RuntimeException("Не удалось загрузить кошелек пользователя" + e);
        }

        currentUser = user;
        return user;
    }

    @Override
    public User registerUser(User user) {
        if (storage.userStorage.containsKey(user.getLogin())){
            throw new IllegalStateException("Пользователь уже создан");
        }

        storage.userStorage.put(user.getLogin(), user);
        return user;
    }

    @Override
    public User getUser() {
        if (currentUser == null) {
            throw new IllegalStateException("В системе нет зарегистрированого пользователя");
        }

        return currentUser;
    }

    @Override
    public void logout() {
        if (currentUser == null) {
            throw new IllegalStateException("В системе нет зарегистрированого пользователя");
        }
        currentUser = null;
    }

    @Override
    public Wallet getWallet() {
        return getUser().getWallet();
    }

    @Override
    public void saveCurrentUserWallet() throws IOException {
        if(currentUser != null) {
            WalletPersistenceGson.save(currentUser.getWallet(), walletFile(currentUser.getLogin()));
        }
    }

    private Path walletFile(String login) {
        return dataDir.resolve(login + ".wallet.gson");
    }
}
