package com.example.studymate.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.studymate.R;
import com.example.studymate.models.Grade;

import java.util.List;

public class GradeAdapter extends ArrayAdapter<Grade> {

    private final Context context;
    private final List<Grade> grades;

    public GradeAdapter(Context context, List<Grade> grades) {
        super(context, 0, grades);
        this.context = context;
        this.grades = grades;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_grade, parent, false);
        }

        Grade grade = grades.get(position);

        TextView tvDescription = convertView.findViewById(R.id.tvGradeDescription);
        TextView tvPoints = convertView.findViewById(R.id.tvPoints);
        TextView tvDate = convertView.findViewById(R.id.tvGradeDate);

        tvDescription.setText(grade.getDescription());
        tvPoints.setText(grade.getPoints() + " bod.");
        tvDate.setText(grade.getDate());

        return convertView;
    }
}