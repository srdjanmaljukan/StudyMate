package com.example.studymate.fragments;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studymate.R;
import com.example.studymate.adapters.TaskAdapter;
import com.example.studymate.database.DatabaseManager;
import com.example.studymate.models.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Calendar;
import java.util.List;

public class TasksFragment extends Fragment implements TaskAdapter.TaskListener {

    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private FloatingActionButton fabAddTask;
    private DatabaseManager dbManager;
    private TaskAdapter adapter;
    private List<Task> taskList;

    public TasksFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tasks, container, false);

        dbManager = new DatabaseManager(requireContext());
        recyclerView = view.findViewById(R.id.recyclerViewTasks);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        fabAddTask = view.findViewById(R.id.fabAddTask);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        loadTasks();

        fabAddTask.setOnClickListener(v -> showAddTaskDialog(null));

        return view;
    }

    private void loadTasks() {
        taskList = dbManager.getAllTasks();

        if (taskList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        }

        adapter = new TaskAdapter(requireContext(), taskList, this);
        recyclerView.setAdapter(adapter);
    }

    private void showAddTaskDialog(Task existingTask) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_task, null);

        EditText etTitle = dialogView.findViewById(R.id.etTaskTitle);
        EditText etDescription = dialogView.findViewById(R.id.etTaskDescription);
        TextView tvDeadline = dialogView.findViewById(R.id.tvDeadline);
        RadioGroup rgPriority = dialogView.findViewById(R.id.rgPriority);
        Button btnPickDate = dialogView.findViewById(R.id.btnPickDate);

        final String[] selectedDate = {existingTask != null ? existingTask.getDeadline() : ""};

        if (existingTask != null) {
            etTitle.setText(existingTask.getTitle());
            etDescription.setText(existingTask.getDescription());
            tvDeadline.setText(existingTask.getDeadline());
            switch (existingTask.getPriority()) {
                case "high": rgPriority.check(R.id.rbHigh); break;
                case "low": rgPriority.check(R.id.rbLow); break;
                default: rgPriority.check(R.id.rbMedium); break;
            }
        } else {
            rgPriority.check(R.id.rbMedium);
        }

        btnPickDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(requireContext(), (datePicker, year, month, day) -> {
                String date = String.format("%02d.%02d.%04d", day, month + 1, year);
                selectedDate[0] = date;
                tvDeadline.setText(date);
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        String dialogTitle = existingTask != null ? "Uredi zadatak" : "Novi zadatak";

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(dialogTitle)
                .setView(dialogView)
                .setPositiveButton(existingTask != null ? "Sačuvaj" : "Dodaj", null)
                .setNegativeButton("Otkaži", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnSave.setOnClickListener(v -> {
                String title = etTitle.getText().toString().trim();
                String description = etDescription.getText().toString().trim();

                if (title.isEmpty()) {
                    etTitle.setError("Naslov je obavezan");
                    etTitle.requestFocus();
                    return;
                }

                String priority = "medium";
                int checkedId = rgPriority.getCheckedRadioButtonId();
                if (checkedId == R.id.rbHigh) priority = "high";
                else if (checkedId == R.id.rbLow) priority = "low";

                if (existingTask != null) {
                    existingTask.setTitle(title);
                    existingTask.setDescription(description);
                    existingTask.setDeadline(selectedDate[0]);
                    existingTask.setPriority(priority);
                    dbManager.updateTask(existingTask);
                    Toast.makeText(requireContext(), "Zadatak ažuriran!", Toast.LENGTH_SHORT).show();
                } else {
                    Task task = new Task(title, description, selectedDate[0], priority);
                    dbManager.addTask(task);
                    Toast.makeText(requireContext(), "Zadatak dodan!", Toast.LENGTH_SHORT).show();
                }

                loadTasks();
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    @Override
    public void onTaskChecked(Task task, boolean isChecked) {
        dbManager.toggleTaskDone(task.getId(), isChecked);
        loadTasks();
    }

    @Override
    public void onTaskEdit(Task task) {
        showAddTaskDialog(task);
    }

    @Override
    public void onTaskDelete(Task task) {
        new AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.dialog_delete_title))
                .setMessage("Obrisati zadatak \"" + task.getTitle() + "\"?")
                .setPositiveButton(getString(R.string.btn_delete), (dialog, which) -> {
                    dbManager.deleteTask(task.getId());
                    Toast.makeText(requireContext(), "Zadatak obrisan", Toast.LENGTH_SHORT).show();
                    loadTasks();
                })
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .show();
    }
}