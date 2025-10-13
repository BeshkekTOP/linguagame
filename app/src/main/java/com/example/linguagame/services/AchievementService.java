package com.example.linguagame.services;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.linguagame.models.Achievement;
import com.example.linguagame.models.AchievementType;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.List;

public class AchievementService {
    private final SharedPreferences prefs;
    private final Context context;
    private final Gson gson;
    private static final String PREFS_NAME = "achievements";
    private final String userNamespace;

    public AchievementService(Context context) {
        this.context = context;
        String email = context.getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE).getString("userEmail", "default");
        this.userNamespace = email == null ? "default" : email.replaceAll("[^A-Za-z0-9_@.-]", "_");
        this.prefs = context.getSharedPreferences(PREFS_NAME + "_" + userNamespace, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    public List<Achievement> getAchievements() {
        List<Achievement> achievements = new ArrayList<>();
        for (AchievementType type : AchievementType.values()) {
            String achievementJson = prefs.getString(type.getId(), null);
            if (achievementJson != null) {
                achievements.add(gson.fromJson(achievementJson, Achievement.class));
            } else {
                achievements.add(new Achievement(
                    type.getId(),
                    context.getString(type.getTitleResId()),
                    context.getString(type.getDescriptionResId()),
                    type.getImageResId(),
                    false,
                    0,
                    type.getMaxProgress()
                ));
            }
        }
        return achievements;
    }

    public void updateProgress(AchievementType type, int progress) {
        Achievement achievement = getAchievement(type.getId());
        Achievement updatedAchievement = new Achievement(
            achievement.getId(),
            achievement.getTitle(),
            achievement.getDescription(),
            achievement.getImageResId(),
            progress >= achievement.getMaxProgress(),
            progress,
            achievement.getMaxProgress()
        );
        saveAchievement(updatedAchievement);
    }

    public void incrementProgress(AchievementType type) {
        Achievement achievement = getAchievement(type.getId());
        if (!achievement.isUnlocked()) {
            updateProgress(type, achievement.getProgress() + 1);
        }
    }

    public void unlockAchievement(AchievementType type) {
        Achievement achievement = getAchievement(type.getId());
        Achievement updatedAchievement = new Achievement(
            achievement.getId(),
            achievement.getTitle(),
            achievement.getDescription(),
            achievement.getImageResId(),
            true,
            achievement.getMaxProgress(),
            achievement.getMaxProgress()
        );
        saveAchievement(updatedAchievement);
    }

    private Achievement getAchievement(String id) {
        String achievementJson = prefs.getString(id, null);
        if (achievementJson != null) {
            return gson.fromJson(achievementJson, Achievement.class);
        } else {
            AchievementType type = null;
            for (AchievementType t : AchievementType.values()) {
                if (t.getId().equals(id)) {
                    type = t;
                    break;
                }
            }
            if (type == null) {
                throw new IllegalArgumentException("Achievement type not found for id: " + id);
            }
            return new Achievement(
                type.getId(),
                context.getString(type.getTitleResId()),
                context.getString(type.getDescriptionResId()),
                type.getImageResId(),
                false,
                0,
                type.getMaxProgress()
            );
        }
    }

    private void saveAchievement(Achievement achievement) {
        prefs.edit().putString(achievement.getId(), gson.toJson(achievement)).apply();
    }
} 