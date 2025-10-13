package com.example.linguagame.fragments;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import com.example.linguagame.R;
import com.example.linguagame.DatabaseHelper;
import com.example.linguagame.DifficultySelectionActivity;
import com.example.linguagame.utils.ThemeManager;
import com.google.android.material.textfield.TextInputEditText;
import static android.content.Context.MODE_PRIVATE;

public class SettingsFragment extends Fragment {
    private SharedPreferences sharedPreferences;
    private DatabaseHelper databaseHelper;
    private TextInputEditText editTextNewName;
    private TextInputEditText editTextNewEmail;
    private TextInputEditText editTextNewPassword;
    private Button buttonSaveUserData;
    private Button buttonChangeDifficulty;
    private Button buttonClearProgress;
    private RadioGroup radioGroupTheme;
    private String currentEmail;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        // Инициализация компонентов
        initializeViews(view);
        
        // Получаем текущие настройки
        sharedPreferences = requireActivity().getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        currentEmail = sharedPreferences.getString("userEmail", "");
        databaseHelper = new DatabaseHelper(getContext());

        // Загружаем текущие данные пользователя
        loadUserData();

        // Настраиваем переключатель темы
        setupThemeSwitch();

        // Настраиваем остальные элементы управления
        setupUserDataControls();
        setupOtherControls();

        return view;
    }

    private void initializeViews(View view) {
        editTextNewName = view.findViewById(R.id.editTextNewName);
        editTextNewEmail = view.findViewById(R.id.editTextNewEmail);
        editTextNewPassword = view.findViewById(R.id.editTextNewPassword);
        buttonSaveUserData = view.findViewById(R.id.buttonSaveUserData);
        buttonChangeDifficulty = view.findViewById(R.id.buttonChangeDifficulty);
        buttonClearProgress = view.findViewById(R.id.buttonClearProgress);
        radioGroupTheme = view.findViewById(R.id.radioGroupTheme);
    }

    private void loadUserData() {
        // Загружаем текущие данные пользователя из базы данных
        String currentName = databaseHelper.getUserName(currentEmail);
        
        // Устанавливаем текущие значения в поля
        editTextNewName.setText(currentName);
        editTextNewEmail.setText(currentEmail);
        editTextNewPassword.setText(""); // Пароль не отображаем
    }

    private void setupThemeSwitch() {
        // Устанавливаем текущую тему
        int currentTheme = ThemeManager.getTheme(requireContext());
        switch (currentTheme) {
            case AppCompatDelegate.MODE_NIGHT_NO:
                radioGroupTheme.check(R.id.radioButtonLight);
                break;
            case AppCompatDelegate.MODE_NIGHT_YES:
                radioGroupTheme.check(R.id.radioButtonDark);
                break;
            default:
                radioGroupTheme.check(R.id.radioButtonSystem);
                break;
        }

        // Обработчик изменения темы
        radioGroupTheme.setOnCheckedChangeListener((group, checkedId) -> {
            int themeMode;
            if (checkedId == R.id.radioButtonLight) {
                themeMode = AppCompatDelegate.MODE_NIGHT_NO;
            } else if (checkedId == R.id.radioButtonDark) {
                themeMode = AppCompatDelegate.MODE_NIGHT_YES;
            } else {
                themeMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            }
            ThemeManager.setTheme(requireContext(), themeMode);
        });
    }

    private void setupUserDataControls() {
        buttonSaveUserData.setOnClickListener(v -> {
            String newName = editTextNewName.getText().toString().trim();
            String newEmail = editTextNewEmail.getText().toString().trim();
            String newPassword = editTextNewPassword.getText().toString().trim();

            if (newName.isEmpty() && newEmail.isEmpty() && newPassword.isEmpty()) {
                Toast.makeText(requireContext(), "Не внесено никаких изменений", Toast.LENGTH_SHORT).show();
                return;
            }

            if (databaseHelper.updateUser(currentEmail, newName, newEmail, newPassword)) {
                if (!newEmail.isEmpty() && !currentEmail.equals(newEmail)) {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("userEmail", newEmail);
                    editor.apply();
                    currentEmail = newEmail;
                }
                Toast.makeText(requireContext(), "Изменения успешно сохранены", Toast.LENGTH_SHORT).show();
                editTextNewPassword.setText("");
                
                // Перезагружаем данные пользователя
                loadUserData();
            } else {
                Toast.makeText(requireContext(), "Не удалось сохранить изменения", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupOtherControls() {
        buttonChangeDifficulty.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), DifficultySelectionActivity.class));
        });

        buttonClearProgress.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Сброс прогресса")
                .setMessage("Вы уверены, что хотите сбросить прогресс уроков и слов? Действие нельзя отменить.")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Да", (d, w) -> {
                    // Очистка завершенных уроков
                    int userId = databaseHelper.getUserId(currentEmail);
                    databaseHelper.clearProgressForUser(userId);

                    // Сброс локальных счётчиков уроков/слов/серии
                    android.content.SharedPreferences lessonPrefs = requireContext().getSharedPreferences("LessonPrefs", android.content.Context.MODE_PRIVATE);
                    lessonPrefs.edit().clear().apply();

                    // Сброс достижений
                    android.content.SharedPreferences achPrefs = requireContext().getSharedPreferences("achievements_" + currentEmail.replaceAll("[^A-Za-z0-9_@.-]", "_"), android.content.Context.MODE_PRIVATE);
                    achPrefs.edit().clear().apply();

                    // Сброс жизней и таймера для текущего пользователя
                    com.example.linguagame.utils.LifeManager lifeManager = new com.example.linguagame.utils.LifeManager(requireContext(), currentEmail);
                    // Принудительно восстановим жизни, сбросим таймер
                    // Так как LifeManager автозаполняет при отсутствии ключей, используем prefs напрямую
                    android.content.SharedPreferences lp = requireContext().getSharedPreferences("LifePrefs_" + currentEmail.replaceAll("[^A-Za-z0-9_@.-]", "_"), android.content.Context.MODE_PRIVATE);
                    lp.edit().putInt("lives", 10).putLong("depleted_at", 0L).apply();

                    Toast.makeText(requireContext(), "Прогресс сброшен", Toast.LENGTH_SHORT).show();
                })
                .show();
        });
    }
} 