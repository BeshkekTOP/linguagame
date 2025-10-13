package com.example.linguagame.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;
import com.example.linguagame.R;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class WordsFragment extends Fragment {
    private ViewPager2 viewPager;
    private TabLayout tabLayout;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_words, container, false);
        tabLayout = view.findViewById(R.id.tabLayoutWords);
        viewPager = view.findViewById(R.id.viewPagerWords);
        viewPager.setAdapter(new WordsTabsAdapter(this));
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            if (position == 0) tab.setText("Слова и статистика");
            else tab.setText("Пройденные уроки");
        }).attach();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    // Tabs adapter (inner static class)
    private static class WordsTabsAdapter extends androidx.viewpager2.adapter.FragmentStateAdapter {
        public WordsTabsAdapter(@NonNull Fragment fragment) { super(fragment); }
        @NonNull @Override public Fragment createFragment(int position) {
            if (position == 0) return new WordsStatsTabFragment();
            return new CompletedLessonsTabFragment();
        }
        @Override public int getItemCount() { return 2; }
    }
} 