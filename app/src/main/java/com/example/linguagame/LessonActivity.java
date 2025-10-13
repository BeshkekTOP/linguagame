package com.example.linguagame;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.linguagame.adapters.WordCardAdapter;
import com.example.linguagame.models.Word;
import com.example.linguagame.models.AchievementType;
import com.example.linguagame.services.AchievementService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.SimpleTimeZone;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public class LessonActivity extends AppCompatActivity {
    private ViewPager2 viewPager;
    private TextView textViewProgress;
    private TextView textViewWord;
    private Button buttonPrevious;
    private Button buttonNext;
    private Button buttonFinishLesson;
    private View studyModeLayout;
    private View quizModeLayout;
    private View navigationLayout;
    private View practiceModeLayout;
    private TextView textViewPracticeWord;
    private android.widget.EditText editTextAnswer;
    private Button buttonCheckAnswer;
    private DatabaseHelper databaseHelper;
    private List<Word> words;
    private int currentPosition = 0;
    private boolean isStudyMode = true;
    private int lessonId;
    private int userId;
    private Button[] answerButtons;
    private AchievementService achievementService;
    private SharedPreferences prefs;
    private static final String PREFS_NAME = "LessonPrefs";
    private static final String KEY_LESSONS_COMPLETED = "lessons_completed";
    private static final String KEY_WORDS_LEARNED = "words_learned";
    private static final String KEY_LAST_LESSON_DATE = "last_lesson_date";
    private static final String KEY_CONSECUTIVE_DAYS = "consecutive_days";
    private com.example.linguagame.utils.LifeManager lifeManager;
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
                if (textLives != null) textLives.setText(String.valueOf(lifeManager.getLives()));
            }
            cooldownHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson);

        achievementService = new AchievementService(this);
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String userEmailLives = getSharedPreferences("LoginPrefs", MODE_PRIVATE).getString("userEmail", "default");
        lifeManager = new com.example.linguagame.utils.LifeManager(this, userEmailLives);

        // Получаем ID урока из Intent
        lessonId = getIntent().getIntExtra("lesson_id", -1);
        String lessonTitle = getIntent().getStringExtra("lesson_title");

        if (lessonId == -1) {
            finish();
            return;
        }

        // Устанавливаем заголовок
        setTitle(lessonTitle);

        // Получаем ID пользователя
        SharedPreferences sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        String userEmail = sharedPreferences.getString("userEmail", "");
        databaseHelper = new DatabaseHelper(this);
        userId = databaseHelper.getUserId(userEmail);

        // Инициализация компонентов
        initializeViews();
        
        // Загружаем слова для урока
        words = databaseHelper.getWordsForLesson(lessonId);

        if (words.isEmpty()) {
            Toast.makeText(this, "В этом уроке пока нет слов", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Настраиваем режим изучения
        setupStudyMode();
        
        // Обновляем прогресс
        updateProgress();
        cooldownHandler.removeCallbacks(cooldownTick);
        cooldownHandler.post(cooldownTick);
    }

    private void initializeViews() {
        studyModeLayout = findViewById(R.id.studyModeLayout);
        quizModeLayout = findViewById(R.id.quizModeLayout);
        viewPager = findViewById(R.id.viewPager);
        textViewProgress = findViewById(R.id.textViewProgress);
        textViewWord = findViewById(R.id.textViewWord);
        buttonPrevious = findViewById(R.id.buttonPrevious);
        buttonNext = findViewById(R.id.buttonNext);
        buttonFinishLesson = findViewById(R.id.buttonFinishLesson);
        navigationLayout = findViewById(R.id.navigationLayout);
        practiceModeLayout = findViewById(R.id.practiceModeLayout);
        textViewPracticeWord = findViewById(R.id.textViewPracticeWord);
        editTextAnswer = findViewById(R.id.editTextAnswer);
        buttonCheckAnswer = findViewById(R.id.buttonCheckAnswer);

        android.view.View livesContainer = findViewById(R.id.livesContainerLesson);
        if (livesContainer != null) {
            textLives = livesContainer.findViewById(R.id.textLives);
            textCooldown = livesContainer.findViewById(R.id.textCooldown);
            updateLivesUi();
        }

        answerButtons = new Button[]{
            findViewById(R.id.buttonAnswer1),
            findViewById(R.id.buttonAnswer2),
            findViewById(R.id.buttonAnswer3),
            findViewById(R.id.buttonAnswer4)
        };

        // Настраиваем кнопку завершения урока
        buttonFinishLesson.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Завершить урок?")
                   .setMessage("Вы хотите завершить урок? Вы можете вернуться к нему позже.")
                   .setPositiveButton("Да", (dialog, which) -> {
                       finish();
                   })
                   .setNegativeButton("Нет", null)
                   .show();
        });
    }

    private void setupStudyMode() {
        studyModeLayout.setVisibility(View.VISIBLE);
        quizModeLayout.setVisibility(View.GONE);
        navigationLayout.setVisibility(View.VISIBLE);
        buttonFinishLesson.setVisibility(View.VISIBLE);

        // Настраиваем адаптер для ViewPager
        WordCardAdapter adapter = new WordCardAdapter(words);
        viewPager.setAdapter(adapter);

        // Обработчики кнопок
        buttonPrevious.setOnClickListener(v -> {
            if (currentPosition > 0) {
                viewPager.setCurrentItem(currentPosition - 1);
            }
        });

        buttonNext.setOnClickListener(v -> {
            if (currentPosition < words.size() - 1) {
                viewPager.setCurrentItem(currentPosition + 1);
            } else {
                showQuizDialog();
            }
        });

        // Слушатель изменения страницы
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                currentPosition = position;
                updateProgress();
                updateNavigationButtons();
            }
        });

        updateNavigationButtons();
    }

    private void showQuizDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Режим проверки")
               .setMessage("Вы просмотрели все слова. Выберите режим проверки:")
               .setPositiveButton("Викторина", (dialog, which) -> startQuizMode())
               .setNegativeButton("Отмена", null)
               .setNeutralButton("Ввод перевода", (dialog, which) -> startPracticeMode())
               .show();
    }

    private void startQuizMode() {
        isStudyMode = false;
        currentPosition = 0;
        if (!lifeManager.hasLives()) {
            showNoLivesDialog();
            return;
        }
        studyModeLayout.setVisibility(View.GONE);
        quizModeLayout.setVisibility(View.VISIBLE);
        navigationLayout.setVisibility(View.GONE);
        buttonFinishLesson.setVisibility(View.GONE);
        
        // Перемешиваем слова для викторины
        Collections.shuffle(words);
        showNextQuizWord();
    }

    private void startPracticeMode() {
        isStudyMode = false;
        currentPosition = 0;
        if (!lifeManager.hasLives()) {
            showNoLivesDialog();
            return;
        }
        studyModeLayout.setVisibility(View.GONE);
        quizModeLayout.setVisibility(View.GONE);
        practiceModeLayout.setVisibility(View.VISIBLE);
        navigationLayout.setVisibility(View.GONE);
        buttonFinishLesson.setVisibility(View.GONE);

        Collections.shuffle(words);
        showNextPracticeWord();

        buttonCheckAnswer.setOnClickListener(v -> checkPracticeAnswer());
    }

    private void showNextPracticeWord() {
        if (currentPosition >= words.size()) {
            showCompletionDialog();
            return;
        }
        Word currentWord = words.get(currentPosition);
        textViewPracticeWord.setText(currentWord.getWord());
        editTextAnswer.setText("");
        updateProgress();
    }

    private void checkPracticeAnswer() {
        Word currentWord = words.get(currentPosition);
        String userInput = editTextAnswer.getText().toString().trim();
        String correct = currentWord.getTranslation().trim();

        if (userInput.isEmpty()) {
            Toast.makeText(this, "Введите перевод", Toast.LENGTH_SHORT).show();
            return;
        }

        if (normalize(userInput).equals(normalize(correct))) {
            // корректный ответ — переходим к следующему слову
            currentPosition++;
            onWordLearned();
            showNextPracticeWord();
        } else {
            // неверно — подсказка
            Toast.makeText(this, "Неверно. Попробуйте ещё раз", Toast.LENGTH_SHORT).show();
            onWrongAnswer();
        }
    }

    private String normalize(String s) {
        return s.toLowerCase(java.util.Locale.getDefault()).replaceAll("\\s+", " ").trim();
    }

    private void onWrongAnswer() {
        if (lifeManager == null) return;
        lifeManager.loseLife();
        updateLivesUi();
        if (!lifeManager.hasLives()) {
            showNoLivesDialog();
        }
    }

    private void updateLivesUi() {
        if (textLives == null) return;
        int lives = lifeManager.getLives();
        textLives.setText(String.valueOf(lives));
        if (lifeManager.isInCooldown()) {
            if (textCooldown != null) {
                textCooldown.setVisibility(android.view.View.VISIBLE);
                textCooldown.setText(formatMs(lifeManager.getRemainingCooldownMs()));
            }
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

    private void showNoLivesDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Нет жизней")
            .setMessage("Подождите восстановления жизней: " + formatMs(lifeManager.getRemainingCooldownMs()))
            .setPositiveButton("Ок", (d, w) -> finish())
            .setCancelable(false)
            .show();
    }

    private void showNextQuizWord() {
        if (currentPosition >= words.size()) {
            // Урок завершен
            showCompletionDialog();
            return;
        }

        Word currentWord = words.get(currentPosition);
        textViewWord.setText(currentWord.getTranslation());

        // Создаем список возможных ответов
        List<String> answers = new ArrayList<>();
        answers.add(currentWord.getWord());

        // Добавляем случайные слова из урока
        List<Word> otherWords = new ArrayList<>(words);
        otherWords.remove(currentPosition);
        Collections.shuffle(otherWords);
        
        for (int i = 0; i < Math.min(3, otherWords.size()); i++) {
            answers.add(otherWords.get(i).getWord());
        }

        // Перемешиваем ответы
        Collections.shuffle(answers);

        // Устанавливаем текст кнопок
        for (int i = 0; i < answerButtons.length; i++) {
            if (i < answers.size()) {
                final String answer = answers.get(i);
                answerButtons[i].setText(answer);
                answerButtons[i].setEnabled(true);
                answerButtons[i].setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                answerButtons[i].setOnClickListener(v -> checkAnswer(answer, currentWord.getWord()));
                answerButtons[i].setVisibility(View.VISIBLE);
            } else {
                answerButtons[i].setVisibility(View.GONE);
            }
        }

        updateProgress();
    }

    private void showCompletionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Поздравляем!")
               .setMessage("Вы успешно завершили урок!")
               .setPositiveButton("Завершить", (dialog, which) -> {
                   databaseHelper.markLessonAsCompleted(userId, lessonId);
                   onLessonComplete();
                   finish();
               })
               .setCancelable(false)
               .show();
    }

    private void checkAnswer(String selectedAnswer, String correctAnswer) {
        final Button selectedButton = findButtonByText(selectedAnswer);
        
        if (selectedButton != null) {
            if (selectedAnswer.equals(correctAnswer)) {
                // Правильный ответ
                selectedButton.setBackgroundColor(Color.GREEN);
                // Отключаем все кнопки после правильного ответа
                for (Button button : answerButtons) {
                    button.setEnabled(false);
                }
                new Handler().postDelayed(() -> {
                    currentPosition++;
                    onWordLearned();
                    showNextQuizWord();
                }, 1000);
            } else {
                // Неправильный ответ
                selectedButton.setBackgroundColor(Color.RED);
                selectedButton.setEnabled(false); // Отключаем только нажатую кнопку
                onWrongAnswer();
                new Handler().postDelayed(() -> {
                    selectedButton.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                    selectedButton.setEnabled(true); // Возвращаем возможность нажать на кнопку
                }, 1000);
            }
        }
    }

    private Button findButtonByText(String text) {
        for (Button button : answerButtons) {
            if (button.getText().toString().equals(text)) {
                return button;
            }
        }
        return null;
    }

    private void updateProgress() {
        String progressText = String.format("Слово %d из %d", currentPosition + 1, words.size());
        textViewProgress.setText(progressText);
    }

    private void updateNavigationButtons() {
        buttonPrevious.setEnabled(currentPosition > 0);
        // Кнопка "Далее" всегда активна на последней карточке для перехода к викторине
        buttonNext.setEnabled(true);
    }

    private void onLessonComplete() {
        // Увеличиваем счетчик завершенных уроков
        int lessonsCompleted = prefs.getInt(KEY_LESSONS_COMPLETED, 0) + 1;
        prefs.edit().putInt(KEY_LESSONS_COMPLETED, lessonsCompleted).apply();

        // Прогресс достижения за 5 уроков
        achievementService.incrementProgress(AchievementType.FIVE_LESSONS);

        // Проверяем первый урок (учитываем случай, когда счётчик уже > 1)
        if (lessonsCompleted >= 1) {
            achievementService.unlockAchievement(AchievementType.FIRST_LESSON);
        }

        // Проверяем пять уроков
        if (lessonsCompleted >= 5) {
            achievementService.unlockAchievement(AchievementType.FIVE_LESSONS);
        }

        // Убраны ачивки за уровень и серию дней
    }

    private void onWordLearned() {
        // Увеличиваем счетчик выученных слов
        int wordsLearned = prefs.getInt(KEY_WORDS_LEARNED, 0) + 1;
        prefs.edit().putInt(KEY_WORDS_LEARNED, wordsLearned).apply();

        // Проверяем первое слово
        if (wordsLearned == 1) {
            achievementService.unlockAchievement(AchievementType.FIRST_WORD);
        }

        // Проверяем 10 слов
        if (wordsLearned >= 10) {
            achievementService.unlockAchievement(AchievementType.TEN_WORDS);
        }

        // Проверяем 25 слов
        if (wordsLearned >= 25) {
            achievementService.unlockAchievement(AchievementType.TWENTY_FIVE_WORDS);
        }
    }

} 