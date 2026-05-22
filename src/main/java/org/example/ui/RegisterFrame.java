package org.example.ui;

import com.fasterxml.jackson.core.type.TypeReference;
import org.example.model.User;
import org.example.repository.JsonRepository;
import org.example.service.TaskService;
import org.example.service.UserService;
import org.example.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class RegisterFrame extends JFrame {
    private static final Logger logger = LoggerFactory.getLogger(RegisterFrame.class);

    private JTextField loginField;
    private JPasswordField passwordField;

    private final JsonRepository repository = new JsonRepository();
    private final UserService userService;

    public RegisterFrame(UserService userService) {
        logger.info("открыто окно регистрации");

        this.userService = userService;

        setTitle("Регистрация");
        setSize(450, 280);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        initUI();
        setVisible(true);
    }

    private void initUI() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        Font font = new Font("Arial", Font.PLAIN, 16);

        JLabel loginLabel = new JLabel("Логин:");

        loginField = new JTextField();
        loginField.setFont(font);
        loginField.setMaximumSize(new Dimension(300, 30));
        loginField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLabel = new JLabel("Пароль:");

        passwordField = new JPasswordField();
        passwordField.setFont(font);
        passwordField.setMaximumSize(new Dimension(300, 30));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton registerBtn = new JButton("Зарегистрироваться");

        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.addActionListener(e -> register());

        root.add(loginLabel);
        root.add(Box.createVerticalStrut(5));
        root.add(loginField);
        root.add(Box.createVerticalStrut(15));

        root.add(passLabel);
        root.add(Box.createVerticalStrut(5));
        root.add(passwordField);
        root.add(Box.createVerticalStrut(20));
        root.add(registerBtn);

        add(root);
    }

    private void register() {
        try {
            String login = loginField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (login.isEmpty() || password.isEmpty()) {
                logger.warn("попытка регистрации с пустыми полями");
                JOptionPane.showMessageDialog(this, "заполните все поля", "ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            List<User> users = repository.loadFromFile("users.json", new TypeReference<List<User>>() {});
            if (users == null) {
                users = new ArrayList<>();
            }
            for (User u : users) {
                if (u.getUsername().equals(login)) {
                    logger.warn("попытка регистрации существующего пользователя: {}", login);
                    JOptionPane.showMessageDialog(this, "пользователь уже существует", "ошибка", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            User newUser = new User(login, PasswordUtil.hashPassword(password));

            users.add(newUser);
            repository.saveToFile("users.json", users);

            userService.setUsers(users);
            logger.info("успешная регистрация пользователя: {}", login);
            JOptionPane.showMessageDialog(this, "регистрация успешна");

            dispose();

        } catch (Exception e) {
            logger.error("ошибка регистрации пользователя", e);
            JOptionPane.showMessageDialog(this, "ошибка системы при регистрации", "ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
}