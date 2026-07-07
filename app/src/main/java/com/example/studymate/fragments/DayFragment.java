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
import com.example.studymate.adapters.ScheduleAdapter;
import com.example.studymate.database.DatabaseManager;
import com.example.studymate.models.ScheduleEntry;

import java.util.List;

public class DayFragment extends Fragment {

    private static final String ARG_DAY = "day";

    private int dayPosition;
    private ListView listView;
    private TextView tvEmpty;
    private DatabaseManager dbManager;
    private ScheduleAdapter adapter;
    private List<ScheduleEntry> entries;

    public static DayFragment newInstance(int dayPosition) {
        DayFragment fragment = new DayFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_DAY, dayPosition);
        fragment.setArguments(args);
        return fragment;
    }

    public DayFragment() {}

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            dayPosition = getArguments().getInt(ARG_DAY);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_day, container, false);

        dbManager = new DatabaseManager(requireContext());
        listView = view.findViewById(R.id.listViewSchedule);
        tvEmpty = view.findViewById(R.id.tvEmpty);

        loadEntries();

        listView.setOnItemLongClickListener((parent, v, position, id) -> {
            showDeleteDialog(entries.get(position));
            return true;
        });

        return view;
    }

    public void loadEntries() {
        entries = dbManager.getScheduleEntriesByDay(dayPosition);

        if (entries.isEmpty()) {
            listView.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            listView.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        }

        adapter = new ScheduleAdapter(requireContext(), entries);
        listView.setAdapter(adapter);
    }

    private void showDeleteDialog(ScheduleEntry entry) {
        new AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.dialog_delete_title))
                .setMessage("Obrisati \"" + entry.getSubjectName() + "\" iz rasporeda?")
                .setPositiveButton(getString(R.string.btn_delete), (dialog, which) -> {
                    dbManager.deleteScheduleEntry(entry.getId());
                    Toast.makeText(requireContext(), "Unos obrisan", Toast.LENGTH_SHORT).show();
                    loadEntries();
                })
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .show();
    }
}
