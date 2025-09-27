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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson);

        achievementService = new AchievementService(this);
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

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
        builder.setTitle("Начать проверку")
               .setMessage("Вы просмотрели все слова. Хотите проверить свои знания?")
               .setPositiveButton("Да", (dialog, which) -> {
                   startQuizMode();
               })
               .setNegativeButton("Нет", null)
               .show();
    }

    private void startQuizMode() {
        isStudyMode = false;
        currentPosition = 0;
        studyModeLayout.setVisibility(View.GONE);
        quizModeLayout.setVisibility(View.VISIBLE);
        navigationLayout.setVisibility(View.GONE);
        buttonFinishLesson.setVisibility(View.GONE);
        
        // Перемешиваем слова для викторины
        Collections.shuffle(words);
        showNextQuizWord();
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
                    showNextQuizWord();
                }, 1000);
            } else {
                // Неправильный ответ
                selectedButton.setBackgroundColor(Color.RED);
                selectedButton.setEnabled(false); // Отключаем только нажатую кнопку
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

        // Проверяем первый урок
        if (lessonsCompleted == 1) {
            achievementService.unlockAchievement(AchievementType.FIRST_LESSON);
        }

        // Проверяем пять уроков
        if (lessonsCompleted >= 5) {
            achievementService.unlockAchievement(AchievementType.FIVE_LESSONS);
        }

        // Проверяем завершение начального уровня
        if (databaseHelper.isBeginnerLevelComplete(userId)) {
            achievementService.unlockAchievement(AchievementType.BEGINNER_COMPLETE);
        }

        // Обновляем статистику последовательных дней
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String lastLessonDate = prefs.getString(KEY_LAST_LESSON_DATE, "");
        
        if (!today.equals(lastLessonDate)) {
            // Проверяем, был ли предыдущий урок вчера
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date dateToday = sdf.parse(today);
                Date dateLastLesson = lastLessonDate.isEmpty() ? dateToday : sdf.parse(lastLessonDate);
                
                if (dateLastLesson != null && dateToday != null) {
                    long diffInMillies = Math.abs(dateToday.getTime() - dateLastLesson.getTime());
                    long diffInDays = TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS);
                    
                    int consecutiveDays = prefs.getInt(KEY_CONSECUTIVE_DAYS, 0);
                    if (diffInDays == 1) {
                        consecutiveDays++;
                    } else if (diffInDays > 1) {
                        consecutiveDays = 1;
                    }
                    
                    prefs.edit()
                        .putInt(KEY_CONSECUTIVE_DAYS, consecutiveDays)
                        .putString(KEY_LAST_LESSON_DATE, today)
                        .apply();

                    // Проверяем достижение трех дней подряд
                    if (consecutiveDays >= 3) {
                        achievementService.unlockAchievement(AchievementType.THREE_DAYS);
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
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