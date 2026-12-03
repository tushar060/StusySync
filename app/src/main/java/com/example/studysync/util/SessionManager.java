package com.example.studysync.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "studysync_session";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_STUDENT_ID = "student_id";
    private static final String KEY_STUDENT_NAME = "student_name";
    private static final String KEY_STUDENT_EMAIL = "student_email";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void saveSession(int studentId, String name, String email) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_STUDENT_ID, studentId);
        editor.putString(KEY_STUDENT_NAME, name);
        editor.putString(KEY_STUDENT_EMAIL, email);
        editor.apply();
    }

    public void updateStudentName(String name) {
        editor.putString(KEY_STUDENT_NAME, name);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public int getStudentId() {
        return prefs.getInt(KEY_STUDENT_ID, -1);
    }

    public String getStudentName() {
        return prefs.getString(KEY_STUDENT_NAME, "");
    }

    public String getStudentEmail() {
        return prefs.getString(KEY_STUDENT_EMAIL, "");
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}
