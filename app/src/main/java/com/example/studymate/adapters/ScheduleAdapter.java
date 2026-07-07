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
import com.example.studymate.models.ScheduleEntry;

import java.util.List;

public class ScheduleAdapter extends ArrayAdapter<ScheduleEntry> {

    private final Context context;
    private final List<ScheduleEntry> entries;

    public ScheduleAdapter(Context context, List<ScheduleEntry> entries) {
        super(context, 0, entries);
        this.context = context;
        this.entries = entries;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_schedule, parent, false);
        }

        ScheduleEntry entry = entries.get(position);

        TextView tvSubject = convertView.findViewById(R.id.tvScheduleSubject);
        TextView tvTime = convertView.findViewById(R.id.tvScheduleTime);
        TextView tvRoom = convertView.findViewById(R.id.tvScheduleRoom);

        tvSubject.setText(entry.getSubjectName());
        tvTime.setText(entry.getTimeFrom() + " – " + entry.getTimeTo());
        tvRoom.setText(entry.getRoom() != null && !entry.getRoom().isEmpty()
                ? "📍 " + entry.getRoom() : "");

        return convertView;
    }
}
