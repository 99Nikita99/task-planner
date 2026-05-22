package org.example.ui;

import org.example.model.Priority;
import org.example.model.Task;
import org.example.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class EditTaskDialog extends JDialog {

    private static final Logger logger = LoggerFactory.getLogger(EditTaskDialog.class);

    private final TaskService taskService;
    private final Task oldTask;
    private final Runnable onSuccess;

    private JTextField titleField;
    private JTextArea descriptionArea;
    private JTextField dateField;
    private JComboBox<Priority> priorityBox;
    private JCheckBox completedBox;
    private JSpinner hoursSpinner;

    public EditTaskDialog(JFrame parent, TaskService taskService, Task oldTask, Runnable onSuccess) {
        super(parent, "Редактирование задачи", true);

        this.taskService = taskService;
        this.oldTask = oldTask;
        this.onSuccess = onSuccess;

        logger.info("открыто окно редактирования задачи: {}", oldTask.getTitle());

        setSize(500, 420);
        setLocationRelativeTo(parent);
        setResizable(false);

        initUI();

        setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));

        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Font font = new Font("Arial", Font.PLAIN, 16);

        titleField = new JTextField(oldTask.getTitle());
        titleField.setFont(font);

        descriptionArea = new JTextArea(oldTask.getDescription());
        descriptionArea.setFont(font);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JScrollPane scroll = new JScrollPane(descriptionArea);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        dateField = new JTextField(oldTask.getDeadline().toString());
        dateField.setFont(font);

        priorityBox = new JComboBox<>(Priority.values());
        priorityBox.setSelectedItem(oldTask.getPriority());
        priorityBox.setFont(font);

        completedBox = new JCheckBox("Выполнено");
        completedBox.setFont(font);
        completedBox.setSelected(oldTask.isCompleted());

        hoursSpinner = new JSpinner(new SpinnerNumberModel(oldTask.getSpentHours(), 0, 1000, 1));
        hoursSpinner.setFont(font);

        form.add(new JLabel("Название"));
        form.add(titleField);

        form.add(new JLabel("Описание"));
        form.add(scroll);

        form.add(new JLabel("Дата (YYYY-MM-DD)"));
        form.add(dateField);

        form.add(new JLabel("Приоритет"));
        form.add(priorityBox);

        form.add(new JLabel("Статус"));
        form.add(completedBox);

        form.add(new JLabel("Затрачено часов"));
        form.add(hoursSpinner);

        JButton saveBtn = new JButton("Сохранить");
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
                logger.warn("попытка сохранить задачу с пустыми полями");
                JOptionPane.showMessageDialog(this, "Заполните все поля");
                return;
            }

            Task updatedTask = new Task(title, description, LocalDate.parse(date), (Priority) priorityBox.getSelectedItem(), completedBox.isSelected(), oldTask.getOwner(), (Integer) hoursSpinner.getValue());

            taskService.update(oldTask, updatedTask);
            logger.info("задача успешно изменена: {}", updatedTask.getTitle());

            onSuccess.run();

            dispose();
        } catch (Exception e) {
            logger.error("ошибка редактирования задачи", e);
            JOptionPane.showMessageDialog(this, "Ошибка ввода данных\nФормат даты: YYYY-MM-DD", "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
}