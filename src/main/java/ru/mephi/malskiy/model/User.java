package ru.mephi.malskiy.model;

import java.util.Objects;

public class User {
    private String login;
    private String password;
    private Wallet wallet;

    public User(String login, String password) {
        this.login = login;
        this.password = password;
        this.wallet = new Wallet();
    }

    public Wallet getWallet() {
        return wallet;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

}
