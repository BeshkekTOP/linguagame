package com.example.linguagame.services;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.linguagame.DatabaseHelper;

public class UserService {
    private final SharedPreferences prefs;
    private final DatabaseHelper databaseHelper;
    private static final String PREFS_NAME = "LoginPrefs";

    public UserService(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.databaseHelper = new DatabaseHelper(context);
    }

    public String getUserName() {
        String userEmail = getUserEmail().replace("Email: ", "");
        if (!userEmail.isEmpty()) {
            return databaseHelper.getUserName(userEmail);
        }
        return "";
    }

    public String getUserEmail() {
        return prefs.getString("userEmail", "");
    }

    public String getDifficultyLevel() {
        String level = prefs.getString("difficulty_level", "beginner");
        return level.substring(0, 1).toUpperCase() + level.substring(1);
    }

    public int getUserId() {
        String userEmail = prefs.getString("userEmail", "");
        if (!userEmail.isEmpty()) {
            return databaseHelper.getUserId(userEmail);
        }
        return -1;
    }
} 