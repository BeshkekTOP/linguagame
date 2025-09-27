package com.example.linguagame.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.linguagame.DatabaseHelper;
import com.example.linguagame.R;
import com.example.linguagame.adapters.WordAdapter;
import com.example.linguagame.models.Word;
import java.util.List;
import static android.content.Context.MODE_PRIVATE;

public class WordsFragment extends Fragment {
    private DatabaseHelper databaseHelper;
    private RecyclerView recyclerViewWords;
    private WordAdapter wordAdapter;
    private int userId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_words, container, false);

        // Инициализация компонентов
        recyclerViewWords = view.findViewById(R.id.recyclerViewWords);
        recyclerViewWords.setLayoutManager(new LinearLayoutManager(getContext()));
        
        databaseHelper = new DatabaseHelper(getContext());

        // Получаем ID пользователя
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        String userEmail = sharedPreferences.getString("userEmail", "");
        userId = databaseHelper.getUserId(userEmail);

        // Загружаем и отображаем слова
        updateWordsList();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Обновляем список слов при возвращении к фрагменту
        updateWordsList();
    }

    private void updateWordsList() {
        // Получаем слова из завершенных уроков
        List<Word> words = databaseHelper.getWordsFromCompletedLessons(userId);
        
        if (wordAdapter == null) {
            // Создаем новый адаптер, если его еще нет
            wordAdapter = new WordAdapter(words);
            recyclerViewWords.setAdapter(wordAdapter);
        } else {
            // Обновляем существующий адаптер
            wordAdapter.updateWords(words);
        }
    }
} 