package com.example.linguagame;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.example.linguagame.fragments.*;
import com.example.linguagame.utils.ThemeManager;
import com.example.linguagame.utils.LifeManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    private SharedPreferences sharedPreferences;
    private DatabaseHelper databaseHelper;
    private BottomNavigationView bottomNavigationView;
    private LifeManager lifeManager;
    private android.widget.TextView textLives;
    private android.widget.TextView textCooldown;
    private android.os.Handler cooldownHandler = new android.os.Handler();
    private final Runnable cooldownTick = new Runnable() {
        @Override public void run() {
            if (lifeManager != null && textCooldown != null) {
                if (lifeManager.isInCooldown()) {
                    textCooldown.setVisibility(android.view.View.VISIBLE);
                    textCooldown.setText(formatMs(lifeManager.getRemainingCooldownMs()));
                } else {
                    textCooldown.setVisibility(android.view.View.GONE);
                }
                textLives.setText(String.valueOf(lifeManager.getLives()));
            }
            cooldownHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Применяем сохраненную тему перед созданием активности
        ThemeManager.applyTheme(this);
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация SharedPreferences и DatabaseHelper
        sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        databaseHelper = new DatabaseHelper(this);
        String userEmail = getSharedPreferences("LoginPrefs", MODE_PRIVATE).getString("userEmail", "default");
        lifeManager = new LifeManager(this, userEmail);

        // Настройка toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        // Lives UI
        android.view.View livesInclude = findViewById(R.id.livesInclude);
        if (livesInclude != null) {
            textLives = livesInclude.findViewById(R.id.textLives);
            textCooldown = livesInclude.findViewById(R.id.textCooldown);
        }
        updateLivesUi();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("LinguaGame");
        }

        // Проверяем статус авторизации
        if (!sharedPreferences.getBoolean("isLoggedIn", false)) {
            // Если пользователь не авторизован, перенаправляем на экран входа
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Инициализация нижней навигации
        bottomNavigationView = findViewById(R.id.bottomNavigation);
        setupBottomNavigation();

        // По умолчанию показываем фрагмент с уроками
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, new LessonsFragment())
                .commit();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateLivesUi();
        cooldownHandler.removeCallbacks(cooldownTick);
        cooldownHandler.post(cooldownTick);
    }

    private void updateLivesUi() {
        if (textLives == null) return;
        int lives = lifeManager.getLives();
        textLives.setText(String.valueOf(lives));
        if (lifeManager.isInCooldown()) {
            textCooldown.setVisibility(android.view.View.VISIBLE);
            long ms = lifeManager.getRemainingCooldownMs();
            textCooldown.setText(formatMs(ms));
            textLives.setText("0");
        } else {
            if (textCooldown != null) textCooldown.setVisibility(android.view.View.GONE);
        }
    }

    private String formatMs(long ms) {
        long totalSec = ms / 1000L;
        long m = totalSec / 60;
        long s = totalSec % 60;
        return String.format(java.util.Locale.getDefault(), "%02d:%02d", m, s);
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_lessons) {
                selectedFragment = new LessonsFragment();
            } else if (itemId == R.id.navigation_learned_words) {
                selectedFragment = new WordsFragment();
            } else if (itemId == R.id.navigation_profile) {
                selectedFragment = new ProfileFragment();
            } else if (itemId == R.id.navigation_settings) {
                selectedFragment = new SettingsFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, selectedFragment)
                    .commit();
                return true;
            }
            return false;
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        // Очищаем данные о входе
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        // Перенаправляем на экран входа
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}