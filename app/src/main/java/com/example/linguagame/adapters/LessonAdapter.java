package com.example.linguagame.adapters;

import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.linguagame.DatabaseHelper;
import com.example.linguagame.R;
import com.example.linguagame.models.Lesson;
import java.util.List;
import static android.content.Context.MODE_PRIVATE;

public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.LessonViewHolder> {
    private List<Lesson> lessons;
    private OnLessonClickListener listener;
    private DatabaseHelper databaseHelper;
    private int userId;

    public interface OnLessonClickListener {
        void onLessonClick(Lesson lesson);
    }

    public LessonAdapter(List<Lesson> lessons, OnLessonClickListener listener) {
        this.lessons = lessons;
        this.listener = listener;
    }

    @Override
    public LessonViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lesson, parent, false);
                
        if (databaseHelper == null) {
            databaseHelper = new DatabaseHelper(parent.getContext());
            SharedPreferences sharedPreferences = parent.getContext()
                .getSharedPreferences("LoginPrefs", MODE_PRIVATE);
            String userEmail = sharedPreferences.getString("userEmail", "");
            userId = databaseHelper.getUserId(userEmail);
        }
        
        return new LessonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(LessonViewHolder holder, int position) {
        Lesson lesson = lessons.get(position);
        holder.bind(lesson, listener);
        
        // Проверяем, завершен ли урок
        boolean isCompleted = databaseHelper.isLessonCompleted(userId, lesson.getId());
        holder.imageViewCompleted.setVisibility(isCompleted ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() {
        return lessons.size();
    }

    static class LessonViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewLessonTitle;
        private TextView textViewLessonDescription;
        private ImageView imageViewCompleted;

        LessonViewHolder(View itemView) {
            super(itemView);
            textViewLessonTitle = itemView.findViewById(R.id.textViewLessonTitle);
            textViewLessonDescription = itemView.findViewById(R.id.textViewLessonDescription);
            imageViewCompleted = itemView.findViewById(R.id.imageViewCompleted);
        }

        void bind(final Lesson lesson, final OnLessonClickListener listener) {
            textViewLessonTitle.setText(lesson.getTitle());
            textViewLessonDescription.setText(lesson.getDescription());
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onLessonClick(lesson);
                }
            });
        }
    }
} 