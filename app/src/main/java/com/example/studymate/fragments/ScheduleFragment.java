package com.example.studymate.fragments;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.studymate.R;
import com.example.studymate.adapters.DayPagerAdapter;
import com.example.studymate.database.DatabaseManager;
import com.example.studymate.models.ScheduleEntry;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.Calendar;
import java.util.List;

public class ScheduleFragment extends Fragment {

    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private FloatingActionButton fabAddEntry;
    private DayPagerAdapter pagerAdapter;
    private DatabaseManager dbManager;

    public static final String[] DAYS = {
            "Pon", "Uto", "Sri", "Čet", "Pet", "Sub", "Ned"
    };

    public ScheduleFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_schedule, container, false);

        dbManager = new DatabaseManager(requireContext());
        tabLayout = view.findViewById(R.id.tabLayoutDays);
        viewPager = view.findViewById(R.id.viewPagerDays);
        fabAddEntry = view.findViewById(R.id.fabAddEntry);

        setupViewPager();
        fabAddEntry.setOnClickListener(v -> showAddEntryDialog());

        return view;
    }

    private void setupViewPager() {
        pagerAdapter = new DayPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) ->
                tab.setText(DAYS[position])
        ).attach();

        int today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        viewPager.setCurrentItem(dayOfWeekToPosition(today), false);
    }

    private int dayOfWeekToPosition(int dayOfWeek) {
        switch (dayOfWeek) {
            case Calendar.MONDAY: return 0;
            case Calendar.TUESDAY: return 1;
            case Calendar.WEDNESDAY: return 2;
            case Calendar.THURSDAY: return 3;
            case Calendar.FRIDAY: return 4;
            case Calendar.SATURDAY: return 5;
            default: return 6;
        }
    }

    private void showAddEntryDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_schedule, null);

        Spinner spinnerDay = dialogView.findViewById(R.id.spinnerDay);
        Spinner spinnerSubject = dialogView.findViewById(R.id.spinnerSubject);
        TextView tvTimeFrom = dialogView.findViewById(R.id.tvTimeFrom);
        TextView tvTimeTo = dialogView.findViewById(R.id.tvTimeTo);
        Button btnPickTimeFrom = dialogView.findViewById(R.id.btnPickTimeFrom);
        Button btnPickTimeTo = dialogView.findViewById(R.id.btnPickTimeTo);
        TextView tvRoom = dialogView.findViewById(R.id.etRoom);

        ArrayAdapter<String> dayAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, DAYS);
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDay.setAdapter(dayAdapter);
        spinnerDay.setSelection(viewPager.getCurrentItem());

        List<com.example.studymate.models.Subject> subjects = dbManager.getAllSubjects();
        String[] subjectNames = new String[subjects.size() + 1];
        subjectNames[0] = "-- Odaberi predmet --";
        for (int i = 0; i < subjects.size(); i++) {
            subjectNames[i + 1] = subjects.get(i).getName();
        }
        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, subjectNames);
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSubject.setAdapter(subjectAdapter);

        final String[] timeFrom = {"08:00"};
        final String[] timeTo = {"10:00"};
        tvTimeFrom.setText(timeFrom[0]);
        tvTimeTo.setText(timeTo[0]);

        btnPickTimeFrom.setOnClickListener(v ->
                new TimePickerDialog(requireContext(), (tp, hour, minute) -> {
                    timeFrom[0] = String.format("%02d:%02d", hour, minute);
                    tvTimeFrom.setText(timeFrom[0]);
                }, 8, 0, true).show());

        btnPickTimeTo.setOnClickListener(v ->
                new TimePickerDialog(requireContext(), (tp, hour, minute) -> {
                    timeTo[0] = String.format("%02d:%02d", hour, minute);
                    tvTimeTo.setText(timeTo[0]);
                }, 10, 0, true).show());

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Dodaj u raspored")
                .setView(dialogView)
                .setPositiveButton("Dodaj", null)
                .setNegativeButton("Otkaži", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnAdd = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnAdd.setOnClickListener(v -> {
                if (spinnerSubject.getSelectedItemPosition() == 0) {
                    Toast.makeText(requireContext(), "Odaberi predmet", Toast.LENGTH_SHORT).show();
                    return;
                }

                int dayPosition = spinnerDay.getSelectedItemPosition();
                String subjectName = spinnerSubject.getSelectedItem().toString();
                String room = tvRoom.getText().toString().trim();

                ScheduleEntry entry = new ScheduleEntry(
                        dayPosition, subjectName, timeFrom[0], timeTo[0], room);

                long id = dbManager.addScheduleEntry(entry);
                if (id != -1) {
                    Toast.makeText(requireContext(), "Dodano u raspored!", Toast.LENGTH_SHORT).show();
                    refreshDayTab(dayPosition);
                    dialog.dismiss();
                }
            });
        });

        dialog.show();
    }

    public void refreshDayTab(int dayPosition) {
        Fragment fragment = getChildFragmentManager().findFragmentByTag("f" + dayPosition);
        if (fragment instanceof DayFragment) {
            ((DayFragment) fragment).loadEntries();
        }
    }
}