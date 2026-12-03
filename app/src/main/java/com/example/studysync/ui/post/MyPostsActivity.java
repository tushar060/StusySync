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
import com.example.studysync.adapter.MyPostsAdapter;
import com.example.studysync.database.DatabaseHelper;
import com.example.studysync.model.TeachingPost;
import com.example.studysync.util.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

public class MyPostsActivity extends AppCompatActivity {

    private ImageView btnBack;
    private RecyclerView rvMyPosts;
    private LinearLayout layoutEmptyState;

    private MyPostsAdapter adapter;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private int currentStudentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_posts);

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
        rvMyPosts = findViewById(R.id.rvMyPosts);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new MyPostsAdapter((post, position) -> showDeleteConfirmation(post, position));
        rvMyPosts.setLayoutManager(new LinearLayoutManager(this));
        rvMyPosts.setAdapter(adapter);
    }

    private void loadPosts() {
        List<TeachingPost> posts = databaseHelper.getPostsByStudent(currentStudentId);
        if (posts.isEmpty()) {
            rvMyPosts.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            rvMyPosts.setVisibility(View.VISIBLE);
            adapter.setPosts(posts);
        }
    }

    private void showDeleteConfirmation(TeachingPost post, int position) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Teaching Post")
                .setMessage("Are you sure you want to delete your post for \"" + post.getSubject() + "\"? Any associated requests will also be removed.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean success = databaseHelper.deleteTeachingPost(post.getPostId(), currentStudentId);
                    if (success) {
                        Toast.makeText(MyPostsActivity.this, "Post deleted successfully", Toast.LENGTH_SHORT).show();
                        adapter.removeItem(position);
                        if (adapter.getItemCount() == 0) {
                            rvMyPosts.setVisibility(View.GONE);
                            layoutEmptyState.setVisibility(View.VISIBLE);
                        }
                    } else {
                        Toast.makeText(MyPostsActivity.this, "Failed to delete post", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
