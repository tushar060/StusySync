package com.example.studysync.model;

public class TeachingPost {
    private int postId;
    private int studentId;
    private String teacherName;
    private String teacherEmail;
    private String subject;
    private String topics;
    private String description;
    private String availableDays;
    private String availableTimes;
    private String teachingMode; // Online, Offline, Both
    private long createdAt;
    private int isActive;
    private boolean requestSentByCurrentUser; // Helper field for FindTeachers UI state

    public TeachingPost() {
    }

    public TeachingPost(int postId, int studentId, String teacherName, String teacherEmail,
                        String subject, String topics, String description,
                        String availableDays, String availableTimes, String teachingMode,
                        long createdAt, int isActive) {
        this.postId = postId;
        this.studentId = studentId;
        this.teacherName = teacherName;
        this.teacherEmail = teacherEmail;
        this.subject = subject;
        this.topics = topics;
        this.description = description;
        this.availableDays = availableDays;
        this.availableTimes = availableTimes;
        this.teachingMode = teachingMode;
        this.createdAt = createdAt;
        this.isActive = isActive;
    }

    public int getPostId() {
        return postId;
    }

    public void setPostId(int postId) {
        this.postId = postId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getTeacherEmail() {
        return teacherEmail;
    }

    public void setTeacherEmail(String teacherEmail) {
        this.teacherEmail = teacherEmail;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getTopics() {
        return topics;
    }

    public void setTopics(String topics) {
        this.topics = topics;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAvailableDays() {
        return availableDays;
    }

    public void setAvailableDays(String availableDays) {
        this.availableDays = availableDays;
    }

    public String getAvailableTimes() {
        return availableTimes;
    }

    public void setAvailableTimes(String availableTimes) {
        this.availableTimes = availableTimes;
    }

    public String getTeachingMode() {
        return teachingMode;
    }

    public void setTeachingMode(String teachingMode) {
        this.teachingMode = teachingMode;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public int getIsActive() {
        return isActive;
    }

    public void setIsActive(int isActive) {
        this.isActive = isActive;
    }

    public boolean isRequestSentByCurrentUser() {
        return requestSentByCurrentUser;
    }

    public void setRequestSentByCurrentUser(boolean requestSentByCurrentUser) {
        this.requestSentByCurrentUser = requestSentByCurrentUser;
    }
}
