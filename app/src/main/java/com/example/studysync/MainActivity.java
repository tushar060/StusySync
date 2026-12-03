package com.example.studysync;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studysync.database.DatabaseHelper;
import com.example.studysync.ui.auth.LoginActivity;
import com.example.studysync.ui.home.HomeActivity;
import com.example.studysync.util.SessionManager;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Seed initial sample teaching posts if database is fresh
        DatabaseHelper.getInstance(this).seedSampleDataIfEmpty();

        SessionManager sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, HomeActivity.class));
        } else {
            startActivity(new Intent(this, LoginActivity.class));
        }
        finish();
    }
}
