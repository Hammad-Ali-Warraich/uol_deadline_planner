package com.example.deadlineplanner;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    public interface OnTaskListener {
        void onTaskClick(StudyTask task);
        void onTaskLongClick(StudyTask task);
    }

    private final List<StudyTask> tasks;
    private final OnTaskListener listener;

    public TaskAdapter(List<StudyTask> tasks, OnTaskListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        StudyTask task = tasks.get(position);
        holder.tvTitle.setText(task.getTitle());
        holder.tvCourse.setText(task.getCourse());
        holder.tvType.setText(task.getType());
        holder.tvDueStatus.setText("Due: " + task.getDueDate() + "    " + task.getStatus());
        if ("Quiz".equals(task.getType())) holder.tvType.setBackgroundResource(R.drawable.bg_type_quiz);
        else if ("Project".equals(task.getType())) holder.tvType.setBackgroundResource(R.drawable.bg_type_project);
        else if ("Exam".equals(task.getType())) holder.tvType.setBackgroundResource(R.drawable.bg_type_exam);
        else holder.tvType.setBackgroundResource(R.drawable.bg_type_assignment);
        boolean done = "Done".equals(task.getStatus());
        holder.card.setCardBackgroundColor(done ? Color.parseColor("#EEEEEE") : Color.WHITE);
        holder.tvTitle.setTextColor(done ? Color.GRAY : Color.BLACK);
    }

    @Override public int getItemCount() { return tasks.size(); }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final TextView tvTitle;
        final TextView tvCourse;
        final TextView tvType;
        final TextView tvDueStatus;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardTask);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCourse = itemView.findViewById(R.id.tvCourse);
            tvType = itemView.findViewById(R.id.tvType);
            tvDueStatus = itemView.findViewById(R.id.tvDueStatus);
            itemView.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) listener.onTaskClick(tasks.get(pos));
            });
            itemView.setOnLongClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) listener.onTaskLongClick(tasks.get(pos));
                return true;
            });
        }
    }
}
