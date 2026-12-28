package com.example.studysync.ui.chat;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studysync.R;
import com.example.studysync.adapter.ChatAdapter;
import com.example.studysync.database.DatabaseHelper;
import com.example.studysync.model.ChatMessage;
import com.example.studysync.util.SessionManager;

import java.util.List;

public class ChatActivity extends AppCompatActivity {

    public static final String EXTRA_REQUEST_ID = "extra_request_id";
    public static final String EXTRA_OTHER_NAME = "extra_other_name";
    public static final String EXTRA_OTHER_EMAIL = "extra_other_email";
    public static final String EXTRA_SUBJECT = "extra_subject";

    private ImageView btnBack;
    private TextView tvChatUserName, tvChatSubtitle, tvEmptyChatHint;
    private RecyclerView rvChatMessages;
    private LinearLayout layoutEmptyChat;
    private EditText etMessage;
    private View btnSend;
    private TextView chipQuick1, chipQuick2, chipQuick3, chipQuick4;

    private ChatAdapter adapter;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private int currentStudentId;
    private int requestId;
    private String otherName;
    private String otherEmail;
    private String subject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        currentStudentId = sessionManager.getStudentId();
        databaseHelper = DatabaseHelper.getInstance(this);

        requestId = getIntent().getIntExtra(EXTRA_REQUEST_ID, -1);
        otherName = getIntent().getStringExtra(EXTRA_OTHER_NAME);
        otherEmail = getIntent().getStringExtra(EXTRA_OTHER_EMAIL);
        subject = getIntent().getStringExtra(EXTRA_SUBJECT);

        if (requestId == -1) {
            Toast.makeText(this, "Unable to open chat for this request.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupRecyclerView();
        loadMessages();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMessages();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvChatUserName = findViewById(R.id.tvChatUserName);
        tvChatSubtitle = findViewById(R.id.tvChatSubtitle);
        tvEmptyChatHint = findViewById(R.id.tvEmptyChatHint);
        rvChatMessages = findViewById(R.id.rvChatMessages);
        layoutEmptyChat = findViewById(R.id.layoutEmptyChat);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        chipQuick1 = findViewById(R.id.chipQuick1);
        chipQuick2 = findViewById(R.id.chipQuick2);
        chipQuick3 = findViewById(R.id.chipQuick3);
        chipQuick4 = findViewById(R.id.chipQuick4);

        tvChatUserName.setText(otherName != null && !otherName.isEmpty() ? otherName : "Study Partner");

        StringBuilder subtitle = new StringBuilder();
        if (subject != null && !subject.isEmpty()) {
            subtitle.append(subject);
        }
        if (otherEmail != null && !otherEmail.isEmpty()) {
            if (subtitle.length() > 0) {
                subtitle.append(" • ");
            }
            subtitle.append(otherEmail);
        }
        tvChatSubtitle.setText(subtitle.length() > 0 ? subtitle.toString() : "StudySync Chat");

        if (otherName != null && !otherName.isEmpty()) {
            tvEmptyChatHint.setText("Send a message below or tap a quick suggestion to chat with " + otherName + ".");
        }

        btnBack.setOnClickListener(v -> finish());
        btnSend.setOnClickListener(v -> sendCurrentMessage());

        etMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendCurrentMessage();
                return true;
            }
            return false;
        });

        View.OnClickListener quickReplyListener = v -> {
            if (v instanceof TextView) {
                String quickText = ((TextView) v).getText().toString();
                sendMessageText(quickText);
            }
        };
        chipQuick1.setOnClickListener(quickReplyListener);
        chipQuick2.setOnClickListener(quickReplyListener);
        chipQuick3.setOnClickListener(quickReplyListener);
        chipQuick4.setOnClickListener(quickReplyListener);
    }

    private void setupRecyclerView() {
        adapter = new ChatAdapter(currentStudentId);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        rvChatMessages.setLayoutManager(layoutManager);
        rvChatMessages.setAdapter(adapter);
    }

    private void loadMessages() {
        List<ChatMessage> messages = databaseHelper.getChatMessages(requestId);
        if (messages.isEmpty()) {
            rvChatMessages.setVisibility(View.GONE);
            layoutEmptyChat.setVisibility(View.VISIBLE);
        } else {
            layoutEmptyChat.setVisibility(View.GONE);
            rvChatMessages.setVisibility(View.VISIBLE);
            adapter.setMessages(messages);
            rvChatMessages.scrollToPosition(messages.size() - 1);
        }
    }

    private void sendCurrentMessage() {
        String text = etMessage.getText().toString().trim();
        if (text.isEmpty()) {
            return;
        }
        if (sendMessageText(text)) {
            etMessage.setText("");
        }
    }

    private boolean sendMessageText(String text) {
        long rowId = databaseHelper.sendChatMessage(requestId, currentStudentId, text);
        if (rowId > 0) {
            loadMessages();
            return true;
        } else {
            Toast.makeText(this, "Failed to send message", Toast.LENGTH_SHORT).show();
            return false;
        }
    }
}
