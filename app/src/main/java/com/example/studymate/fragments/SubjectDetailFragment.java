package com.example.studymate.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.studymate.R;
import com.example.studymate.adapters.GradeAdapter;
import com.example.studymate.database.DatabaseManager;
import com.example.studymate.models.Grade;
import com.example.studymate.models.Subject;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SubjectDetailFragment extends Fragment {

    private static final String ARG_SUBJECT_ID = "subject_id";
    private static final String ARG_SUBJECT_NAME = "subject_name";

    private int subjectId;
    private String subjectName;

    private TextView tvSubjectTitle, tvTotalPoints, tvCurrentGrade, tvGradeLabel;
    private ListView listViewGrades;
    private TextView tvEmptyGrades;
    private Button btnFinalize;
    private FloatingActionButton fabAddPoints;
    private View cardFinalGrade;

    private DatabaseManager dbManager;
    private GradeAdapter adapter;
    private List<Grade> gradeList;
    private Subject subject;

    public static SubjectDetailFragment newInstance(int subjectId, String subjectName) {
        SubjectDetailFragment fragment = new SubjectDetailFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_SUBJECT_ID, subjectId);
        args.putString(ARG_SUBJECT_NAME, subjectName);
        fragment.setArguments(args);
        return fragment;
    }

    public SubjectDetailFragment() {}

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            subjectId = getArguments().getInt(ARG_SUBJECT_ID);
            subjectName = getArguments().getString(ARG_SUBJECT_NAME);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_subject_detail, container, false);

        dbManager = new DatabaseManager(requireContext());

        tvSubjectTitle = view.findViewById(R.id.tvSubjectTitle);
        tvTotalPoints = view.findViewById(R.id.tvTotalPoints);
        tvCurrentGrade = view.findViewById(R.id.tvCurrentGrade);
        tvGradeLabel = view.findViewById(R.id.tvGradeLabel);
        listViewGrades = view.findViewById(R.id.listViewGrades);
        tvEmptyGrades = view.findViewById(R.id.tvEmptyGrades);
        btnFinalize = view.findViewById(R.id.btnFinalize);
        fabAddPoints = view.findViewById(R.id.fabAddPoints);
        cardFinalGrade = view.findViewById(R.id.cardFinalGrade);

        tvSubjectTitle.setText(subjectName);

        loadData();

        fabAddPoints.setOnClickListener(v -> showAddPointsDialog());
        btnFinalize.setOnClickListener(v -> showFinalizeDialog());

        // Dugi klik na unos bodova za brisanje
        listViewGrades.setOnItemLongClickListener((parent, v, position, id) -> {
            if (!subject.isFinalized()) {
                Grade grade = gradeList.get(position);
                showDeleteGradeDialog(grade);
            }
            return true;
        });

        return view;
    }

    private void loadData() {
        // Dohvati predmet
        List<Subject> subjects = dbManager.getAllSubjects();
        for (Subject s : subjects) {
            if (s.getId() == subjectId) {
                subject = s;
                break;
            }
        }

        if (subject == null) return;

        int totalPoints = dbManager.getTotalPoints(subjectId);
        int currentGrade = dbManager.calculateGrade(totalPoints);

        tvTotalPoints.setText(totalPoints + " / 100");
        tvCurrentGrade.setText(String.valueOf(currentGrade));

        if (subject.isFinalized()) {
            // Predmet zaključen
            btnFinalize.setVisibility(View.GONE);
            fabAddPoints.setVisibility(View.GONE);
            cardFinalGrade.setBackgroundResource(R.drawable.bg_grade_finalized);
            tvGradeLabel.setText("Zaključna ocjena");
            tvCurrentGrade.setText(String.valueOf(subject.getFinalGrade()));
        } else {
            btnFinalize.setVisibility(View.VISIBLE);
            fabAddPoints.setVisibility(View.VISIBLE);
            tvGradeLabel.setText("Trenutna ocjena");
        }

        // Učitaj listu bodova
        gradeList = dbManager.getGradesBySubject(subjectId);

        if (gradeList.isEmpty()) {
            listViewGrades.setVisibility(View.GONE);
            tvEmptyGrades.setVisibility(View.VISIBLE);
        } else {
            listViewGrades.setVisibility(View.VISIBLE);
            tvEmptyGrades.setVisibility(View.GONE);
        }

        adapter = new GradeAdapter(requireContext(), gradeList);
        listViewGrades.setAdapter(adapter);
    }

    private void showAddPointsDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_points, null);

        EditText etDescription = dialogView.findViewById(R.id.etDescription);
        EditText etPoints = dialogView.findViewById(R.id.etPoints);

        // Provjeri koliko bodova je već uneseno
        int usedPoints = dbManager.getTotalPoints(subjectId);
        int remaining = 100 - usedPoints;

        if (remaining <= 0) {
            Toast.makeText(requireContext(),
                    "Već si unio maksimalnih 100 bodova!", Toast.LENGTH_SHORT).show();
            return;
        }

        TextView tvRemaining = dialogView.findViewById(R.id.tvRemainingPoints);
        tvRemaining.setText("Preostalo bodova: " + remaining);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Dodaj bodove")
                .setView(dialogView)
                .setPositiveButton("Dodaj", null)
                .setNegativeButton("Otkaži", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnAdd = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnAdd.setOnClickListener(v -> {
                String description = etDescription.getText().toString().trim();
                String pointsStr = etPoints.getText().toString().trim();

                if (description.isEmpty()) {
                    etDescription.setError("Unesite opis (npr. Kolokvijum 1)");
                    etDescription.requestFocus();
                    return;
                }
                if (pointsStr.isEmpty()) {
                    etPoints.setError("Unesite broj bodova");
                    etPoints.requestFocus();
                    return;
                }

                int points = Integer.parseInt(pointsStr);

                if (points <= 0 || points > 100) {
                    etPoints.setError("Bodovi moraju biti između 1 i 100");
                    etPoints.requestFocus();
                    return;
                }

                if (points > remaining) {
                    etPoints.setError("Možeš unijeti najviše " + remaining + " bodova");
                    etPoints.requestFocus();
                    return;
                }

                String date = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                        .format(new Date());

                Grade grade = new Grade(subjectId, points, description, date);
                long id = dbManager.addGrade(grade);

                if (id != -1) {
                    Toast.makeText(requireContext(), "Bodovi dodani!", Toast.LENGTH_SHORT).show();
                    loadData();
                    dialog.dismiss();
                }
            });
        });

        dialog.show();
    }

    private void showFinalizeDialog() {
        int totalPoints = dbManager.getTotalPoints(subjectId);
        int finalGrade = dbManager.calculateGrade(totalPoints);

        new AlertDialog.Builder(requireContext())
                .setTitle("Zaključi ocjenu")
                .setMessage("Ukupno bodova: " + totalPoints + "\n" +
                        "Zaključna ocjena: " + finalGrade + "\n\n" +
                        "Nakon zaključivanja ne možeš dodavati nove bodove.\n" +
                        "Da li želiš zaključiti ocjenu?")
                .setPositiveButton("Zaključi", (dialog, which) -> {
                    boolean success = dbManager.finalizeSubject(subjectId);
                    if (success) {
                        Toast.makeText(requireContext(),
                                "Ocjena zaključena! Ocjena: " + finalGrade,
                                Toast.LENGTH_LONG).show();
                        loadData();
                    }
                })
                .setNegativeButton("Otkaži", null)
                .show();
    }

    private void showDeleteGradeDialog(Grade grade) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Obriši unos")
                .setMessage("Obrisati \"" + grade.getDescription() + "\" (" + grade.getPoints() + " bodova)?")
                .setPositiveButton("Obriši", (dialog, which) -> {
                    dbManager.deleteGrade(grade.getId());
                    Toast.makeText(requireContext(), "Unos obrisan", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton("Otkaži", null)
                .show();
    }
}
