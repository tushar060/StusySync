package com.example.studysync.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studysync.R;
import com.example.studysync.database.DatabaseHelper;
import com.example.studysync.model.Student;
import com.example.studysync.ui.home.HomeActivity;
import com.example.studysync.util.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TextView tvGoToRegister;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            navigateToHome();
            return;
        }

        setContentView(R.layout.activity_login);

        databaseHelper = DatabaseHelper.getInstance(this);

        initViews();
        handleIntentExtras();
        setupListeners();
    }

    private void initViews() {
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);
    }

    private void handleIntentExtras() {
        if (getIntent() != null && getIntent().hasExtra("PREFILLED_EMAIL")) {
            String prefilled = getIntent().getStringExtra("PREFILLED_EMAIL");
            if (prefilled != null && etEmail != null) {
                etEmail.setText(prefilled);
                etPassword.requestFocus();
            }
        }
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> performLogin());

        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void performLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        boolean isValid = true;

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError("Email is required");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Please enter a valid email address");
            isValid = false;
        }

        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Password is required");
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        Student student = databaseHelper.loginStudent(email, password);
        if (student != null) {
            sessionManager.saveSession(student.getStudentId(), student.getName(), student.getEmail());
            Toast.makeText(this, "Welcome back, " + student.getName() + "!", Toast.LENGTH_SHORT).show();
            navigateToHome();
        } else {
            // Check if account exists with this email to give specific feedback
            if (databaseHelper.isEmailExists(email)) {
                tilPassword.setError("Incorrect password");
                Toast.makeText(this, "Incorrect password. Please try again.", Toast.LENGTH_SHORT).show();
            } else {
                tilEmail.setError("No account found with this email");
                Toast.makeText(this, "No student account found with this email. Please register.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void navigateToHome() {
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
