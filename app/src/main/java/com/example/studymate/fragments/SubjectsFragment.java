package com.example.studymate.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.studymate.R;
import com.example.studymate.adapters.SemesterPagerAdapter;
import com.example.studymate.database.DatabaseManager;
import com.example.studymate.models.Subject;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class SubjectsFragment extends Fragment {

    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private FloatingActionButton fabAddSubject;
    private SemesterPagerAdapter pagerAdapter;
    private DatabaseManager dbManager;

    public SubjectsFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_subjects, container, false);

        dbManager = new DatabaseManager(requireContext());

        tabLayout = view.findViewById(R.id.tabLayout);
        viewPager = view.findViewById(R.id.viewPager);
        fabAddSubject = view.findViewById(R.id.fabAddSubject);

        setupViewPager();

        fabAddSubject.setOnClickListener(v -> showAddSubjectDialog());

        return view;
    }

    private void setupViewPager() {
        pagerAdapter = new SemesterPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText("Semestar " + (position + 1));
        }).attach();
    }

    private void showAddSubjectDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_subject, null);

        EditText etName = dialogView.findViewById(R.id.etSubjectName);
        EditText etProfessor = dialogView.findViewById(R.id.etProfessor);
        Spinner spinnerSemester = dialogView.findViewById(R.id.spinnerSemester);

        // Postavi Spinner za semestar (1-8)
        String[] semesters = {"1", "2", "3", "4", "5", "6", "7", "8"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                semesters
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSemester.setAdapter(spinnerAdapter);

        // Postavi trenutni tab kao odabrani semestar
        spinnerSemester.setSelection(tabLayout.getSelectedTabPosition());

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Dodaj predmet")
                .setView(dialogView)
                .setPositiveButton("Dodaj", null)
                .setNegativeButton("Otkaži", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnAdd = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnAdd.setOnClickListener(v -> {
                String name = etName.getText().toString().trim();
                String professor = etProfessor.getText().toString().trim();
                int semester = Integer.parseInt(spinnerSemester.getSelectedItem().toString());

                if (name.isEmpty()) {
                    etName.setError("Naziv predmeta je obavezan");
                    etName.requestFocus();
                    return;
                }

                Subject subject = new Subject(name, professor, semester);
                long id = dbManager.addSubject(subject);

                if (id != -1) {
                    Toast.makeText(requireContext(), "Predmet dodan!", Toast.LENGTH_SHORT).show();
                    refreshSemesterTab(semester);
                    dialog.dismiss();
                } else {
                    Toast.makeText(requireContext(), "Greška pri dodavanju", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    public void refreshSemesterTab(int semester) {
        Fragment fragment = getChildFragmentManager()
                .findFragmentByTag("f" + (semester - 1));
        if (fragment instanceof SemesterFragment) {
            ((SemesterFragment) fragment).loadSubjects();
        }
    }
}