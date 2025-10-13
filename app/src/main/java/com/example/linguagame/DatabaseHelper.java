package com.example.linguagame;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.linguagame.models.Lesson;
import com.example.linguagame.models.Word;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "LinguaGame.db";
    private static final int DATABASE_VERSION = 3;

    // Таблица пользователей
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";

    // Таблица уроков
    private static final String TABLE_LESSONS = "lessons";
    private static final String LESSON_ID = "lesson_id";
    private static final String LESSON_TITLE = "title";
    private static final String LESSON_DESCRIPTION = "description";
    private static final String COLUMN_DIFFICULTY = "difficulty";

    // Таблица слов
    private static final String TABLE_WORDS = "words";
    private static final String COLUMN_WORD_ID = "id";
    private static final String COLUMN_WORD = "word";
    private static final String COLUMN_TRANSLATION = "translation";
    private static final String COLUMN_LESSON_ID_FK = "lesson_id";

    // Таблица завершенных уроков
    private static final String TABLE_COMPLETED_LESSONS = "completed_lessons";
    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_COMPLETED_LESSON_ID = "lesson_id";
    private static final String COLUMN_COMPLETION_DATE = "completion_date";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Создаем таблицу пользователей
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT, " +
                COLUMN_EMAIL + " TEXT UNIQUE, " +
                COLUMN_PASSWORD + " TEXT)";
        db.execSQL(CREATE_USERS_TABLE);

        // Создаем таблицу уроков с уровнем сложности
        String CREATE_LESSONS_TABLE = "CREATE TABLE " + TABLE_LESSONS + " (" +
                LESSON_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                LESSON_TITLE + " TEXT, " +
                LESSON_DESCRIPTION + " TEXT, " +
                COLUMN_DIFFICULTY + " TEXT)";
        db.execSQL(CREATE_LESSONS_TABLE);

        // Создаем таблицу слов
        String CREATE_WORDS_TABLE = "CREATE TABLE " + TABLE_WORDS + " (" +
                COLUMN_WORD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_WORD + " TEXT, " +
                COLUMN_TRANSLATION + " TEXT, " +
                COLUMN_LESSON_ID_FK + " INTEGER, " +
                "FOREIGN KEY(" + COLUMN_LESSON_ID_FK + ") REFERENCES " + TABLE_LESSONS + "(" + LESSON_ID + "))";
        db.execSQL(CREATE_WORDS_TABLE);

        // Создаем таблицу завершенных уроков
        String CREATE_COMPLETED_LESSONS_TABLE = "CREATE TABLE " + TABLE_COMPLETED_LESSONS + " (" +
                COLUMN_USER_ID + " INTEGER, " +
                COLUMN_COMPLETED_LESSON_ID + " INTEGER, " +
                COLUMN_COMPLETION_DATE + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "PRIMARY KEY (" + COLUMN_USER_ID + ", " + COLUMN_COMPLETED_LESSON_ID + "), " +
                "FOREIGN KEY(" + COLUMN_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + "), " +
                "FOREIGN KEY(" + COLUMN_COMPLETED_LESSON_ID + ") REFERENCES " + TABLE_LESSONS + "(" + LESSON_ID + "))";
        db.execSQL(CREATE_COMPLETED_LESSONS_TABLE);

        // Добавляем начальные данные
        addDefaultLessons(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Добавляем столбец name в существующую таблицу
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_NAME + " TEXT");
        }
        if (oldVersion < 3) {
            // Создаем таблицу завершенных уроков
            String CREATE_COMPLETED_LESSONS_TABLE = "CREATE TABLE " + TABLE_COMPLETED_LESSONS + " (" +
                    COLUMN_USER_ID + " INTEGER, " +
                    COLUMN_COMPLETED_LESSON_ID + " INTEGER, " +
                    COLUMN_COMPLETION_DATE + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                    "PRIMARY KEY (" + COLUMN_USER_ID + ", " + COLUMN_COMPLETED_LESSON_ID + "), " +
                    "FOREIGN KEY(" + COLUMN_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + "), " +
                    "FOREIGN KEY(" + COLUMN_COMPLETED_LESSON_ID + ") REFERENCES " + TABLE_LESSONS + "(" + LESSON_ID + "))";
            db.execSQL(CREATE_COMPLETED_LESSONS_TABLE);
        }
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LESSONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WORDS);
        onCreate(db);
    }

    // Метод для добавления нового пользователя
    public boolean addUser(String name, String email, String password) {
        // Сначала проверяем, существует ли уже такой пользователь
        if (checkUserExists(email)) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1; // Возвращаем true, если добавление успешно
    }

    // Метод для проверки существования пользователя
    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        boolean exists = false;
        Cursor cursor = null;

        try {
            cursor = db.query(
                TABLE_USERS,
                new String[]{COLUMN_ID},
                COLUMN_EMAIL + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{email, password},
                null, null, null
            );

            exists = (cursor != null && cursor.getCount() > 0);
        } catch (Exception e) {
            android.util.Log.e("DatabaseHelper", "Error checking user: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return exists;
    }

    // Метод для получения имени пользователя по email
    public String getUserName(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String name = "";
        Cursor cursor = null;

        try {
            cursor = db.query(
                TABLE_USERS,
                new String[]{COLUMN_NAME},
                COLUMN_EMAIL + "=?",
                new String[]{email},
                null, null, null
            );

            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(COLUMN_NAME);
                if (nameIndex != -1) {
                    name = cursor.getString(nameIndex);
                }
            }
        } catch (Exception e) {
            android.util.Log.e("DatabaseHelper", "Error getting user name: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return name;
    }

    // Метод для проверки существования пользователя по email
    public boolean checkUserExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COLUMN_ID},
                COLUMN_EMAIL + "=?",
                new String[]{email},
                null, null, null
        );

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Метод для добавления тестовых уроков
    private void addDefaultLessons(SQLiteDatabase db) {
        // Уроки для начального уровня (beginner)
        addLessonWithWords(db, "Приветствия", "Изучите базовые приветствия", "beginner", new String[][] {
            {"Hello", "Привет"},
            {"Goodbye", "До свидания"},
            {"Good morning", "Доброе утро"},
            {"Good evening", "Добрый вечер"},
            {"How are you", "Как дела"}
        });

        addLessonWithWords(db, "Числа 1-10", "Изучите числа от 1 до 10", "beginner", new String[][] {
            {"One", "Один"},
            {"Two", "Два"},
            {"Three", "Три"},
            {"Four", "Четыре"},
            {"Five", "Пять"},
            {"Six", "Шесть"},
            {"Seven", "Семь"},
            {"Eight", "Восемь"},
            {"Nine", "Девять"},
            {"Ten", "Десять"}
        });

        addLessonWithWords(db, "Цвета", "Изучите основные цвета", "beginner", new String[][] {
            {"Red", "Красный"},
            {"Blue", "Синий"},
            {"Green", "Зеленый"},
            {"Yellow", "Желтый"},
            {"Black", "Черный"},
            {"White", "Белый"}
        });

        // Уроки для среднего уровня (intermediate)
        addLessonWithWords(db, "Семья", "Изучите слова о семье", "intermediate", new String[][] {
            {"Mother", "Мать"},
            {"Father", "Отец"},
            {"Sister", "Сестра"},
            {"Brother", "Брат"},
            {"Grandmother", "Бабушка"},
            {"Grandfather", "Дедушка"},
            {"Aunt", "Тетя"},
            {"Uncle", "Дядя"}
        });

        addLessonWithWords(db, "Еда", "Изучите слова о еде", "intermediate", new String[][] {
            {"Bread", "Хлеб"},
            {"Milk", "Молоко"},
            {"Meat", "Мясо"},
            {"Fish", "Рыба"},
            {"Vegetable", "Овощ"},
            {"Fruit", "Фрукт"},
            {"Water", "Вода"}
        });

        addLessonWithWords(db, "Время", "Изучите выражения времени", "intermediate", new String[][] {
            {"Hour", "Час"},
            {"Minute", "Минута"},
            {"Morning", "Утро"},
            {"Evening", "Вечер"},
            {"Today", "Сегодня"},
            {"Tomorrow", "Завтра"},
            {"Yesterday", "Вчера"}
        });

        // Уроки для продвинутого уровня (advanced)
        addLessonWithWords(db, "Бизнес", "Деловая лексика", "advanced", new String[][] {
            {"Meeting", "Встреча"},
            {"Contract", "Контракт"},
            {"Negotiation", "Переговоры"},
            {"Agreement", "Соглашение"},
            {"Investment", "Инвестиция"},
            {"Report", "Отчет"},
            {"Manager", "Менеджер"}
        });

        addLessonWithWords(db, "Технологии", "Технические термины", "advanced", new String[][] {
            {"Computer", "Компьютер"},
            {"Software", "Программное обеспечение"},
            {"Hardware", "Аппаратное обеспечение"},
            {"Network", "Сеть"},
            {"Database", "База данных"},
            {"Algorithm", "Алгоритм"}
        });

        addLessonWithWords(db, "Наука", "Научные термины", "advanced", new String[][] {
            {"Research", "Исследование"},
            {"Experiment", "Эксперимент"},
            {"Theory", "Теория"},
            {"Analysis", "Анализ"},
            {"Hypothesis", "Гипотеза"},
            {"Discovery", "Открытие"}
        });
    }

    private void addLessonWithWords(SQLiteDatabase db, String title, String description, String difficulty, String[][] words) {
        ContentValues lessonValues = new ContentValues();
        lessonValues.put(LESSON_TITLE, title);
        lessonValues.put(LESSON_DESCRIPTION, description);
        lessonValues.put(COLUMN_DIFFICULTY, difficulty);
        long lessonId = db.insert(TABLE_LESSONS, null, lessonValues);

        for (String[] word : words) {
            ContentValues wordValues = new ContentValues();
            wordValues.put(COLUMN_WORD, word[0]);
            wordValues.put(COLUMN_TRANSLATION, word[1]);
            wordValues.put(COLUMN_LESSON_ID_FK, lessonId);
            db.insert(TABLE_WORDS, null, wordValues);
        }
    }

    // Метод для получения всех уроков
    public Cursor getAllLessons() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.query(
                TABLE_LESSONS,
                null,
                null, null, null, null, null
            );

            if (cursor != null) {
                // Проверяем индексы колонок перед использованием курсора
                int titleIndex = cursor.getColumnIndex(LESSON_TITLE);
                int descIndex = cursor.getColumnIndex(LESSON_DESCRIPTION);
                
                if (titleIndex == -1 || descIndex == -1) {
                    cursor.close();
                    return null;
                }
            }
        } catch (Exception e) {
            android.util.Log.e("DatabaseHelper", "Error getting all lessons: " + e.getMessage());
            if (cursor != null) {
                cursor.close();
                cursor = null;
            }
        }
        return cursor;
    }

    // Метод для получения ID пользователя по email
    public int getUserId(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        int userId = -1;
        Cursor cursor = null;

        try {
            cursor = db.query(
                TABLE_USERS,
                new String[]{COLUMN_ID},
                COLUMN_EMAIL + "=?",
                new String[]{email},
                null, null, null
            );

            if (cursor != null && cursor.moveToFirst()) {
                int idIndex = cursor.getColumnIndex(COLUMN_ID);
                if (idIndex != -1) {
                    userId = cursor.getInt(idIndex);
                }
            }
        } catch (Exception e) {
            android.util.Log.e("DatabaseHelper", "Error getting user ID: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return userId;
    }

    // Метод для получения всех пользователей
    public List<String> getAllUsers() {
        List<String> userList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        
        try {
            cursor = db.query(
                TABLE_USERS,
                new String[]{COLUMN_NAME, COLUMN_EMAIL},
                null, null, null, null,
                COLUMN_NAME + " ASC"
            );

            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(COLUMN_NAME);
                int emailIndex = cursor.getColumnIndex(COLUMN_EMAIL);
                
                if (nameIndex != -1 && emailIndex != -1) {
                    do {
                        String name = cursor.getString(nameIndex);
                        String email = cursor.getString(emailIndex);
                        userList.add(name + " - " + email);
                    } while (cursor.moveToNext());
                } else {
                    android.util.Log.e("DatabaseHelper", "Invalid column indices found");
                }
            }
        } catch (Exception e) {
            android.util.Log.e("DatabaseHelper", "Error getting all users: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return userList;
    }

    // Удаление пользователя по email
    public boolean deleteUser(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_USERS, COLUMN_EMAIL + "=?", new String[]{email}) > 0;
    }

    // Метод для обновления данных пользователя
    public boolean updateUser(String currentEmail, String newName, String newEmail, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        if (newName != null && !newName.isEmpty()) {
            values.put(COLUMN_NAME, newName);
        }
        if (newEmail != null && !newEmail.isEmpty() && !currentEmail.equals(newEmail)) {
            if (checkUserExists(newEmail)) {
                return false;
            }
            values.put(COLUMN_EMAIL, newEmail);
        }
        if (newPassword != null && !newPassword.isEmpty()) {
            values.put(COLUMN_PASSWORD, newPassword);
        }

        if (values.size() > 0) {
            int result = db.update(TABLE_USERS, values, COLUMN_EMAIL + "=?", new String[]{currentEmail});
            return result > 0;
        }
        return false;
    }

    // Метод для получения уроков определенного уровня
    public List<Lesson> getLessonsByLevel(String level) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Lesson> lessons = new ArrayList<>();
        Cursor cursor = null;

        try {
            cursor = db.query(
                TABLE_LESSONS,
                null,
                COLUMN_DIFFICULTY + " = ?",
                new String[]{level},
                null, null, null
            );

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int idIndex = cursor.getColumnIndex(LESSON_ID);
                    int titleIndex = cursor.getColumnIndex(LESSON_TITLE);
                    int descIndex = cursor.getColumnIndex(LESSON_DESCRIPTION);
                    int difficultyIndex = cursor.getColumnIndex(COLUMN_DIFFICULTY);

                    if (idIndex != -1 && titleIndex != -1 && descIndex != -1 && difficultyIndex != -1) {
                        Lesson lesson = new Lesson(
                            cursor.getInt(idIndex),
                            cursor.getString(titleIndex),
                            cursor.getString(descIndex),
                            cursor.getString(difficultyIndex)
                        );
                        lessons.add(lesson);
                    }
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            android.util.Log.e("DatabaseHelper", "Error getting lessons by level: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return lessons;
    }

    // Метод для получения слов урока
    public List<Word> getWordsForLesson(int lessonId) {
        List<Word> words = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.query(
                TABLE_WORDS,
                null,
                COLUMN_LESSON_ID_FK + "=?",
                new String[]{String.valueOf(lessonId)},
                null, null, null
            );

            if (cursor != null && cursor.moveToFirst()) {
                int idIndex = cursor.getColumnIndex(COLUMN_WORD_ID);
                int wordIndex = cursor.getColumnIndex(COLUMN_WORD);
                int translationIndex = cursor.getColumnIndex(COLUMN_TRANSLATION);
                int lessonIdIndex = cursor.getColumnIndex(COLUMN_LESSON_ID_FK);

                if (idIndex != -1 && wordIndex != -1 && 
                    translationIndex != -1 && lessonIdIndex != -1) {
                    do {
                        Word word = new Word(
                            cursor.getInt(idIndex),
                            cursor.getString(wordIndex),
                            cursor.getString(translationIndex),
                            cursor.getInt(lessonIdIndex)
                        );
                        words.add(word);
                    } while (cursor.moveToNext());
                }
            }
        } catch (Exception e) {
            android.util.Log.e("DatabaseHelper", "Error getting words: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return words;
    }

    // Метод для отметки урока как завершенного
    public void markLessonAsCompleted(int userId, int lessonId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID, userId);
        values.put(COLUMN_COMPLETED_LESSON_ID, lessonId);
        
        // Используем INSERT OR REPLACE для обновления даты завершения, если урок уже был завершен
        db.insertWithOnConflict(TABLE_COMPLETED_LESSONS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    // Метод для проверки, завершен ли урок
    public boolean isLessonCompleted(int userId, int lessonId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_COMPLETED_LESSONS,
                    new String[]{COLUMN_COMPLETION_DATE},
                    COLUMN_USER_ID + "=? AND " + COLUMN_COMPLETED_LESSON_ID + "=?",
                    new String[]{String.valueOf(userId), String.valueOf(lessonId)},
                    null, null, null);
            return cursor != null && cursor.getCount() > 0;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // Метод для получения достижений пользователя
    public List<String> getUserAchievements(int userId) {
        // В текущей версии БД нет таблицы достижений
        return new ArrayList<>();
    }

    public List<Word> getWordsFromCompletedLessons(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Word> words = new ArrayList<>();
        Cursor cursor = null;

        try {
            // Получаем слова из завершенных уроков
            String query = "SELECT DISTINCT w.* FROM " + TABLE_WORDS + " w " +
                         "INNER JOIN " + TABLE_COMPLETED_LESSONS + " cl " +
                         "ON w." + COLUMN_LESSON_ID_FK + " = cl." + COLUMN_COMPLETED_LESSON_ID + " " +
                         "WHERE cl." + COLUMN_USER_ID + " = ? " +
                         "ORDER BY w." + COLUMN_WORD + " ASC";

            cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int idIndex = cursor.getColumnIndex(COLUMN_WORD_ID);
                    int wordIndex = cursor.getColumnIndex(COLUMN_WORD);
                    int translationIndex = cursor.getColumnIndex(COLUMN_TRANSLATION);
                    int lessonIdIndex = cursor.getColumnIndex(COLUMN_LESSON_ID_FK);

                    if (idIndex != -1 && wordIndex != -1 && translationIndex != -1 && lessonIdIndex != -1) {
                        Word word = new Word(
                            cursor.getInt(idIndex),
                            cursor.getString(wordIndex),
                            cursor.getString(translationIndex),
                            cursor.getInt(lessonIdIndex)
                        );
                        words.add(word);
                    }
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            android.util.Log.e("DatabaseHelper", "Error getting words from completed lessons: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return words;
    }

    // Метод для проверки завершения всех уроков текущего уровня
    public boolean areAllLessonsCompletedForLevel(int userId, String difficulty) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            // Получаем общее количество уроков для уровня сложности
            String totalLessonsQuery = "SELECT COUNT(*) FROM " + TABLE_LESSONS +
                    " WHERE " + COLUMN_DIFFICULTY + " = ?";
            cursor = db.rawQuery(totalLessonsQuery, new String[]{difficulty});
            cursor.moveToFirst();
            int totalLessons = cursor.getInt(0);
            cursor.close();

            // Получаем количество завершенных уроков для уровня сложности
            String completedLessonsQuery = "SELECT COUNT(DISTINCT cl." + COLUMN_COMPLETED_LESSON_ID + ") " +
                    "FROM " + TABLE_COMPLETED_LESSONS + " cl " +
                    "INNER JOIN " + TABLE_LESSONS + " l " +
                    "ON cl." + COLUMN_COMPLETED_LESSON_ID + " = l." + LESSON_ID + " " +
                    "WHERE cl." + COLUMN_USER_ID + " = ? " +
                    "AND l." + COLUMN_DIFFICULTY + " = ?";
            cursor = db.rawQuery(completedLessonsQuery, new String[]{String.valueOf(userId), difficulty});
            cursor.moveToFirst();
            int completedLessons = cursor.getInt(0);

            return totalLessons > 0 && totalLessons == completedLessons;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public boolean isBeginnerLevelComplete(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            // Получаем все уроки начального уровня
            cursor = db.rawQuery(
                "SELECT COUNT(*) as total, " +
                "(SELECT COUNT(*) FROM completed_lessons WHERE user_id = ? AND lesson_id IN " +
                "(SELECT id FROM lessons WHERE difficulty = 'beginner')) as completed " +
                "FROM lessons WHERE difficulty = 'beginner'",
                new String[]{String.valueOf(userId)}
            );

            if (cursor.moveToFirst()) {
                int totalLessons = cursor.getInt(cursor.getColumnIndex("total"));
                int completedLessons = cursor.getInt(cursor.getColumnIndex("completed"));
                return totalLessons > 0 && totalLessons == completedLessons;
            }
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // Очистка прогресса пользователя: удаление завершённых уроков
    public void clearProgressForUser(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_COMPLETED_LESSONS, COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)});
    }

    // Количество уроков по уровню сложности
    public int getTotalLessonsCountByLevel(String difficulty) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_LESSONS + " WHERE " + COLUMN_DIFFICULTY + " = ?",
                new String[]{difficulty}
            );
            if (cursor.moveToFirst()) return cursor.getInt(0);
            return 0;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    // Количество завершённых уроков пользователя по уровню сложности
    public int getCompletedLessonsCountByLevel(int userId, String difficulty) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                "SELECT COUNT(DISTINCT cl." + COLUMN_COMPLETED_LESSON_ID + ") " +
                "FROM " + TABLE_COMPLETED_LESSONS + " cl " +
                "INNER JOIN " + TABLE_LESSONS + " l ON cl." + COLUMN_COMPLETED_LESSON_ID + " = l." + LESSON_ID + " " +
                "WHERE cl." + COLUMN_USER_ID + " = ? AND l." + COLUMN_DIFFICULTY + " = ?",
                new String[]{String.valueOf(userId), difficulty}
            );
            if (cursor.moveToFirst()) return cursor.getInt(0);
            return 0;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    // Список завершённых уроков пользователя (название)
    public List<String> getCompletedLessonTitles(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<String> lessons = new ArrayList<>();
        Cursor cursor = null;
        try {
            String query = "SELECT l." + LESSON_TITLE + ", l." + COLUMN_DIFFICULTY + " FROM " + TABLE_LESSONS + " l " +
                           "INNER JOIN " + TABLE_COMPLETED_LESSONS + " cl ON l." + LESSON_ID + " = cl." + COLUMN_COMPLETED_LESSON_ID + " " +
                           "WHERE cl." + COLUMN_USER_ID + " = ? " +
                           "ORDER BY l." + COLUMN_DIFFICULTY + ", l." + LESSON_TITLE + " ASC";
            cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
            if (cursor.moveToFirst()) {
                int titleIdx = cursor.getColumnIndex(LESSON_TITLE);
                int diffIdx = cursor.getColumnIndex(COLUMN_DIFFICULTY);
                do {
                    String title = titleIdx != -1 ? cursor.getString(titleIdx) : "";
                    String diff = diffIdx != -1 ? cursor.getString(diffIdx) : "";
                    lessons.add(title + " (" + diff + ")");
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return lessons;
    }
}