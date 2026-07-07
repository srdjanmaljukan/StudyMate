package com.example.studymate.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.studymate.fragments.SemesterFragment;

public class SemesterPagerAdapter extends FragmentStateAdapter {

    private static final int NUM_SEMESTERS = 8;

    public SemesterPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return SemesterFragment.newInstance(position + 1); // semestar 1-8
    }

    @Override
    public int getItemCount() {
        return NUM_SEMESTERS;
    }
}
