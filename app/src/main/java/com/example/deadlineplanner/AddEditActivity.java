package com.example.deadlineplanner;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddEditActivity extends AppCompatActivity {
    private EditText etTitle;
    private EditText etCourse;
    private Spinner spType;
    private TextView tvDueDate;
    private RadioGroup rgStatus;
    private RadioButton rbDone;
    private DatabaseReference tasksRef;
    private String taskId;
    private String dueDate = "";

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);
        etTitle = findViewById(R.id.etTitle);
        etCourse = findViewById(R.id.etCourse);
        spType = findViewById(R.id.spType);
        tvDueDate = findViewById(R.id.tvDueDate);
        rgStatus = findViewById(R.id.rgStatus);
        rbDone = findViewById(R.id.rbDone);
        TextView tvHeading = findViewById(R.id.tvHeading);
        Button btnPickDate = findViewById(R.id.btnPickDate);
        Button btnSave = findViewById(R.id.btnSave);

        String[] types = {"Assignment", "Quiz", "Project", "Exam"};
        spType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, types));

        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        tasksRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("tasks");

        taskId = getIntent().getStringExtra("TASK_ID");
        if (taskId != null) {
            tvHeading.setText("Edit Task");
            loadTask(types);
        }

        btnPickDate.setOnClickListener(v -> pickDate());
        btnSave.setOnClickListener(v -> saveTask());
    }

    private void loadTask(String[] types) {
        tasksRef.child(taskId).get().addOnSuccessListener(snapshot -> {
            StudyTask task = snapshot.getValue(StudyTask.class);
            if (task == null) return;
            etTitle.setText(task.getTitle());
            etCourse.setText(task.getCourse());
            dueDate = task.getDueDate();
            tvDueDate.setText("Due date: " + dueDate);
            for (int i = 0; i < types.length; i++) {
                if (types[i].equals(task.getType())) spType.setSelection(i);
            }
            if ("Done".equals(task.getStatus())) rbDone.setChecked(true);
        });
    }

    private void pickDate() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            dueDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
            tvDueDate.setText("Due date: " + dueDate);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String course = etCourse.getText().toString().trim();
        if (title.isEmpty()) {
            etTitle.setError("Enter task title");
            etTitle.requestFocus();
            return;
        }
        if (course.isEmpty()) {
            etCourse.setError("Enter course name");
            etCourse.requestFocus();
            return;
        }
        if (dueDate.isEmpty()) {
            Toast.makeText(this, "Please pick a due date", Toast.LENGTH_SHORT).show();
            return;
        }
        String type = spType.getSelectedItem().toString();
        String status = rgStatus.getCheckedRadioButtonId() == R.id.rbDone ? "Done" : "Pending";

        if (taskId == null) {
            // Create
            String id = tasksRef.push().getKey();
            StudyTask task = new StudyTask(id, title, course, type, dueDate, "Pending");
            tasksRef.child(id).setValue(task)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
        } else {
            // Update only edited fields, same id
            Map<String, Object> map = new HashMap<>();
            map.put("title", title);
            map.put("course", course);
            map.put("type", type);
            map.put("dueDate", dueDate);
            map.put("status", status);
            tasksRef.child(taskId).updateChildren(map)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
        }
    }
}
