package com.example.studysync;

import org.junit.Test;
import static org.junit.Assert.*;

import com.example.studysync.model.ChatMessage;
import com.example.studysync.model.LearningRequest;
import com.example.studysync.model.Student;
import com.example.studysync.model.TeachingPost;
import com.example.studysync.util.PasswordUtils;

public class StudySyncDatabaseLogicTest {

    @Test
    public void testStudentModel() {
        Student student = new Student(101, "Jane Doe", "jane@college.edu");
        assertEquals(101, student.getStudentId());
        assertEquals("Jane Doe", student.getName());
        assertEquals("jane@college.edu", student.getEmail());
    }

    @Test
    public void testTeachingPostModel() {
        TeachingPost post = new TeachingPost(
                1, 10, "Alan Turing", "turing@college.edu",
                "Algorithms", "Sorting & Searching", "Detailed lectures",
                "Mon, Wed", "10 AM - 12 PM", "Online",
                System.currentTimeMillis(), 1
        );
        assertEquals(1, post.getPostId());
        assertEquals(10, post.getStudentId());
        assertEquals("Alan Turing", post.getTeacherName());
        assertEquals("Algorithms", post.getSubject());
        assertEquals("Online", post.getTeachingMode());
        assertFalse(post.isRequestSentByCurrentUser());
        post.setRequestSentByCurrentUser(true);
        assertTrue(post.isRequestSentByCurrentUser());
    }

    @Test
    public void testLearningRequestModel() {
        LearningRequest req = new LearningRequest();
        req.setRequestId(5);
        req.setPostId(1);
        req.setRequesterId(20);
        req.setRequesterName("Bob Smith");
        req.setRequesterEmail("bob@college.edu");
        req.setStatus(LearningRequest.STATUS_ACCEPTED);
        req.setSubject("Algorithms");
        req.setTeacherName("Alan Turing");
        req.setTeacherEmail("turing@college.edu");

        assertEquals(5, req.getRequestId());
        assertEquals(LearningRequest.STATUS_ACCEPTED, req.getStatus());
        assertEquals("bob@college.edu", req.getRequesterEmail());
        assertEquals("turing@college.edu", req.getTeacherEmail());
    }

    @Test
    public void testPasswordHashingSecurity() {
        String original = "collegePassword2026";
        String hashed = PasswordUtils.hashPassword(original);
        assertNotNull(hashed);
        assertEquals(64, hashed.length());
        assertTrue(PasswordUtils.verifyPassword(original, hashed));
        assertFalse(PasswordUtils.verifyPassword("wrongPassword", hashed));
    }

    @Test
    public void testChatMessageModel() {
        long now = System.currentTimeMillis();
        ChatMessage msg = new ChatMessage(1, 5, 10, "Alan Turing", "Hello! When would you like to study?", now);
        assertEquals(1, msg.getMessageId());
        assertEquals(5, msg.getRequestId());
        assertEquals(10, msg.getSenderId());
        assertEquals("Alan Turing", msg.getSenderName());
        assertEquals("Hello! When would you like to study?", msg.getMessageText());
        assertEquals(now, msg.getSentAt());
    }
}
