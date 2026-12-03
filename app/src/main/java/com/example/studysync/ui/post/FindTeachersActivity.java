package com.example.studysync.ui.post;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studysync.R;
import com.example.studysync.adapter.FindTeachersAdapter;
import com.example.studysync.database.DatabaseHelper;
import com.example.studysync.model.TeachingPost;
import com.example.studysync.util.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

public class FindTeachersActivity extends AppCompatActivity {

    private ImageView btnBack;
    private RecyclerView rvFindTeachers;
    private LinearLayout layoutEmptyState;

    private FindTeachersAdapter adapter;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private int currentStudentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_teachers);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        currentStudentId = sessionManager.getStudentId();
        databaseHelper = DatabaseHelper.getInstance(this);

        initViews();
        setupRecyclerView();
        loadPosts();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPosts();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        rvFindTeachers = findViewById(R.id.rvFindTeachers);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new FindTeachersAdapter((post, position) -> showRequestConfirmation(post, position));
        rvFindTeachers.setLayoutManager(new LinearLayoutManager(this));
        rvFindTeachers.setAdapter(adapter);
    }

    private void loadPosts() {
        List<TeachingPost> posts = databaseHelper.getAvailableTeachingPosts(currentStudentId);
        if (posts.isEmpty()) {
            rvFindTeachers.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            rvFindTeachers.setVisibility(View.VISIBLE);
            adapter.setPosts(posts);
        }
    }

    private void showRequestConfirmation(TeachingPost post, int position) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Request to Learn")
                .setMessage("Send learning request to " + post.getTeacherName() + " for \"" + post.getSubject() + "\"?")
                .setPositiveButton("Send Request", (dialog, which) -> {
                    long res = databaseHelper.sendLearningRequest(post.getPostId(), currentStudentId);
                    if (res > 0) {
                        Toast.makeText(FindTeachersActivity.this, "Request sent successfully!", Toast.LENGTH_SHORT).show();
                        adapter.updateItemRequested(position);
                    } else if (res == -2) {
                        Toast.makeText(FindTeachersActivity.this, "You have already sent a request for this post.", Toast.LENGTH_SHORT).show();
                        adapter.updateItemRequested(position);
                    } else if (res == -3) {
                        Toast.makeText(FindTeachersActivity.this, "You cannot request your own post.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(FindTeachersActivity.this, "Failed to send request. Please try again.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
