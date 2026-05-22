package org.example.model;

import java.time.LocalDate;

public class Task {

    private String title;
    private String description;
    private LocalDate deadline;
    private Priority priority;
    private boolean completed;
    private String owner;

    private int spentHours;

    public Task() {
    }

    public Task(String title, String description, LocalDate deadline, Priority priority, boolean completed, String owner, int spentHours) {
        this.title = title;
        this.description = description;
        this.deadline = deadline;
        this.priority = priority;
        this.completed = completed;
        this.owner = owner;
        this.spentHours = spentHours;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public Priority getPriority() {
        return priority;
    }

    public boolean isCompleted() {
        return completed;
    }

    public String getOwner() {
        return owner;
    }

    public int getSpentHours() {
        return spentHours;
    }

    public void setSpentHours(int spentHours) {
        this.spentHours = spentHours;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }
}