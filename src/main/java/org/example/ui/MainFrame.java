package org.example.ui;

import org.example.service.TaskService;
import org.example.service.UserService;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame(UserService userService, TaskService taskService) {

        setTitle("Планировщик задач");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        add(new TaskPanel(taskService, userService), BorderLayout.CENTER);

        setVisible(true);
    }
}