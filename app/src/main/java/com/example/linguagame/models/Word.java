package com.example.linguagame.models;

public class Word {
    private int id;
    private String word;
    private String translation;
    private int lessonId;

    public Word(int id, String word, String translation, int lessonId) {
        this.id = id;
        this.word = word;
        this.translation = translation;
        this.lessonId = lessonId;
    }

    // Getters
    public int getId() { return id; }
    public String getWord() { return word; }
    public String getTranslation() { return translation; }
    public int getLessonId() { return lessonId; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setWord(String word) { this.word = word; }
    public void setTranslation(String translation) { this.translation = translation; }
    public void setLessonId(int lessonId) { this.lessonId = lessonId; }
} 