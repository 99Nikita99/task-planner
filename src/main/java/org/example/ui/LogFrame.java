package org.example.ui;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class LogFrame extends JFrame {

    private static final Logger logger = LoggerFactory.getLogger(LogFrame.class);

    private JTextArea textArea;
    private JTextField searchField;

    public LogFrame() {
        logger.info("Открыто окно просмотра логов");

        setTitle("Журнал действий пользователей");
        setSize(950, 650);
        setLocationRelativeTo(null);

        initUI();
        loadLogs();

        setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        textArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(textArea);
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton searchBtn = new JButton("Поиск");
        JButton refreshBtn = new JButton("Обновить");

        searchBtn.addActionListener(e -> searchLogs());
        refreshBtn.addActionListener(e -> loadLogs());

        JPanel buttons = new JPanel();
        buttons.add(searchBtn);
        buttons.add(refreshBtn);

        topPanel.add(new JLabel("Поиск:"), BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);
        topPanel.add(buttons, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadLogs() {
        logger.info("Загрузка логов из файла info.log");
        try {
            List<String> lines = Files.readAllLines(Paths.get("logs/info.log"));

            StringBuilder sb = new StringBuilder();

            for (String line : lines) {
                sb.append(line).append("\n");
            }

            textArea.setText(sb.toString());
            textArea.setCaretPosition(textArea.getDocument().getLength());
            logger.info("Логи успешно загружены, строк: {}", lines.size());

        } catch (IOException e) {
            logger.error("Ошибка загрузки журнала info.log", e);
            JOptionPane.showMessageDialog(this, "Ошибка загрузки журнала");
        }
    }

    private void searchLogs() {
        String query = searchField.getText().trim().toLowerCase();

        if (query.isEmpty()) {
            logger.warn("Попытка поиска с пустым запросом — загружается весь лог");
            loadLogs();
            return;
        }

        logger.info("Поиск в логах: '{}'", query);

        try {
            List<String> lines = Files.readAllLines(Paths.get("logs/info.log"));
            StringBuilder sb = new StringBuilder();

            int found = 0;

            for (String line : lines) {
                if (line.toLowerCase().contains(query)) {
                    sb.append(line).append("\n");
                    found++;
                }
            }

            textArea.setText(sb.toString());

            logger.info("Поиск завершён, найдено строк: {}", found);
        } catch (IOException e) {
            logger.error("Ошибка поиска в журнале", e);
            JOptionPane.showMessageDialog(this, "Ошибка поиска в журнале");
        }
    }
}