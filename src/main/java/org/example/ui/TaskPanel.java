package org.example.ui;

import org.example.model.Task;
import org.example.report.TaskPDFReport;
import org.example.service.TaskService;
import org.example.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import javax.swing.table.DefaultTableCellRenderer;
import java.time.temporal.ChronoUnit;
import java.time.LocalDate;

public class TaskPanel extends JPanel {
    private static final Logger logger = LoggerFactory.getLogger(TaskPanel.class);

    private final TaskService taskService;
    private final UserService userService;

    private JTable table;
    private DefaultTableModel model;

    public TaskPanel(TaskService taskService, UserService userService) {
        logger.info("инициализация панели задач для текущего пользователя");
        this.taskService = taskService;
        this.userService = userService;

        setLayout(new BorderLayout(10, 10));

        initTable();
        initButtons();

        loadData();
    }

    private void initTable() {

        model = new DefaultTableModel(new Object[]{"Название", "Описание", "Дедлайн", "Приоритет", "Статус", "Часы"}, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);

        table.setRowHeight(30);

        table.setFont(new Font("Arial", Font.PLAIN, 16));

        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 16));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                try {
                    LocalDate deadline = LocalDate.parse(table.getValueAt(row, 2).toString());
                    String status = table.getValueAt(row, 4).toString();

                    if (status.equals("Выполнено")) {
                        c.setBackground(new Color(167, 224, 116));
                    } else {
                        long days = ChronoUnit.DAYS.between(LocalDate.now(), deadline);
                        if (days <= 3) {
                            c.setBackground(new Color(255, 120, 120));
                        }
                        else if (days <= 7) {
                            c.setBackground(new Color(255, 255, 170));
                        }
                        else {

                            c.setBackground(new Color(255,255,255));
                        }
                    }

                    if (isSelected) {
                        c.setBackground(table.getSelectionBackground());
                    }

                } catch (Exception e) {
                    logger.error("ошибка отображения цвета дедлайна", e);
                    c.setBackground(Color.WHITE);
                }
                return c;
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
        logger.info("таблица задач успешно инициализирована");
    }

    private void initButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        Font font = new Font("Arial", Font.PLAIN, 15);

        JButton addBtn = new JButton("Добавить");
        JButton editBtn = new JButton("Редактировать");
        JButton deleteBtn = new JButton("Удалить");
        JButton doneBtn = new JButton("Выполнено");
        JButton reportBtn = new JButton("Отчёт по задаче");
        JButton reportAllBtn = new JButton("Отчёт по всем");
        JButton logButton = new JButton("Журнал действий");

        addBtn.setFont(font);
        editBtn.setFont(font);
        deleteBtn.setFont(font);
        doneBtn.setFont(font);
        reportBtn.setFont(font);
        reportAllBtn.setFont(font);
        logButton.setFont(font);

        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> onDelete());
        doneBtn.addActionListener(e -> onDone());
        reportBtn.addActionListener(e -> onReport());
        reportAllBtn.addActionListener(e -> onReportAll());
        logButton.addActionListener(e -> new LogFrame());

        panel.add(addBtn);
        panel.add(editBtn);
        panel.add(deleteBtn);
        panel.add(doneBtn);
        panel.add(reportBtn);
        panel.add(reportAllBtn);
        panel.add(logButton);

        add(panel, BorderLayout.SOUTH);

        logger.info("панель кнопок управления задачами загружена");
    }

    private void loadData() {
        model.setRowCount(0);

        String currentUser = userService.getCurrentUser().getUsername();

        List<Task> tasks = taskService.getTasksByOwner(currentUser);

        for (Task t : tasks) {
            model.addRow(new Object[]{t.getTitle(), t.getDescription(), t.getDeadline(), t.getPriority(), t.isCompleted() ? "Выполнено" : "Не выполнено", t.getSpentHours()});
        }
        logger.info("список задач обновлён для пользователя: {}", currentUser);
    }

    private Task getSelectedTask() {
        int row = table.getSelectedRow();

        if (row == -1) {
            logger.warn("попытка действия без выбора задачи");

            JOptionPane.showMessageDialog(this, "Выберите задачу");
            return null;
        }
        String title = model.getValueAt(row, 0).toString();
        String owner = userService.getCurrentUser().getUsername();

        return taskService.findByTitleAndOwner(title, owner);
    }

    private void onAdd() {
        logger.info("открытие окна добавления новой задачи");

        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        new AddTaskDialog(parent, taskService, userService, this::loadData);
    }

    private void onEdit() {
        Task task = getSelectedTask();
        if (task == null) return;

        logger.info("открытие редактирования задачи: {}", task.getTitle());

        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);

        new EditTaskDialog(parent, taskService, task, this::loadData);
    }

    private void onDelete() {
        Task task = getSelectedTask();
        if (task == null) return;

        int result = JOptionPane.showConfirmDialog(this, "Удалить задачу?", "Подтверждение", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {

            taskService.delete(task);

            logger.info("удаление задачи: {}", task.getTitle());

            loadData();
        }
    }

    private void onDone() {
        Task task = getSelectedTask();
        if (task == null) return;

        task.setCompleted(true);

        logger.info("задача отмечена как выполненная: {}", task.getTitle());

        loadData();
    }

    private void onReport() {
        Task task = getSelectedTask();
        if (task == null) return;

        logger.info("формирование отчёта по задаче: {}", task.getTitle());

        try {

            String path = System.getProperty("user.dir") + "/report_task_" + task.getTitle().replaceAll("\\s+", "_") + ".pdf";

            new TaskPDFReport().generateSingleReport(task, path);

            logger.info("отчёт по задаче сохранён: {}", path);

            JOptionPane.showMessageDialog(this, "Отчёт сохранён:\n" + path);

        } catch (Exception e) {
            logger.error("ошибка создания отчёта по задаче", e);
        }
    }

    private void onReportAll() {
        String owner = userService.getCurrentUser().getUsername();

        logger.info("формирование общего отчёта пользователя: {}", owner);

        try {
            String path = System.getProperty("user.dir") + "/report_user_" + owner + ".pdf";

            new TaskPDFReport().generateListReport(taskService.getTasksByOwner(owner), path);

            logger.info("общий отчёт пользователя сохранён: {}", path);

            JOptionPane.showMessageDialog(this, "Отчёт сохранён:\n" + path);

        } catch (Exception e) {

            logger.error("ошибка создания общего отчёта", e);
        }
    }
}