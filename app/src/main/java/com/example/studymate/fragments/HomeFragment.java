package com.example.studymate.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.studymate.R;
import com.example.studymate.database.DatabaseManager;
import com.example.studymate.utils.SharedPrefManager;

public class HomeFragment extends Fragment {

    private TextView tvWelcome, tvPendingTasks, tvTotalSubjects, tvTotalGrades;
    private DatabaseManager dbManager;

    public HomeFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        dbManager = new DatabaseManager(requireContext());

        tvWelcome = view.findViewById(R.id.tvWelcome);
        tvPendingTasks = view.findViewById(R.id.tvPendingTasks);
        tvTotalSubjects = view.findViewById(R.id.tvTotalSubjects);
        tvTotalGrades = view.findViewById(R.id.tvTotalGrades);

        loadData();

        return view;
    }

    private void loadData() {
        String name = SharedPrefManager.getInstance(requireContext()).getUserName();
        tvWelcome.setText("Zdravo, " + name + "! 👋");

        int pendingTasks = dbManager.getPendingTasks().size();
        int totalSubjects = dbManager.getAllSubjects().size();
        int totalGrades = dbManager.getAllGrades().size();

        tvPendingTasks.setText(String.valueOf(pendingTasks));
        tvTotalSubjects.setText(String.valueOf(totalSubjects));
        tvTotalGrades.setText(String.valueOf(totalGrades));
    }
}
