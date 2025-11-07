package ru.mephi.malskiy.service;

import java.io.IOException;
import ru.mephi.malskiy.model.User;
import ru.mephi.malskiy.model.Wallet;

public interface UserService {
    User authUser(String login, String password);

    User registerUser(User user);

    User getUser();

    void logout();

    Wallet getWallet();

    void saveCurrentUserWallet() throws IOException;
}
