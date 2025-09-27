package com.example.linguagame.models;

import com.example.linguagame.R;

public enum AchievementType {
    FIRST_LESSON(
        "first_lesson",
        R.string.achievement_first_lesson_title,
        R.string.achievement_first_lesson_description,
        R.drawable.achievements_happy_monkey
    ),
    
    FIVE_LESSONS(
        "five_lessons",
        R.string.achievement_five_lessons_title,
        R.string.achievement_five_lessons_description,
        R.drawable.achievements_tigr,
        5
    ),
    
    FIRST_WORD(
        "first_word",
        R.string.achievement_first_word_title,
        R.string.achievement_first_word_description,
        R.drawable.achievements_leopard
    ),
    
    TEN_WORDS(
        "ten_words",
        R.string.achievement_ten_words_title,
        R.string.achievement_ten_words_description,
        R.drawable.achievements_medved,
        10
    ),
    
    BEGINNER_COMPLETE(
        "beginner_complete",
        R.string.achievement_beginner_complete_title,
        R.string.achievement_beginner_complete_description,
        R.drawable.achievements_puma
    ),
    
    THREE_DAYS(
        "three_days",
        R.string.achievement_three_days_title,
        R.string.achievement_three_days_description,
        R.drawable.achievements_volk,
        3
    ),
    
    TWENTY_FIVE_WORDS(
        "twenty_five_words",
        R.string.achievement_twenty_five_words_title,
        R.string.achievement_twenty_five_words_description,
        R.drawable.achievements_monkey,
        25
    );

    private final String id;
    private final int titleResId;
    private final int descriptionResId;
    private final int imageResId;
    private final int maxProgress;

    AchievementType(String id, int titleResId, int descriptionResId, int imageResId) {
        this(id, titleResId, descriptionResId, imageResId, 1);
    }

    AchievementType(String id, int titleResId, int descriptionResId, int imageResId, int maxProgress) {
        this.id = id;
        this.titleResId = titleResId;
        this.descriptionResId = descriptionResId;
        this.imageResId = imageResId;
        this.maxProgress = maxProgress;
    }

    public String getId() { return id; }
    public int getTitleResId() { return titleResId; }
    public int getDescriptionResId() { return descriptionResId; }
    public int getImageResId() { return imageResId; }
    public int getMaxProgress() { return maxProgress; }
} 