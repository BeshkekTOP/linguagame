package com.example.linguagame.models;

public class Lesson {
    private int id;
    private String title;
    private String description;
    private String difficulty;
    private String level;
    private int order;

    // Конструктор для полной версии урока
    public Lesson(int id, String title, String description, String difficulty, String level, int order) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.level = level;
        this.order = order;
    }

    // Конструктор для базовой версии урока
    public Lesson(int id, String title, String description, String difficulty) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.level = "beginner"; // значение по умолчанию
        this.order = 0; // значение по умолчанию
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getLevel() {
        return level;
    }

    public int getOrder() {
        return order;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public void setOrder(int order) {
        this.order = order;
    }
} 