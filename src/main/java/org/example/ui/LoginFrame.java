package org.example.ui;

import org.example.service.TaskService;
import org.example.service.UserService;
import org.example.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private static final Logger logger = LoggerFactory.getLogger(LoginFrame.class);
    private final UserService userService;
    private final TaskService taskService;

    private JTextField loginField;
    private JPasswordField passwordField;

    public LoginFrame(UserService userService, TaskService taskService) {
        this.userService = userService;
        this.taskService = taskService;

        setTitle("Авторизация");
        setSize(450, 280);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        initUI();

        setVisible(true);
    }

    private void initUI() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(20, 30, 20, 30));

        Font font = new Font("Arial", Font.PLAIN, 16);

        JPanel loginPanel = new JPanel(new BorderLayout(10, 10));

        JLabel loginLabel = new JLabel("Логин:");
        loginLabel.setPreferredSize(new Dimension(100, 30));

        loginField = new JTextField();
        loginField.setFont(font);
        loginField.setPreferredSize(new Dimension(250, 32));
        loginField.setMaximumSize(new Dimension(250, 32));
        loginField.setColumns(20);

        loginPanel.add(loginLabel, BorderLayout.WEST);
        loginPanel.add(loginField, BorderLayout.CENTER);

        JPanel passPanel = new JPanel(new BorderLayout(10, 10));
        JLabel passLabel = new JLabel("Пароль:");
        passLabel.setPreferredSize(new Dimension(100, 30));

        passwordField = new JPasswordField();
        passwordField.setFont(font);
        passwordField.setPreferredSize(new Dimension(250, 32));
        passwordField.setMaximumSize(new Dimension(250, 32));
        passwordField.setColumns(20);

        passPanel.add(passLabel, BorderLayout.WEST);
        passPanel.add(passwordField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton loginBtn = new JButton("Войти");
        JButton registerBtn = new JButton("Регистрация");

        loginBtn.setPreferredSize(new Dimension(140, 35));
        registerBtn.setPreferredSize(new Dimension(140, 35));

        loginBtn.addActionListener(e -> login());
        registerBtn.addActionListener(e -> new RegisterFrame(userService));

        buttonPanel.add(loginBtn);
        buttonPanel.add(registerBtn);

        root.add(loginPanel);
        root.add(Box.createVerticalStrut(15));
        root.add(passPanel);
        root.add(Box.createVerticalStrut(25));
        root.add(buttonPanel);

        add(root);
    }

    private void login() {
        String login = loginField.getText();
        String password = new String(passwordField.getPassword());

        logger.info("попытка входа пользователя: {}", login);

        boolean success = userService.login(login, password);

        if (success) {
            logger.info("пользователь успешно авторизован: {}", login);
            JOptionPane.showMessageDialog(this, "Успешный вход!");

            dispose();
            new MainFrame(userService, taskService);

        } else {
            logger.warn("ошибка авторизации пользователя: {}", login);

            JOptionPane.showMessageDialog(this, "Неверный логин или пароль", "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

}