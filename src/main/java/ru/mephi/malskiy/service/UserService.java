package ru.mephi.malskiy.service;

import ru.mephi.malskiy.model.User;

public interface UserService {

    User authUser(String login, String password);

    User registerUser(User user);

    User getUser();
    void logout();

}
