package org.example.ui;

import org.example.model.Priority;
import org.example.model.Task;
import org.example.service.TaskService;
import org.example.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class AddTaskDialog extends JDialog {

    private static final Logger logger = LoggerFactory.getLogger(AddTaskDialog.class);

    private final TaskService taskService;
    private final UserService userService;
    private final Runnable onSuccess;

    private JTextField titleField;
    private JTextArea descriptionArea;
    private JTextField dateField;
    private JComboBox<Priority> priorityBox;
    private JSpinner hoursSpinner;

    public AddTaskDialog(JFrame parent, TaskService taskService, UserService userService, Runnable onSuccess) {

        super(parent, "Добавление задачи", true);

        this.taskService = taskService;
        this.userService = userService;
        this.onSuccess = onSuccess;

        logger.info("открыто окно добавления новой задачи");

        setSize(500, 420);
        setLocationRelativeTo(parent);
        setResizable(false);
        initUI();
        setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));

        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Font font = new Font("Arial", Font.PLAIN, 16);

        titleField = new JTextField();
        titleField.setFont(font);

        descriptionArea = new JTextArea();
        descriptionArea.setFont(font);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JScrollPane scroll = new JScrollPane(descriptionArea);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        dateField = new JTextField();
        dateField.setFont(font);

        priorityBox = new JComboBox<>(Priority.values());
        priorityBox.setFont(font);

        hoursSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 1000, 1));
        hoursSpinner.setFont(font);

        form.add(new JLabel("Название"));
        form.add(titleField);

        form.add(new JLabel("Описание"));
        form.add(scroll);

        form.add(new JLabel("Дата (YYYY-MM-DD)"));
        form.add(dateField);

        form.add(new JLabel("Приоритет"));
        form.add(priorityBox);

        form.add(new JLabel("Затрачено часов"));
        form.add(hoursSpinner);

        JButton saveBtn = new JButton("Добавить");

        JButton cancelBtn = new JButton("Отмена");

        saveBtn.setFont(font);
        cancelBtn.setFont(font);

        saveBtn.addActionListener(e -> save());
        cancelBtn.addActionListener(e -> dispose());

        JPanel buttons = new JPanel();
        buttons.add(saveBtn);
        buttons.add(cancelBtn);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void save() {
        try {
            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            String date = dateField.getText().trim();

            if (title.isEmpty() || description.isEmpty() || date.isEmpty()) {
                logger.warn("попытка добавить задачу с пустыми полями");
                JOptionPane.showMessageDialog(this, "Заполните все поля");
                return;
            }

            Task task = new Task(title, description, LocalDate.parse(date), (Priority) priorityBox.getSelectedItem(), false, userService.getCurrentUser().getUsername(), (Integer) hoursSpinner.getValue());
            taskService.add(task);

            logger.info("новая задача успешно добавлена: {}", task.getTitle());

            onSuccess.run();
            dispose();

        } catch (Exception e) {
            logger.error("ошибка добавления задачи", e);
            JOptionPane.showMessageDialog(this, "Ошибка ввода данных\n" + "Формат даты: YYYY-MM-DD", "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
}