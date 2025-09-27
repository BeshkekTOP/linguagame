package com.example.linguagame.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.linguagame.R;
import com.example.linguagame.adapters.AchievementsAdapter;
import com.example.linguagame.models.Achievement;
import com.example.linguagame.models.AchievementType;
import com.example.linguagame.services.AchievementService;
import com.example.linguagame.services.UserService;

public class ProfileFragment extends Fragment {
    private TextView textViewUserName;
    private TextView textViewUserEmail;
    private TextView textViewDifficultyLevel;
    private RecyclerView achievementsRecyclerView;
    private AchievementsAdapter achievementsAdapter;
    private AchievementService achievementService;
    private UserService userService;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        
        // Инициализация views
        textViewUserName = view.findViewById(R.id.textViewUserName);
        textViewUserEmail = view.findViewById(R.id.textViewUserEmail);
        textViewDifficultyLevel = view.findViewById(R.id.textViewDifficultyLevel);
        achievementsRecyclerView = view.findViewById(R.id.achievementsRecyclerView);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Инициализация сервисов
        userService = new UserService(requireContext());
        achievementService = new AchievementService(requireContext());

        // Настройка RecyclerView для достижений
        setupAchievements();

        // Загрузка данных пользователя
        loadUserData();
    }

    private void setupAchievements() {
        achievementsAdapter = new AchievementsAdapter();
        achievementsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        achievementsRecyclerView.setAdapter(achievementsAdapter);
        
        // Загрузка достижений
        updateAchievements();
    }

    private void updateAchievements() {
        achievementsAdapter.updateAchievements(achievementService.getAchievements());
    }

    private void loadUserData() {
        // Загрузка данных пользователя
        textViewUserName.setText(userService.getUserName());
        textViewUserEmail.setText(userService.getUserEmail());
        textViewDifficultyLevel.setText(getString(R.string.difficulty_level, userService.getDifficultyLevel()));
    }

    // Публичные методы для обновления достижений
    public void updateAchievementProgress(AchievementType type, int progress) {
        achievementService.updateProgress(type, progress);
        updateAchievements();
    }

    public void unlockAchievement(AchievementType type) {
        achievementService.unlockAchievement(type);
        updateAchievements();
    }

    public void incrementAchievementProgress(AchievementType type) {
        achievementService.incrementProgress(type);
        updateAchievements();
    }
} 