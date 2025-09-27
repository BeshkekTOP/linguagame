package com.example.linguagame.models;

public class Achievement {
    private final String id;
    private final String title;
    private final String description;
    private final int imageResId;
    private final boolean isUnlocked;
    private final int progress;
    private final int maxProgress;

    public Achievement(String id, String title, String description, int imageResId, 
                      boolean isUnlocked, int progress, int maxProgress) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.imageResId = imageResId;
        this.isUnlocked = isUnlocked;
        this.progress = progress;
        this.maxProgress = maxProgress;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getImageResId() { return imageResId; }
    public boolean isUnlocked() { return isUnlocked; }
    public int getProgress() { return progress; }
    public int getMaxProgress() { return maxProgress; }

    public float getProgressPercentage() {
        return maxProgress > 0 ? ((float) progress / maxProgress) * 100 : 0f;
    }
} 