package com.example.studysync.ui.request;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studysync.R;
import com.example.studysync.adapter.SentRequestsAdapter;
import com.example.studysync.database.DatabaseHelper;
import com.example.studysync.model.LearningRequest;
import com.example.studysync.ui.chat.ChatActivity;
import com.example.studysync.util.SessionManager;

import java.util.List;

public class SentRequestsActivity extends AppCompatActivity {

    private ImageView btnBack;
    private RecyclerView rvSentRequests;
    private LinearLayout layoutEmptyState;

    private SentRequestsAdapter adapter;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private int currentStudentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sent_requests);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        currentStudentId = sessionManager.getStudentId();
        databaseHelper = DatabaseHelper.getInstance(this);

        initViews();
        setupRecyclerView();
        loadRequests();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRequests();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        rvSentRequests = findViewById(R.id.rvSentRequests);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new SentRequestsAdapter(this::openChat);
        rvSentRequests.setLayoutManager(new LinearLayoutManager(this));
        rvSentRequests.setAdapter(adapter);
    }

    private void openChat(LearningRequest request) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra(ChatActivity.EXTRA_REQUEST_ID, request.getRequestId());
        intent.putExtra(ChatActivity.EXTRA_OTHER_NAME, request.getTeacherName());
        intent.putExtra(ChatActivity.EXTRA_OTHER_EMAIL, request.getTeacherEmail());
        intent.putExtra(ChatActivity.EXTRA_SUBJECT, request.getSubject());
        startActivity(intent);
    }

    private void loadRequests() {
        List<LearningRequest> list = databaseHelper.getSentRequests(currentStudentId);
        if (list.isEmpty()) {
            rvSentRequests.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            rvSentRequests.setVisibility(View.VISIBLE);
            adapter.setRequests(list);
        }
    }
}
