package com.example.studymate.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.studymate.fragments.DayFragment;

public class DayPagerAdapter extends FragmentStateAdapter {

    public DayPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return DayFragment.newInstance(position);
    }

    @Override
    public int getItemCount() {
        return 7;
    }
}
