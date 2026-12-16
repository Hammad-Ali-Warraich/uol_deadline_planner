package com.example.deadlineplanner;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {
    private FirebaseAuth auth;
    private EditText etEmail;
    private EditText etPassword;
    private CheckBox cbRemember;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            openMain();
            return;
        }
        setContentView(R.layout.activity_login);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRemember = findViewById(R.id.cbRemember);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvCreate = findViewById(R.id.tvCreateAccount);

        SharedPreferences prefs = getSharedPreferences("planner", MODE_PRIVATE);
        String savedEmail = prefs.getString("email", "");
        if (!savedEmail.isEmpty()) {
            etEmail.setText(savedEmail);
            cbRemember.setChecked(true);
        }

        btnLogin.setOnClickListener(v -> {
            if (!isValid()) return;
            auth.signInWithEmailAndPassword(email(), password())
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            rememberEmail();
                            openMain();
                        } else {
                            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        tvCreate.setOnClickListener(v -> {
            if (!isValid()) return;
            auth.createUserWithEmailAndPassword(email(), password())
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            rememberEmail();
                            Toast.makeText(this, "Account created", Toast.LENGTH_SHORT).show();
                            openMain();
                        } else {
                            String msg = task.getException() != null
                                    ? task.getException().getMessage() : "Could not create account";
                            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }

    private String email() { return etEmail.getText().toString().trim(); }
    private String password() { return etPassword.getText().toString().trim(); }

    private boolean isValid() {
        if (email().isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email()).matches()) {
            etEmail.setError("Enter a valid email");
            etEmail.requestFocus();
            return false;
        }
        if (password().length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return false;
        }
        return true;
    }

    private void rememberEmail() {
        SharedPreferences prefs = getSharedPreferences("planner", MODE_PRIVATE);
        if (cbRemember.isChecked()) {
            prefs.edit().putString("email", email()).apply();
        } else {
            prefs.edit().remove("email").apply();
        }
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
