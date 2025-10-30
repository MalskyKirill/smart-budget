package ru.mephi.malskiy;

import ru.mephi.malskiy.model.User;
import ru.mephi.malskiy.service.UserService;
import ru.mephi.malskiy.service.UserServiceImpl;

public class SmartBudgetApp {
    public static void main(String[] args) {
        UserService service = new UserServiceImpl();

        User user = service.registerUser(new User("1", "2"));

        System.out.println(user);
        System.out.println(service.authUser("1", "2"));
        System.out.println(service.getUser());
        service.logout();
        System.out.println(service.authUser("1", "1"));
    }
}
