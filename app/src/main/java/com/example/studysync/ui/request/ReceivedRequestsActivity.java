package com.example.studysync.ui.request;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studysync.R;
import com.example.studysync.adapter.ReceivedRequestsAdapter;
import com.example.studysync.database.DatabaseHelper;
import com.example.studysync.model.LearningRequest;
import com.example.studysync.ui.chat.ChatActivity;
import com.example.studysync.util.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

public class ReceivedRequestsActivity extends AppCompatActivity {

    private ImageView btnBack;
    private RecyclerView rvReceivedRequests;
    private LinearLayout layoutEmptyState;

    private ReceivedRequestsAdapter adapter;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private int currentStudentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_received_requests);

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
        rvReceivedRequests = findViewById(R.id.rvReceivedRequests);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new ReceivedRequestsAdapter(new ReceivedRequestsAdapter.OnRequestActionListener() {
            @Override
            public void onAccept(LearningRequest request, int position) {
                showAcceptConfirmation(request, position);
            }

            @Override
            public void onReject(LearningRequest request, int position) {
                showRejectConfirmation(request, position);
            }

            @Override
            public void onChat(LearningRequest request) {
                openChat(request);
            }
        });
        rvReceivedRequests.setLayoutManager(new LinearLayoutManager(this));
        rvReceivedRequests.setAdapter(adapter);
    }

    private void openChat(LearningRequest request) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra(ChatActivity.EXTRA_REQUEST_ID, request.getRequestId());
        intent.putExtra(ChatActivity.EXTRA_OTHER_NAME, request.getRequesterName());
        intent.putExtra(ChatActivity.EXTRA_OTHER_EMAIL, request.getRequesterEmail());
        intent.putExtra(ChatActivity.EXTRA_SUBJECT, request.getSubject());
        startActivity(intent);
    }

    private void loadRequests() {
        List<LearningRequest> list = databaseHelper.getReceivedRequests(currentStudentId);
        if (list.isEmpty()) {
            rvReceivedRequests.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            rvReceivedRequests.setVisibility(View.VISIBLE);
            adapter.setRequests(list);
        }
    }

    private void showAcceptConfirmation(LearningRequest request, int position) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Accept Learning Request")
                .setMessage("Accept request from " + request.getRequesterName() + " for \"" + request.getSubject() + "\"?\n\nBoth of your college email addresses will become visible so you can communicate.")
                .setPositiveButton("Accept", (dialog, which) -> {
                    boolean success = databaseHelper.updateRequestStatus(request.getRequestId(), currentStudentId, LearningRequest.STATUS_ACCEPTED);
                    if (success) {
                        Toast.makeText(ReceivedRequestsActivity.this, "Request accepted! Contact email is now visible.", Toast.LENGTH_SHORT).show();
                        adapter.updateRequestStatus(position, LearningRequest.STATUS_ACCEPTED);
                    } else {
                        Toast.makeText(ReceivedRequestsActivity.this, "Failed to update request", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showRejectConfirmation(LearningRequest request, int position) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Reject Learning Request")
                .setMessage("Are you sure you want to reject the request from " + request.getRequesterName() + "?")
                .setPositiveButton("Reject", (dialog, which) -> {
                    boolean success = databaseHelper.updateRequestStatus(request.getRequestId(), currentStudentId, LearningRequest.STATUS_REJECTED);
                    if (success) {
                        Toast.makeText(ReceivedRequestsActivity.this, "Request rejected.", Toast.LENGTH_SHORT).show();
                        adapter.updateRequestStatus(position, LearningRequest.STATUS_REJECTED);
                    } else {
                        Toast.makeText(ReceivedRequestsActivity.this, "Failed to update request", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
