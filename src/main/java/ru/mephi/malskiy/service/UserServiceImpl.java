package ru.mephi.malskiy.service;

import ru.mephi.malskiy.model.User;
import ru.mephi.malskiy.model.Wallet;
import ru.mephi.malskiy.storage.UserStorage;

import java.math.BigDecimal;
import java.util.Optional;

public class UserServiceImpl implements UserService{
    UserStorage storage = new UserStorage();
    User currentUser;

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
        currentUser = null;
    }

    @Override
    public Wallet getWallet() {
        return getUser().getWallet();
    }
}
