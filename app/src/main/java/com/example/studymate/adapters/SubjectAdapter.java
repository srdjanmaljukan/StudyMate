package com.example.studymate.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.studymate.R;
import com.example.studymate.models.Subject;

import java.util.List;

public class SubjectAdapter extends ArrayAdapter<Subject> {

    private final Context context;
    private final List<Subject> subjects;

    public SubjectAdapter(Context context, List<Subject> subjects) {
        super(context, 0, subjects);
        this.context = context;
        this.subjects = subjects;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_subject, parent, false);
        }

        Subject subject = subjects.get(position);

        TextView tvName = convertView.findViewById(R.id.tvSubjectName);
        TextView tvProfessor = convertView.findViewById(R.id.tvProfessor);
        TextView tvPoints = convertView.findViewById(R.id.tvSubjectPoints);
        TextView tvStatus = convertView.findViewById(R.id.tvSubjectStatus);

        tvName.setText(subject.getName());
        tvProfessor.setText(subject.getProfessor() != null && !subject.getProfessor().isEmpty()
                ? "Prof. " + subject.getProfessor()
                : "Profesor nije unesen");

        tvPoints.setText(subject.getTotalPoints() + " / 100 bod.");

        if (subject.isFinalized()) {
            tvStatus.setVisibility(View.VISIBLE);
            tvStatus.setText("Ocjena: " + subject.getFinalGrade());
            tvStatus.setTextColor(ContextCompat.getColor(context, R.color.priorityLow));
        } else {
            tvStatus.setVisibility(View.VISIBLE);
            int grade = calculateGrade(subject.getTotalPoints());
            tvStatus.setText("Trenutno: " + grade);
            tvStatus.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary));
        }

        return convertView;
    }

    private int calculateGrade(int points) {
        if (points <= 50) return 5;
        else if (points <= 60) return 6;
        else if (points <= 70) return 7;
        else if (points <= 80) return 8;
        else if (points <= 90) return 9;
        else return 10;
    }
}