package org.example.model;

public enum Priority {

    LOW("низкий"),
    MEDIUM("средний"),
    HIGH("высокий");

    private final String title;

    Priority(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    @Override
    public String toString() {
        return title;
    }
}