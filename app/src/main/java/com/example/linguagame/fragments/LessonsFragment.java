package com.example.linguagame.fragments;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.linguagame.DatabaseHelper;
import com.example.linguagame.LessonActivity;
import com.example.linguagame.R;
import com.example.linguagame.adapters.LessonAdapter;
import com.example.linguagame.models.Lesson;
import java.util.List;
import static android.content.Context.MODE_PRIVATE;

public class LessonsFragment extends Fragment implements LessonAdapter.OnLessonClickListener {
    private DatabaseHelper databaseHelper;
    private RecyclerView recyclerViewLessons;
    private LessonAdapter lessonAdapter;
    private String currentLevel;
    private int userId;
    private SharedPreferences sharedPreferences;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lessons, container, false);

        // Инициализация компонентов
        recyclerViewLessons = view.findViewById(R.id.recyclerViewLessons);
        recyclerViewLessons.setLayoutManager(new LinearLayoutManager(getContext()));
        
        databaseHelper = new DatabaseHelper(getContext());
        sharedPreferences = requireActivity().getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        
        // Получаем ID пользователя
        String userEmail = sharedPreferences.getString("userEmail", "");
        userId = databaseHelper.getUserId(userEmail);

        // Получаем текущий уровень сложности
        currentLevel = sharedPreferences.getString("difficulty_level", "beginner");

        // Загружаем и отображаем уроки
        updateLessonsList();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Обновляем список уроков при возвращении к фрагменту
        updateLessonsList();
        // Проверяем завершение уровня
        checkLevelCompletion();
    }

    private void updateLessonsList() {
        // Загружаем уроки для текущего уровня
        List<Lesson> lessons = databaseHelper.getLessonsByLevel(currentLevel);
        
        if (lessonAdapter == null) {
            // Создаем новый адаптер, если его еще нет
            lessonAdapter = new LessonAdapter(lessons, this);
            recyclerViewLessons.setAdapter(lessonAdapter);
        } else {
            // Обновляем существующий адаптер
            lessonAdapter = new LessonAdapter(lessons, this);
            recyclerViewLessons.setAdapter(lessonAdapter);
        }
    }

    private void checkLevelCompletion() {
        if (databaseHelper.areAllLessonsCompletedForLevel(userId, currentLevel)) {
            String nextLevel = getNextLevel(currentLevel);
            if (nextLevel != null) {
                showLevelUpDialog(nextLevel);
            }
        }
    }

    private String getNextLevel(String currentLevel) {
        switch (currentLevel) {
            case "beginner":
                return "intermediate";
            case "intermediate":
                return "advanced";
            default:
                return null;
        }
    }

    private void showLevelUpDialog(String nextLevel) {
        String levelName = getLevelName(nextLevel);
        new AlertDialog.Builder(requireContext())
                .setTitle("Поздравляем!")
                .setMessage("Вы успешно завершили все уроки текущего уровня! Хотите перейти на " + levelName + " уровень?")
                .setPositiveButton("Да", (dialog, which) -> {
                    // Сохраняем новый уровень
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("difficulty_level", nextLevel);
                    editor.apply();
                    
                    // Обновляем текущий уровень
                    currentLevel = nextLevel;
                    
                    // Обновляем список уроков
                    updateLessonsList();
                })
                .setNegativeButton("Нет", null)
                .show();
    }

    private String getLevelName(String level) {
        switch (level) {
            case "beginner":
                return "начальный";
            case "intermediate":
                return "средний";
            case "advanced":
                return "продвинутый";
            default:
                return level;
        }
    }

    @Override
    public void onLessonClick(Lesson lesson) {
        // Запускаем LessonActivity при нажатии на урок
        Intent intent = new Intent(getActivity(), LessonActivity.class);
        intent.putExtra("lesson_id", lesson.getId());
        intent.putExtra("lesson_title", lesson.getTitle());
        startActivity(intent);
    }
} 