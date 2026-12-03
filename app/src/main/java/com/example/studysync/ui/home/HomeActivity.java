package com.example.studysync.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studysync.R;
import com.example.studysync.ui.auth.LoginActivity;
import com.example.studysync.ui.post.CreatePostActivity;
import com.example.studysync.ui.post.FindTeachersActivity;
import com.example.studysync.ui.post.MyPostsActivity;
import com.example.studysync.ui.profile.ProfileActivity;
import com.example.studysync.ui.request.ReceivedRequestsActivity;
import com.example.studysync.ui.request.SentRequestsActivity;
import com.example.studysync.util.SessionManager;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class HomeActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private TextView tvWelcomeUser;
    private ImageView ivHeaderProfile;
    private MaterialCardView cardOfferToTeach;
    private MaterialCardView cardFindTeachers;
    private View navMyTeachingPosts;
    private View navReceivedRequests;
    private View navSentRequests;
    private View navMyProfile;
    private View navLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            navigateToLogin();
            return;
        }

        setContentView(R.layout.activity_home);

        initViews();
        setupListeners();
        updateWelcomeMessage();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!sessionManager.isLoggedIn()) {
            navigateToLogin();
            return;
        }
        updateWelcomeMessage();
    }

    private void initViews() {
        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        ivHeaderProfile = findViewById(R.id.ivHeaderProfile);
        cardOfferToTeach = findViewById(R.id.cardOfferToTeach);
        cardFindTeachers = findViewById(R.id.cardFindTeachers);
        navMyTeachingPosts = findViewById(R.id.navMyTeachingPosts);
        navReceivedRequests = findViewById(R.id.navReceivedRequests);
        navSentRequests = findViewById(R.id.navSentRequests);
        navMyProfile = findViewById(R.id.navMyProfile);
        navLogout = findViewById(R.id.navLogout);
    }

    private void updateWelcomeMessage() {
        String studentName = sessionManager.getStudentName();
        if (studentName != null && !studentName.isEmpty()) {
            tvWelcomeUser.setText("Welcome, " + studentName + "!");
        } else {
            tvWelcomeUser.setText("Welcome!");
        }
    }

    private void setupListeners() {
        // Prominent Button 1: Offer to Teach
        cardOfferToTeach.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, CreatePostActivity.class);
            startActivity(intent);
        });

        // Prominent Button 2: Find a Teacher
        cardFindTeachers.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, FindTeachersActivity.class);
            startActivity(intent);
        });

        // Navigation Menu Item 1: My Teaching Posts
        navMyTeachingPosts.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, MyPostsActivity.class);
            startActivity(intent);
        });

        // Navigation Menu Item 2: Received Requests
        navReceivedRequests.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ReceivedRequestsActivity.class);
            startActivity(intent);
        });

        // Navigation Menu Item 3: Sent Requests
        navSentRequests.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SentRequestsActivity.class);
            startActivity(intent);
        });

        // Navigation Menu Item 4: My Profile
        View.OnClickListener profileClickListener = v -> {
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            startActivity(intent);
        };
        navMyProfile.setOnClickListener(profileClickListener);
        ivHeaderProfile.setOnClickListener(profileClickListener);

        // Navigation Menu Item 5: Logout
        navLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out of StudySync?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logout();
                    Toast.makeText(HomeActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                    navigateToLogin();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
