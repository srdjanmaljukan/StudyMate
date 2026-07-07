package com.example.studymate.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.studymate.R;
import com.example.studymate.adapters.SubjectAdapter;
import com.example.studymate.database.DatabaseManager;
import com.example.studymate.models.Subject;

import java.util.List;

public class SemesterFragment extends Fragment {

    private static final String ARG_SEMESTER = "semester";

    private int semester;
    private ListView listView;
    private TextView tvEmpty;
    private DatabaseManager dbManager;
    private SubjectAdapter adapter;
    private List<Subject> subjectList;

    public static SemesterFragment newInstance(int semester) {
        SemesterFragment fragment = new SemesterFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_SEMESTER, semester);
        fragment.setArguments(args);
        return fragment;
    }

    public SemesterFragment() {}

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            semester = getArguments().getInt(ARG_SEMESTER);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_semester, container, false);

        dbManager = new DatabaseManager(requireContext());
        listView = view.findViewById(R.id.listViewSubjects);
        tvEmpty = view.findViewById(R.id.tvEmpty);

        loadSubjects();

        // Klik -> otvori detalje predmeta
        listView.setOnItemClickListener((parent, v, position, id) -> {
            Subject subject = subjectList.get(position);
            openSubjectDetail(subject);
        });

        // Dugi klik -> brisanje
        listView.setOnItemLongClickListener((parent, v, position, id) -> {
            Subject subject = subjectList.get(position);
            showDeleteDialog(subject);
            return true;
        });

        return view;
    }

    public void loadSubjects() {
        subjectList = dbManager.getSubjectsBySemester(semester);

        if (subjectList.isEmpty()) {
            listView.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            listView.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        }

        adapter = new SubjectAdapter(requireContext(), subjectList);
        listView.setAdapter(adapter);
    }

    private void openSubjectDetail(Subject subject) {
        SubjectDetailFragment detailFragment =
                SubjectDetailFragment.newInstance(subject.getId(), subject.getName());

        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, detailFragment)
                .addToBackStack(null)
                .commit();

        androidx.appcompat.app.AppCompatActivity activity =
                (androidx.appcompat.app.AppCompatActivity) requireActivity();
        if (activity.getSupportActionBar() != null) {
            activity.getSupportActionBar().setTitle(subject.getName());
        }
    }

    private void showDeleteDialog(Subject subject) {
        new AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.dialog_delete_title))
                .setMessage("Obrisati predmet \"" + subject.getName() + "\"?\nSvi bodovi ovog predmeta će biti obrisani.")
                .setPositiveButton(getString(R.string.btn_delete), (dialog, which) -> {
                    boolean deleted = dbManager.deleteSubject(subject.getId());
                    if (deleted) {
                        Toast.makeText(requireContext(), "Predmet obrisan", Toast.LENGTH_SHORT).show();
                        loadSubjects();
                    }
                })
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .show();
    }
}