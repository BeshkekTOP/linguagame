package com.example.linguagame;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DifficultySelectionActivity extends AppCompatActivity {

    private RadioGroup radioGroupDifficulty;
    private Button buttonContinue;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_difficulty_selection);

        // Инициализация SharedPreferences
        sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);

        // Инициализация UI элементов
        radioGroupDifficulty = findViewById(R.id.radioGroupDifficulty);
        buttonContinue = findViewById(R.id.buttonContinue);

        // Обработка нажатия кнопки продолжить
        buttonContinue.setOnClickListener(v -> {
            int selectedId = radioGroupDifficulty.getCheckedRadioButtonId();
            
            if (selectedId == -1) {
                Toast.makeText(this, "Please select difficulty level", Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton selectedRadioButton = findViewById(selectedId);
            String difficulty = selectedRadioButton.getTag().toString();

            // Сохраняем выбранный уровень сложности
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("difficulty_level", difficulty);
            editor.apply();

            // Переходим в главное окно
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        // Показываем сообщение о необходимости выбора уровня
        Toast.makeText(this, "Please select difficulty level", Toast.LENGTH_SHORT).show();
        // Не вызываем super.onBackPressed(), так как нам нужно предотвратить возврат
        // Это считается допустимым паттерном, когда нам нужно полностью предотвратить
        // навигацию назад для обеспечения правильного flow приложения
    }
} 