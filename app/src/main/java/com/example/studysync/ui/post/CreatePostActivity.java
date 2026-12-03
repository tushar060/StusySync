package com.example.studysync.ui.post;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studysync.R;
import com.example.studysync.database.DatabaseHelper;
import com.example.studysync.util.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class CreatePostActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextInputLayout tilSubject, tilTopics, tilDescription, tilAvailableDays, tilAvailableTimes;
    private TextInputEditText etSubject, etTopics, etDescription, etAvailableDays, etAvailableTimes;
    private RadioGroup rgTeachingMode;
    private RadioButton rbOnline, rbOffline, rbBoth;
    private MaterialButton btnSubmitPost;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private int currentStudentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_post);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        currentStudentId = sessionManager.getStudentId();
        databaseHelper = DatabaseHelper.getInstance(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tilSubject = findViewById(R.id.tilSubject);
        tilTopics = findViewById(R.id.tilTopics);
        tilDescription = findViewById(R.id.tilDescription);
        tilAvailableDays = findViewById(R.id.tilAvailableDays);
        tilAvailableTimes = findViewById(R.id.tilAvailableTimes);

        etSubject = findViewById(R.id.etSubject);
        etTopics = findViewById(R.id.etTopics);
        etDescription = findViewById(R.id.etDescription);
        etAvailableDays = findViewById(R.id.etAvailableDays);
        etAvailableTimes = findViewById(R.id.etAvailableTimes);

        rgTeachingMode = findViewById(R.id.rgTeachingMode);
        rbOnline = findViewById(R.id.rbOnline);
        rbOffline = findViewById(R.id.rbOffline);
        rbBoth = findViewById(R.id.rbBoth);

        btnSubmitPost = findViewById(R.id.btnSubmitPost);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnSubmitPost.setOnClickListener(v -> submitPost());
    }

    private void submitPost() {
        tilSubject.setError(null);
        tilTopics.setError(null);
        tilDescription.setError(null);
        tilAvailableDays.setError(null);
        tilAvailableTimes.setError(null);

        String subject = etSubject.getText() != null ? etSubject.getText().toString().trim() : "";
        String topics = etTopics.getText() != null ? etTopics.getText().toString().trim() : "";
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        String availableDays = etAvailableDays.getText() != null ? etAvailableDays.getText().toString().trim() : "";
        String availableTimes = etAvailableTimes.getText() != null ? etAvailableTimes.getText().toString().trim() : "";

        boolean isValid = true;

        if (TextUtils.isEmpty(subject)) {
            tilSubject.setError("Subject name is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(topics)) {
            tilTopics.setError("Topics you can teach are required");
            isValid = false;
        }

        if (TextUtils.isEmpty(description)) {
            tilDescription.setError("Short description is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(availableDays)) {
            tilAvailableDays.setError("Available days are required");
            isValid = false;
        }

        if (TextUtils.isEmpty(availableTimes)) {
            tilAvailableTimes.setError("Available time slots are required");
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        String teachingMode = "Both";
        int checkedId = rgTeachingMode.getCheckedRadioButtonId();
        if (checkedId == R.id.rbOnline) {
            teachingMode = "Online";
        } else if (checkedId == R.id.rbOffline) {
            teachingMode = "Offline";
        }

        long result = databaseHelper.createTeachingPost(
                currentStudentId,
                subject,
                topics,
                description,
                availableDays,
                availableTimes,
                teachingMode
        );

        if (result > 0) {
            Toast.makeText(this, "Teaching post created successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to create post. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}
