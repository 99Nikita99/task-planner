package org.example.service;

import org.example.model.User;
import org.example.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private List<User> users = new ArrayList<>();
    private User currentUser;

    public void setUsers(List<User> users) {
        this.users = users;
        logger.info("загружено пользователей: {}", users.size());
    }

    public boolean login(String username, String password) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                boolean ok = PasswordUtil.checkPassword(password, user.getPasswordHash());
                if (ok) {
                    currentUser = user;
                    logger.info("успешный вход пользователя: {}", username);
                    return true;
                }
            }
        }
        logger.warn("неудачная попытка входа: {}", username);
        return false;
    }

    public User getCurrentUser() {
        return currentUser;
    }

}