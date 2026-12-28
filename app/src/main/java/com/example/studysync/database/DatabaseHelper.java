package com.example.studysync.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.studysync.model.Student;
import com.example.studysync.util.PasswordUtils;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "studysync.db";
    private static final int DATABASE_VERSION = 2;

    // Table: Students
    public static final String TABLE_STUDENTS = "Students";
    public static final String COL_STUDENT_ID = "student_id";
    public static final String COL_STUDENT_NAME = "name";
    public static final String COL_STUDENT_EMAIL = "email";
    public static final String COL_PASSWORD_HASH = "password_hash";

    // Table: TeachingPosts
    public static final String TABLE_POSTS = "TeachingPosts";
    public static final String COL_POST_ID = "post_id";
    public static final String COL_POST_STUDENT_ID = "student_id";
    public static final String COL_SUBJECT = "subject";
    public static final String COL_TOPICS = "topics";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_AVAILABLE_DAYS = "available_days";
    public static final String COL_AVAILABLE_TIMES = "available_times";
    public static final String COL_TEACHING_MODE = "teaching_mode";
    public static final String COL_POST_CREATED_AT = "created_at";
    public static final String COL_IS_ACTIVE = "is_active";

    // Table: LearningRequests
    public static final String TABLE_REQUESTS = "LearningRequests";
    public static final String COL_REQUEST_ID = "request_id";
    public static final String COL_REQ_POST_ID = "post_id";
    public static final String COL_REQ_STUDENT_ID = "requester_id";
    public static final String COL_STATUS = "status"; // Pending, Accepted, Rejected
    public static final String COL_REQ_CREATED_AT = "created_at";

    // Table: ChatMessages
    public static final String TABLE_CHAT_MESSAGES = "ChatMessages";
    public static final String COL_MESSAGE_ID = "message_id";
    public static final String COL_CHAT_REQUEST_ID = "request_id";
    public static final String COL_CHAT_SENDER_ID = "sender_id";
    public static final String COL_MESSAGE_TEXT = "message_text";
    public static final String COL_SENT_AT = "sent_at";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Students table
        String createStudentsTable = "CREATE TABLE " + TABLE_STUDENTS + " ("
                + COL_STUDENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_STUDENT_NAME + " TEXT NOT NULL, "
                + COL_STUDENT_EMAIL + " TEXT UNIQUE NOT NULL, "
                + COL_PASSWORD_HASH + " TEXT NOT NULL"
                + ");";
        db.execSQL(createStudentsTable);

        // Create TeachingPosts table
        String createPostsTable = "CREATE TABLE " + TABLE_POSTS + " ("
                + COL_POST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_POST_STUDENT_ID + " INTEGER NOT NULL, "
                + COL_SUBJECT + " TEXT NOT NULL, "
                + COL_TOPICS + " TEXT NOT NULL, "
                + COL_DESCRIPTION + " TEXT, "
                + COL_AVAILABLE_DAYS + " TEXT NOT NULL, "
                + COL_AVAILABLE_TIMES + " TEXT NOT NULL, "
                + COL_TEACHING_MODE + " TEXT NOT NULL, "
                + COL_POST_CREATED_AT + " INTEGER NOT NULL, "
                + COL_IS_ACTIVE + " INTEGER DEFAULT 1, "
                + "FOREIGN KEY (" + COL_POST_STUDENT_ID + ") REFERENCES " + TABLE_STUDENTS + "(" + COL_STUDENT_ID + ") ON DELETE CASCADE"
                + ");";
        db.execSQL(createPostsTable);

        // Create LearningRequests table
        String createRequestsTable = "CREATE TABLE " + TABLE_REQUESTS + " ("
                + COL_REQUEST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_REQ_POST_ID + " INTEGER NOT NULL, "
                + COL_REQ_STUDENT_ID + " INTEGER NOT NULL, "
                + COL_STATUS + " TEXT NOT NULL, "
                + COL_REQ_CREATED_AT + " INTEGER NOT NULL, "
                + "FOREIGN KEY (" + COL_REQ_POST_ID + ") REFERENCES " + TABLE_POSTS + "(" + COL_POST_ID + ") ON DELETE CASCADE, "
                + "FOREIGN KEY (" + COL_REQ_STUDENT_ID + ") REFERENCES " + TABLE_STUDENTS + "(" + COL_STUDENT_ID + ") ON DELETE CASCADE"
                + ");";
        db.execSQL(createRequestsTable);

        // Create ChatMessages table
        String createChatMessagesTable = "CREATE TABLE IF NOT EXISTS " + TABLE_CHAT_MESSAGES + " ("
                + COL_MESSAGE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_CHAT_REQUEST_ID + " INTEGER NOT NULL, "
                + COL_CHAT_SENDER_ID + " INTEGER NOT NULL, "
                + COL_MESSAGE_TEXT + " TEXT NOT NULL, "
                + COL_SENT_AT + " INTEGER NOT NULL, "
                + "FOREIGN KEY (" + COL_CHAT_REQUEST_ID + ") REFERENCES " + TABLE_REQUESTS + "(" + COL_REQUEST_ID + ") ON DELETE CASCADE, "
                + "FOREIGN KEY (" + COL_CHAT_SENDER_ID + ") REFERENCES " + TABLE_STUDENTS + "(" + COL_STUDENT_ID + ") ON DELETE CASCADE"
                + ");";
        db.execSQL(createChatMessagesTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            String createChatMessagesTable = "CREATE TABLE IF NOT EXISTS " + TABLE_CHAT_MESSAGES + " ("
                    + COL_MESSAGE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_CHAT_REQUEST_ID + " INTEGER NOT NULL, "
                    + COL_CHAT_SENDER_ID + " INTEGER NOT NULL, "
                    + COL_MESSAGE_TEXT + " TEXT NOT NULL, "
                    + COL_SENT_AT + " INTEGER NOT NULL, "
                    + "FOREIGN KEY (" + COL_CHAT_REQUEST_ID + ") REFERENCES " + TABLE_REQUESTS + "(" + COL_REQUEST_ID + ") ON DELETE CASCADE, "
                    + "FOREIGN KEY (" + COL_CHAT_SENDER_ID + ") REFERENCES " + TABLE_STUDENTS + "(" + COL_STUDENT_ID + ") ON DELETE CASCADE"
                    + ");";
            db.execSQL(createChatMessagesTable);
        }
    }

    // ==========================================
    // Phase 1: Authentication & Student Management
    // ==========================================

    /**
     * Checks if an email is already registered in the database.
     */
    public boolean isEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS,
                new String[]{COL_STUDENT_ID},
                COL_STUDENT_EMAIL + " = ? COLLATE NOCASE",
                new String[]{email.trim()},
                null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) {
            cursor.close();
        }
        return exists;
    }

    /**
     * Registers a new student.
     * Returns:
     *  - New student ID on success (> 0)
     *  - -2 if email already exists
     *  - -1 if insertion fails
     */
    public long registerStudent(String name, String email, String plainPassword) {
        String trimmedEmail = email.trim().toLowerCase();
        if (isEmailExists(trimmedEmail)) {
            return -2; // Duplicate email
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STUDENT_NAME, name.trim());
        values.put(COL_STUDENT_EMAIL, trimmedEmail);
        values.put(COL_PASSWORD_HASH, PasswordUtils.hashPassword(plainPassword));

        return db.insert(TABLE_STUDENTS, null, values);
    }

    /**
     * Validates student credentials for login.
     * Returns Student object if valid, null otherwise.
     */
    public Student loginStudent(String email, String plainPassword) {
        String trimmedEmail = email.trim().toLowerCase();
        String passwordHash = PasswordUtils.hashPassword(plainPassword);

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS,
                new String[]{COL_STUDENT_ID, COL_STUDENT_NAME, COL_STUDENT_EMAIL},
                COL_STUDENT_EMAIL + " = ? COLLATE NOCASE AND " + COL_PASSWORD_HASH + " = ?",
                new String[]{trimmedEmail, passwordHash},
                null, null, null);

        Student student = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_STUDENT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_NAME));
                String em = cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_EMAIL));
                student = new Student(id, name, em);
            }
            cursor.close();
        }
        return student;
    }

    /**
     * Retrieves student by ID.
     */
    public Student getStudentById(int studentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS,
                new String[]{COL_STUDENT_ID, COL_STUDENT_NAME, COL_STUDENT_EMAIL},
                COL_STUDENT_ID + " = ?",
                new String[]{String.valueOf(studentId)},
                null, null, null);

        Student student = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_STUDENT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_NAME));
                String em = cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_EMAIL));
                student = new Student(id, name, em);
            }
            cursor.close();
        }
        return student;
    }

    /**
     * Updates student profile name.
     */
    public boolean updateStudentName(int studentId, String newName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STUDENT_NAME, newName.trim());
        int rows = db.update(TABLE_STUDENTS, values, COL_STUDENT_ID + " = ?", new String[]{String.valueOf(studentId)});
        return rows > 0;
    }

    /**
     * Count teaching posts created by a student.
     */
    public int countTeachingPostsByStudent(int studentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_POSTS + " WHERE " + COL_POST_STUDENT_ID + " = ?",
                new String[]{String.valueOf(studentId)});
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    /**
     * Count requests received for teaching posts created by a student.
     */
    public int countReceivedRequestsByStudent(int studentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_REQUESTS + " r "
                + "INNER JOIN " + TABLE_POSTS + " p ON r." + COL_REQ_POST_ID + " = p." + COL_POST_ID + " "
                + "WHERE p." + COL_POST_STUDENT_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(studentId)});
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    /**
     * Count learning requests sent by a student.
     */
    public int countSentRequestsByStudent(int studentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_REQUESTS + " WHERE " + COL_REQ_STUDENT_ID + " = ?",
                new String[]{String.valueOf(studentId)});
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    // ==========================================
    // Phase 3 & 4: Teaching Posts & Learning Requests
    // ==========================================

    /**
     * Inserts a new teaching post.
     */
    public long createTeachingPost(int studentId, String subject, String topics,
                                   String description, String availableDays,
                                   String availableTimes, String teachingMode) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_POST_STUDENT_ID, studentId);
        values.put(COL_SUBJECT, subject.trim());
        values.put(COL_TOPICS, topics.trim());
        values.put(COL_DESCRIPTION, description != null ? description.trim() : "");
        values.put(COL_AVAILABLE_DAYS, availableDays.trim());
        values.put(COL_AVAILABLE_TIMES, availableTimes.trim());
        values.put(COL_TEACHING_MODE, teachingMode);
        values.put(COL_POST_CREATED_AT, System.currentTimeMillis());
        values.put(COL_IS_ACTIVE, 1);
        return db.insert(TABLE_POSTS, null, values);
    }

    /**
     * Retrieves teaching posts created by a specific student.
     */
    public java.util.List<com.example.studysync.model.TeachingPost> getPostsByStudent(int studentId) {
        java.util.List<com.example.studysync.model.TeachingPost> list = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT p.*, s." + COL_STUDENT_NAME + ", s." + COL_STUDENT_EMAIL + " "
                + "FROM " + TABLE_POSTS + " p "
                + "INNER JOIN " + TABLE_STUDENTS + " s ON p." + COL_POST_STUDENT_ID + " = s." + COL_STUDENT_ID + " "
                + "WHERE p." + COL_POST_STUDENT_ID + " = ? "
                + "ORDER BY p." + COL_POST_CREATED_AT + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(studentId)});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                com.example.studysync.model.TeachingPost post = new com.example.studysync.model.TeachingPost();
                post.setPostId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_POST_ID)));
                post.setStudentId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_POST_STUDENT_ID)));
                post.setTeacherName(cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_NAME)));
                post.setTeacherEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_EMAIL)));
                post.setSubject(cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT)));
                post.setTopics(cursor.getString(cursor.getColumnIndexOrThrow(COL_TOPICS)));
                post.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
                post.setAvailableDays(cursor.getString(cursor.getColumnIndexOrThrow(COL_AVAILABLE_DAYS)));
                post.setAvailableTimes(cursor.getString(cursor.getColumnIndexOrThrow(COL_AVAILABLE_TIMES)));
                post.setTeachingMode(cursor.getString(cursor.getColumnIndexOrThrow(COL_TEACHING_MODE)));
                post.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_POST_CREATED_AT)));
                post.setIsActive(cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_ACTIVE)));
                list.add(post);
            }
            cursor.close();
        }
        return list;
    }

    /**
     * Retrieves all teaching posts created by OTHER students (for Find Teachers).
     * Also annotates whether current student already sent a request for each post.
     */
    public java.util.List<com.example.studysync.model.TeachingPost> getAvailableTeachingPosts(int currentStudentId) {
        java.util.List<com.example.studysync.model.TeachingPost> list = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT p.*, s." + COL_STUDENT_NAME + ", s." + COL_STUDENT_EMAIL + ", "
                + "(SELECT COUNT(*) FROM " + TABLE_REQUESTS + " r "
                + " WHERE r." + COL_REQ_POST_ID + " = p." + COL_POST_ID + " AND r." + COL_REQ_STUDENT_ID + " = ?) AS req_count "
                + "FROM " + TABLE_POSTS + " p "
                + "INNER JOIN " + TABLE_STUDENTS + " s ON p." + COL_POST_STUDENT_ID + " = s." + COL_STUDENT_ID + " "
                + "WHERE p." + COL_POST_STUDENT_ID + " != ? AND p." + COL_IS_ACTIVE + " = 1 "
                + "ORDER BY p." + COL_POST_CREATED_AT + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(currentStudentId), String.valueOf(currentStudentId)});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                com.example.studysync.model.TeachingPost post = new com.example.studysync.model.TeachingPost();
                post.setPostId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_POST_ID)));
                post.setStudentId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_POST_STUDENT_ID)));
                post.setTeacherName(cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_NAME)));
                post.setTeacherEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_EMAIL)));
                post.setSubject(cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT)));
                post.setTopics(cursor.getString(cursor.getColumnIndexOrThrow(COL_TOPICS)));
                post.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
                post.setAvailableDays(cursor.getString(cursor.getColumnIndexOrThrow(COL_AVAILABLE_DAYS)));
                post.setAvailableTimes(cursor.getString(cursor.getColumnIndexOrThrow(COL_AVAILABLE_TIMES)));
                post.setTeachingMode(cursor.getString(cursor.getColumnIndexOrThrow(COL_TEACHING_MODE)));
                post.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_POST_CREATED_AT)));
                post.setIsActive(cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_ACTIVE)));
                int reqCount = cursor.getInt(cursor.getColumnIndexOrThrow("req_count"));
                post.setRequestSentByCurrentUser(reqCount > 0);
                list.add(post);
            }
            cursor.close();
        }
        return list;
    }

    /**
     * Deletes a teaching post and cascades request cleanup.
     */
    public boolean deleteTeachingPost(int postId, int studentId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            // Delete associated requests first
            db.delete(TABLE_REQUESTS, COL_REQ_POST_ID + " = ?", new String[]{String.valueOf(postId)});
            // Delete post only if belongs to student
            int rows = db.delete(TABLE_POSTS, COL_POST_ID + " = ? AND " + COL_POST_STUDENT_ID + " = ?",
                    new String[]{String.valueOf(postId), String.valueOf(studentId)});
            db.setTransactionSuccessful();
            return rows > 0;
        } finally {
            db.endTransaction();
        }
    }

    /**
     * Checks if a request already exists from student for given post.
     */
    public boolean isRequestAlreadySent(int postId, int requesterId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_REQUESTS,
                new String[]{COL_REQUEST_ID},
                COL_REQ_POST_ID + " = ? AND " + COL_REQ_STUDENT_ID + " = ?",
                new String[]{String.valueOf(postId), String.valueOf(requesterId)},
                null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) {
            cursor.close();
        }
        return exists;
    }

    /**
     * Sends a learning request for a teaching post.
     * Returns:
     *   > 0 on success
     *  -2 if already requested
     *  -3 if requesting own post
     *  -1 on failure
     */
    public long sendLearningRequest(int postId, int requesterId) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Check if post belongs to requester
        Cursor postCursor = db.query(TABLE_POSTS, new String[]{COL_POST_STUDENT_ID},
                COL_POST_ID + " = ?", new String[]{String.valueOf(postId)},
                null, null, null);
        if (postCursor != null) {
            if (postCursor.moveToFirst()) {
                int ownerId = postCursor.getInt(0);
                if (ownerId == requesterId) {
                    postCursor.close();
                    return -3; // Cannot request own post
                }
            }
            postCursor.close();
        }

        if (isRequestAlreadySent(postId, requesterId)) {
            return -2; // Duplicate request
        }

        SQLiteDatabase writeDb = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_REQ_POST_ID, postId);
        values.put(COL_REQ_STUDENT_ID, requesterId);
        values.put(COL_STATUS, com.example.studysync.model.LearningRequest.STATUS_PENDING);
        values.put(COL_REQ_CREATED_AT, System.currentTimeMillis());
        return writeDb.insert(TABLE_REQUESTS, null, values);
    }

    /**
     * Retrieves requests received by a teacher for all their teaching posts.
     */
    public java.util.List<com.example.studysync.model.LearningRequest> getReceivedRequests(int teacherStudentId) {
        java.util.List<com.example.studysync.model.LearningRequest> list = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.*, p." + COL_SUBJECT + ", p." + COL_POST_STUDENT_ID + ", "
                + "s." + COL_STUDENT_NAME + " AS req_name, s." + COL_STUDENT_EMAIL + " AS req_email, "
                + "t." + COL_STUDENT_EMAIL + " AS teacher_email, t." + COL_STUDENT_NAME + " AS teacher_name "
                + "FROM " + TABLE_REQUESTS + " r "
                + "INNER JOIN " + TABLE_POSTS + " p ON r." + COL_REQ_POST_ID + " = p." + COL_POST_ID + " "
                + "INNER JOIN " + TABLE_STUDENTS + " s ON r." + COL_REQ_STUDENT_ID + " = s." + COL_STUDENT_ID + " "
                + "INNER JOIN " + TABLE_STUDENTS + " t ON p." + COL_POST_STUDENT_ID + " = t." + COL_STUDENT_ID + " "
                + "WHERE p." + COL_POST_STUDENT_ID + " = ? "
                + "ORDER BY r." + COL_REQ_CREATED_AT + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(teacherStudentId)});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                com.example.studysync.model.LearningRequest req = new com.example.studysync.model.LearningRequest();
                req.setRequestId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_REQUEST_ID)));
                req.setPostId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_REQ_POST_ID)));
                req.setRequesterId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_REQ_STUDENT_ID)));
                req.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)));
                req.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_REQ_CREATED_AT)));
                req.setSubject(cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT)));
                req.setRequesterName(cursor.getString(cursor.getColumnIndexOrThrow("req_name")));
                req.setRequesterEmail(cursor.getString(cursor.getColumnIndexOrThrow("req_email")));
                req.setTeacherName(cursor.getString(cursor.getColumnIndexOrThrow("teacher_name")));
                req.setTeacherEmail(cursor.getString(cursor.getColumnIndexOrThrow("teacher_email")));
                req.setTeacherStudentId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_POST_STUDENT_ID)));
                list.add(req);
            }
            cursor.close();
        }
        return list;
    }

    /**
     * Retrieves learning requests sent by a student.
     */
    public java.util.List<com.example.studysync.model.LearningRequest> getSentRequests(int requesterId) {
        java.util.List<com.example.studysync.model.LearningRequest> list = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.*, p." + COL_SUBJECT + ", p." + COL_POST_STUDENT_ID + ", "
                + "t." + COL_STUDENT_NAME + " AS teacher_name, t." + COL_STUDENT_EMAIL + " AS teacher_email "
                + "FROM " + TABLE_REQUESTS + " r "
                + "INNER JOIN " + TABLE_POSTS + " p ON r." + COL_REQ_POST_ID + " = p." + COL_POST_ID + " "
                + "INNER JOIN " + TABLE_STUDENTS + " t ON p." + COL_POST_STUDENT_ID + " = t." + COL_STUDENT_ID + " "
                + "WHERE r." + COL_REQ_STUDENT_ID + " = ? "
                + "ORDER BY r." + COL_REQ_CREATED_AT + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(requesterId)});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                com.example.studysync.model.LearningRequest req = new com.example.studysync.model.LearningRequest();
                req.setRequestId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_REQUEST_ID)));
                req.setPostId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_REQ_POST_ID)));
                req.setRequesterId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_REQ_STUDENT_ID)));
                req.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)));
                req.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_REQ_CREATED_AT)));
                req.setSubject(cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT)));
                req.setTeacherName(cursor.getString(cursor.getColumnIndexOrThrow("teacher_name")));
                req.setTeacherEmail(cursor.getString(cursor.getColumnIndexOrThrow("teacher_email")));
                req.setTeacherStudentId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_POST_STUDENT_ID)));
                list.add(req);
            }
            cursor.close();
        }
        return list;
    }

    /**
     * Updates request status (Accept or Reject).
     * Validates that caller is indeed the owner of the teaching post.
     */
    public boolean updateRequestStatus(int requestId, int teacherStudentId, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Verify ownership
        String checkQuery = "SELECT r." + COL_REQUEST_ID + " FROM " + TABLE_REQUESTS + " r "
                + "INNER JOIN " + TABLE_POSTS + " p ON r." + COL_REQ_POST_ID + " = p." + COL_POST_ID + " "
                + "WHERE r." + COL_REQUEST_ID + " = ? AND p." + COL_POST_STUDENT_ID + " = ?";
        Cursor cursor = db.rawQuery(checkQuery, new String[]{String.valueOf(requestId), String.valueOf(teacherStudentId)});
        boolean isOwner = (cursor != null && cursor.moveToFirst());
        if (cursor != null) {
            cursor.close();
        }
        if (!isOwner) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put(COL_STATUS, newStatus);
        int rows = db.update(TABLE_REQUESTS, values, COL_REQUEST_ID + " = ?", new String[]{String.valueOf(requestId)});
        return rows > 0;
    }

    /**
     * Seeds initial sample demo data if database is empty.
     */
    public void seedSampleDataIfEmpty() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_POSTS, null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        if (count > 0) {
            return; // Already populated
        }

        // Insert Demo Teacher Accounts
        long teacher1Id = registerStudent("Prof. Alan Turing (Demo)", "turing.demo@college.edu", "demo1234");
        long teacher2Id = registerStudent("Ada Lovelace (Demo)", "ada.demo@college.edu", "demo1234");
        long teacher3Id = registerStudent("Grace Hopper (Demo)", "grace.demo@college.edu", "demo1234");

        if (teacher1Id <= 0) {
            teacher1Id = 1;
        }
        if (teacher2Id <= 0) {
            teacher2Id = 2;
        }
        if (teacher3Id <= 0) {
            teacher3Id = 3;
        }

        createTeachingPost((int) teacher1Id, "Java Programming",
                "Basic Java, OOP concepts, Polymorphism, Collections & Generics",
                "I can guide beginner and intermediate students in mastering Java syntax and core OOP architecture.",
                "Monday, Wednesday, Friday", "4:00 PM - 6:00 PM", "Both");

        createTeachingPost((int) teacher2Id, "Mathematics",
                "Calculus, Linear Algebra, Matrix Transformations",
                "Peer tutoring focused on university exam preparation and fundamental derivations.",
                "Tuesday, Thursday", "2:00 PM - 4:00 PM", "Online");

        createTeachingPost((int) teacher3Id, "Python",
                "Python fundamentals, Data structures, Scripting and problem solving",
                "Hands-on problem solving sessions with clean coding practices and standard library tips.",
                "Saturday, Sunday", "10:00 AM - 12:00 PM", "Both");

        createTeachingPost((int) teacher1Id, "Data Structures",
                "Arrays, Linked Lists, Stacks, Queues, Binary Trees",
                "Visual walkthroughs and algorithm analysis with asymptotic runtime explanations.",
                "Wednesday, Saturday", "5:00 PM - 7:00 PM", "Offline");
    }

    // ==========================================
    // Phase 5: Two-Person Chat for Accepted Requests
    // ==========================================

    /**
     * Inserts a new chat message for an accepted learning request.
     */
    public long sendChatMessage(int requestId, int senderId, String messageText) {
        if (messageText == null || messageText.trim().isEmpty()) {
            return -1;
        }
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CHAT_REQUEST_ID, requestId);
        values.put(COL_CHAT_SENDER_ID, senderId);
        values.put(COL_MESSAGE_TEXT, messageText.trim());
        values.put(COL_SENT_AT, System.currentTimeMillis());
        return db.insert(TABLE_CHAT_MESSAGES, null, values);
    }

    /**
     * Retrieves all chat messages for a learning request ordered chronologically.
     */
    public java.util.List<com.example.studysync.model.ChatMessage> getChatMessages(int requestId) {
        java.util.List<com.example.studysync.model.ChatMessage> messages = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT m.*, s." + COL_STUDENT_NAME + " AS sender_name "
                + "FROM " + TABLE_CHAT_MESSAGES + " m "
                + "INNER JOIN " + TABLE_STUDENTS + " s ON m." + COL_CHAT_SENDER_ID + " = s." + COL_STUDENT_ID + " "
                + "WHERE m." + COL_CHAT_REQUEST_ID + " = ? "
                + "ORDER BY m." + COL_SENT_AT + " ASC, m." + COL_MESSAGE_ID + " ASC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(requestId)});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                com.example.studysync.model.ChatMessage msg = new com.example.studysync.model.ChatMessage();
                msg.setMessageId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_MESSAGE_ID)));
                msg.setRequestId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_CHAT_REQUEST_ID)));
                msg.setSenderId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_CHAT_SENDER_ID)));
                msg.setSenderName(cursor.getString(cursor.getColumnIndexOrThrow("sender_name")));
                msg.setMessageText(cursor.getString(cursor.getColumnIndexOrThrow(COL_MESSAGE_TEXT)));
                msg.setSentAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_SENT_AT)));
                messages.add(msg);
            }
            cursor.close();
        }
        return messages;
    }
}
