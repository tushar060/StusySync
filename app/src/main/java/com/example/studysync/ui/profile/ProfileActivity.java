package com.example.studysync.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studysync.R;
import com.example.studysync.database.DatabaseHelper;
import com.example.studysync.model.Student;
import com.example.studysync.ui.auth.LoginActivity;
import com.example.studysync.util.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ProfileActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private ImageView btnEditName;
    private MaterialButton btnEditProfile;
    private TextView tvStatPostsCount;
    private TextView tvStatReceivedCount;
    private TextView tvStatSentCount;
    private MaterialButton btnLogout;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private int currentStudentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        databaseHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            navigateToLogin();
            return;
        }

        currentStudentId = sessionManager.getStudentId();

        initViews();
        loadProfileData();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfileData();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        btnEditName = findViewById(R.id.btnEditName);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        tvStatPostsCount = findViewById(R.id.tvStatPostsCount);
        tvStatReceivedCount = findViewById(R.id.tvStatReceivedCount);
        tvStatSentCount = findViewById(R.id.tvStatSentCount);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        View.OnClickListener editListener = v -> showEditNameDialog();
        btnEditName.setOnClickListener(editListener);
        btnEditProfile.setOnClickListener(editListener);

        btnLogout.setOnClickListener(v -> showLogoutConfirmationDialog());
    }

    private void loadProfileData() {
        Student student = databaseHelper.getStudentById(currentStudentId);
        if (student != null) {
            tvProfileName.setText(student.getName());
            tvProfileEmail.setText(student.getEmail());
            // Sync with session if needed
            sessionManager.updateStudentName(student.getName());
        } else {
            tvProfileName.setText(sessionManager.getStudentName());
            tvProfileEmail.setText(sessionManager.getStudentEmail());
        }

        int postsCount = databaseHelper.countTeachingPostsByStudent(currentStudentId);
        int receivedCount = databaseHelper.countReceivedRequestsByStudent(currentStudentId);
        int sentCount = databaseHelper.countSentRequestsByStudent(currentStudentId);

        tvStatPostsCount.setText(String.valueOf(postsCount));
        tvStatReceivedCount.setText(String.valueOf(receivedCount));
        tvStatSentCount.setText(String.valueOf(sentCount));
    }

    private void showEditNameDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle("Edit Profile");

        // Create edit field dynamically with standard margin
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_name, null, false);
        final TextInputLayout tilEditName = dialogView.findViewById(R.id.tilDialogName);
        final TextInputEditText etEditName = dialogView.findViewById(R.id.etDialogName);

        etEditName.setText(tvProfileName.getText().toString());
        if (etEditName.getText() != null) {
            etEditName.setSelection(etEditName.getText().length());
        }

        builder.setView(dialogView);
        builder.setPositiveButton("Save", null); // Set null to handle validation without auto-dismiss
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        // Custom positive button listener for validation
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String newName = etEditName.getText() != null ? etEditName.getText().toString().trim() : "";
            if (TextUtils.isEmpty(newName)) {
                tilEditName.setError("Name cannot be empty");
                return;
            }
            if (newName.length() < 2) {
                tilEditName.setError("Name must be at least 2 characters");
                return;
            }

            boolean updated = databaseHelper.updateStudentName(currentStudentId, newName);
            if (updated) {
                sessionManager.updateStudentName(newName);
                tvProfileName.setText(newName);
                Toast.makeText(ProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            } else {
                Toast.makeText(ProfileActivity.this, "Failed to update profile", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLogoutConfirmationDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out of StudySync?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logout();
                    Toast.makeText(ProfileActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                    navigateToLogin();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
