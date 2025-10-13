package com.example.linguagame.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.linguagame.R;
import com.example.linguagame.models.Achievement;
import java.util.ArrayList;
import java.util.List;

public class AchievementsAdapter extends RecyclerView.Adapter<AchievementsAdapter.ViewHolder> {
    private List<Achievement> achievements = new ArrayList<>();

    public void updateAchievements(List<Achievement> newAchievements) {
        this.achievements = newAchievements;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_achievement, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(achievements.get(position));
    }

    @Override
    public int getItemCount() {
        return achievements.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageView;
        private final TextView titleView;
        private final TextView descriptionView;
        private final ProgressBar progressBar;
        private final TextView progressText;

        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.achievementImage);
            titleView = itemView.findViewById(R.id.achievementTitle);
            descriptionView = itemView.findViewById(R.id.achievementDescription);
            progressBar = itemView.findViewById(R.id.achievementProgress);
            progressText = itemView.findViewById(R.id.achievementProgressText);
        }

        void bind(Achievement achievement) {
            imageView.setImageResource(achievement.getImageResId());
            titleView.setText(achievement.getTitle());
            descriptionView.setText(achievement.getDescription());
            
            if (achievement.isUnlocked()) {
                imageView.setAlpha(1.0f);
                progressBar.setProgress(100);
                progressText.setText(itemView.getContext().getString(
                    R.string.achievement_progress,
                    achievement.getMaxProgress(),
                    achievement.getMaxProgress()
                ));
            } else {
                imageView.setAlpha(0.5f);
                progressBar.setProgress((int) achievement.getProgressPercentage());
                progressText.setText(itemView.getContext().getString(
                    R.string.achievement_progress,
                    achievement.getProgress(),
                    achievement.getMaxProgress()
                ));
            }
        }
    }
} 