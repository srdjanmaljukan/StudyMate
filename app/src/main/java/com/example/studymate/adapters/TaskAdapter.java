package com.example.studymate.adapters;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studymate.R;
import com.example.studymate.models.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface TaskListener {
        void onTaskChecked(Task task, boolean isChecked);
        void onTaskEdit(Task task);
        void onTaskDelete(Task task);
    }

    private final Context context;
    private final List<Task> tasks;
    private final TaskListener listener;

    public TaskAdapter(Context context, List<Task> tasks, TaskListener listener) {
        this.context = context;
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvDescription.setText(task.getDescription());
        holder.tvDeadline.setText(task.getDeadline() != null && !task.getDeadline().isEmpty()
                ? "📅 " + task.getDeadline() : "");

        // Prioritet boja i tekst
        switch (task.getPriority()) {
            case "high":
                holder.tvPriority.setText("● Visok");
                holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.priorityHigh));
                break;
            case "low":
                holder.tvPriority.setText("● Nizak");
                holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.priorityLow));
                break;
            default:
                holder.tvPriority.setText("● Srednji");
                holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.priorityMedium));
                break;
        }

        // Checkbox — završen zadatak
        holder.checkBox.setOnCheckedChangeListener(null); // Reset da ne trigeruje listener
        holder.checkBox.setChecked(task.isDone());

        if (task.isDone()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setTextColor(ContextCompat.getColor(context, R.color.gray));
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setTextColor(ContextCompat.getColor(context, android.R.color.black));
        }

        holder.checkBox.setOnCheckedChangeListener((btn, isChecked) ->
                listener.onTaskChecked(task, isChecked));

        holder.btnEdit.setOnClickListener(v -> listener.onTaskEdit(task));
        holder.btnDelete.setOnClickListener(v -> listener.onTaskDelete(task));
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        TextView tvTitle, tvDescription, tvDeadline, tvPriority;
        ImageButton btnEdit, btnDelete;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkBoxTask);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvDescription = itemView.findViewById(R.id.tvTaskDescription);
            tvDeadline = itemView.findViewById(R.id.tvTaskDeadline);
            tvPriority = itemView.findViewById(R.id.tvTaskPriority);
            btnEdit = itemView.findViewById(R.id.btnEditTask);
            btnDelete = itemView.findViewById(R.id.btnDeleteTask);
        }
    }
}
