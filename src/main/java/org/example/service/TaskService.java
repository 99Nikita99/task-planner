package org.example.service;

import org.example.model.Task;
import org.example.repository.JsonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class TaskService {

    private static final Logger logger = LoggerFactory.getLogger(TaskService.class);

    private final JsonRepository repository = new JsonRepository();

    private List<Task> tasks = new ArrayList<>();

    private static final String FILE = "tasks.json";

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
        logger.info("загружено задач из файла: {}", tasks.size());
    }

    public List<Task> getAll() {
        return tasks;
    }

    public List<Task> getTasksByOwner(String owner) {
        List<Task> result = new ArrayList<>();

        for (Task t : tasks) {
            if (t.getOwner().equals(owner)) {
                result.add(t);
            }
        }
        logger.info("получен список задач пользователя: {}, количество: {}", owner, result.size());
        return result;
    }

    public void add(Task task) {
        tasks.add(task);
        logger.info("добавлена новая задача: {} (владелец: {})", task.getTitle(), task.getOwner());
        save();
    }

    public void delete(Task task) {
        tasks.remove(task);
        logger.info("удалена задача: {} (владелец: {})", task.getTitle(), task.getOwner());
        save();
    }

    public void update(Task oldTask, Task newTask) {
        int index = tasks.indexOf(oldTask);
        if (index != -1) {

            tasks.set(index, newTask);

            logger.info("обновлена задача: {} (владелец: {})", newTask.getTitle(), newTask.getOwner());
            save();

        } else {
            logger.warn("попытка обновления несуществующей задачи: {}", oldTask.getTitle());
        }
    }

    private void save() {
        try {
            repository.saveToFile(FILE, tasks);

            logger.info("сохранение задач в файл выполнено успешно ({} записей)", tasks.size());
        } catch (Exception e) {

            logger.error("ошибка сохранения задач в файл {}", FILE, e);
        }
    }

    public Task findByTitleAndOwner(String title, String owner) {
        for (Task task : tasks) {
            if (task.getTitle().equals(title)
                    && task.getOwner().equals(owner)) {
                return task;
            }
        }
        logger.warn("задача не найдена: title={}, owner={}", title, owner);
        return null;
    }
}