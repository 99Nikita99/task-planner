package org.example;

import com.fasterxml.jackson.core.type.TypeReference;
import org.example.model.Task;
import org.example.model.User;
import org.example.repository.JsonRepository;
import org.example.service.TaskService;
import org.example.service.UserService;
import org.example.ui.LoginFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        logger.info("запуск программы");
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {logger.info("завершение работы программы");}));
        try {
            JsonRepository repository = new JsonRepository();
            UserService userService = new UserService();
            List<User> users = repository.loadFromFile("users.json", new TypeReference<List<User>>() {});

            if (users != null) {
                userService.setUsers(users);
            }

            TaskService taskService = new TaskService();

            List<Task> tasks = repository.loadFromFile("tasks.json", new TypeReference<List<Task>>() {});

            if (tasks != null) {
                taskService.setTasks(tasks);
            }

            new LoginFrame(userService, taskService);

            logger.info("открыто окно авторизации");

        } catch (Exception e) {

            logger.error("критическая ошибка запуска программы", e);
        }
    }
}