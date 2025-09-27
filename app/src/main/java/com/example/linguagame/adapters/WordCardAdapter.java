package com.example.linguagame.adapters;

import android.animation.Animator;
import android.animation.AnimatorInflater;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.linguagame.R;
import com.example.linguagame.models.Word;
import java.util.List;

public class WordCardAdapter extends RecyclerView.Adapter<WordCardAdapter.WordViewHolder> {
    private List<Word> words;
    private boolean[] isFlipped;
    private Context context;

    public WordCardAdapter(List<Word> words) {
        this.words = words;
        this.isFlipped = new boolean[words.size()];
    }

    @Override
    public WordViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_word_card, parent, false);
        return new WordViewHolder(view);
    }

    @Override
    public void onBindViewHolder(WordViewHolder holder, int position) {
        // Сбрасываем состояние анимации
        holder.isAnimating = false;
        
        Word word = words.get(position);
        holder.bind(word);

        // Настраиваем анимации для текущей карточки
        float scale = context.getResources().getDisplayMetrics().density;
        holder.frontLayout.setCameraDistance(8000 * scale);
        holder.backLayout.setCameraDistance(8000 * scale);

        // Сбрасываем все трансформации
        holder.frontLayout.setAlpha(1.0f);
        holder.backLayout.setAlpha(1.0f);

        // Устанавливаем начальное состояние карточки
        if (isFlipped[position]) {
            holder.frontLayout.setVisibility(View.GONE);
            holder.backLayout.setVisibility(View.VISIBLE);
            holder.frontLayout.setRotationY(180f);
            holder.backLayout.setRotationY(0f);
        } else {
            holder.frontLayout.setVisibility(View.VISIBLE);
            holder.backLayout.setVisibility(View.GONE);
            holder.frontLayout.setRotationY(0f);
            holder.backLayout.setRotationY(180f);
        }

        holder.itemView.setOnClickListener(v -> {
            if (!holder.isAnimating) {
                flipCard(holder, position);
            }
        });
    }

    private void flipCard(WordViewHolder holder, int position) {
        holder.isAnimating = true;
        
        AnimatorSet frontAnim = (AnimatorSet) AnimatorInflater.loadAnimator(context, R.animator.front_animator);
        AnimatorSet backAnim = (AnimatorSet) AnimatorInflater.loadAnimator(context, R.animator.back_animator);

        if (!isFlipped[position]) {
            // Показываем заднюю сторону перед началом анимации
            holder.backLayout.setVisibility(View.VISIBLE);
            
            frontAnim.setTarget(holder.frontLayout);
            backAnim.setTarget(holder.backLayout);
            
            frontAnim.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    holder.frontLayout.setVisibility(View.GONE);
                    holder.isAnimating = false;
                }
            });
        } else {
            // Показываем переднюю сторону перед началом анимации
            holder.frontLayout.setVisibility(View.VISIBLE);
            
            frontAnim.setTarget(holder.backLayout);
            backAnim.setTarget(holder.frontLayout);
            
            frontAnim.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    holder.backLayout.setVisibility(View.GONE);
                    holder.isAnimating = false;
                }
            });
        }

        frontAnim.start();
        backAnim.start();
        isFlipped[position] = !isFlipped[position];
    }

    @Override
    public int getItemCount() {
        return words.size();
    }

    static class WordViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewFront;
        private TextView textViewBack;
        private View frontLayout;
        private View backLayout;
        private boolean isAnimating;

        WordViewHolder(View itemView) {
            super(itemView);
            textViewFront = itemView.findViewById(R.id.textViewFront);
            textViewBack = itemView.findViewById(R.id.textViewBack);
            frontLayout = itemView.findViewById(R.id.frontLayout);
            backLayout = itemView.findViewById(R.id.backLayout);
            isAnimating = false;
        }

        void bind(Word word) {
            // Английское слово на передней стороне
            textViewFront.setText(word.getWord());
            // Перевод на задней стороне
            textViewBack.setText(word.getTranslation());
        }
    }
} 