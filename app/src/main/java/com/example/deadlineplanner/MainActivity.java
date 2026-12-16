package com.example.deadlineplanner;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private final List<StudyTask> taskList = new ArrayList<>();
    private TaskAdapter adapter;
    private DatabaseReference tasksRef;
    private Query tasksQuery;
    private ValueEventListener listener;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        tasksRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("tasks");

        RecyclerView rv = findViewById(R.id.rvTasks);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(taskList, new TaskAdapter.OnTaskListener() {
            @Override public void onTaskClick(StudyTask task) {
                Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
                intent.putExtra("TASK_ID", task.getId());
                startActivity(intent);
            }
            @Override public void onTaskLongClick(StudyTask task) {
                confirmDelete(task);
            }
        });
        rv.setAdapter(adapter);
        readTasks();
    }

    private void readTasks() {
        progressBar.setVisibility(View.VISIBLE);
        tasksQuery = tasksRef.orderByChild("dueDate");
        listener = new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                taskList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    StudyTask task = child.getValue(StudyTask.class);
                    if (task != null) taskList.add(task);
                }
                adapter.notifyDataSetChanged();
                progressBar.setVisibility(View.GONE);
                tvEmpty.setVisibility(taskList.isEmpty() ? View.VISIBLE : View.GONE);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };
        tasksQuery.addValueEventListener(listener);
    }

    private void confirmDelete(StudyTask task) {
        new AlertDialog.Builder(this)
                .setTitle("Delete the task " + task.getTitle() + "?")
                .setMessage("This task will be deleted.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> deleteTask(task))
                .show();
    }

    private void deleteTask(StudyTask task) {
        tasksRef.child(task.getId()).removeValue()
                .addOnSuccessListener(unused -> {
                    View root = findViewById(android.R.id.content);
                    Snackbar.make(root, "Task deleted", Snackbar.LENGTH_LONG)
                            .setAction("UNDO", v ->
                                    tasksRef.child(task.getId()).setValue(task))
                            .show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
    }

    @Override public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_add) {
            startActivity(new Intent(this, AddEditActivity.class));
            return true;
        }
        if (item.getItemId() == R.id.action_logout) {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override protected void onDestroy() {
        if (tasksQuery != null && listener != null) {
            tasksQuery.removeEventListener(listener);
        }
        super.onDestroy();
    }
}
