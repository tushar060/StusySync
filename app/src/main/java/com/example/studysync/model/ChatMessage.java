package com.example.studysync.model;

public class ChatMessage {
    private int messageId;
    private int requestId;
    private int senderId;
    private String senderName;
    private String messageText;
    private long sentAt;

    public ChatMessage() {
    }

    public ChatMessage(int messageId, int requestId, int senderId, String senderName, String messageText, long sentAt) {
        this.messageId = messageId;
        this.requestId = requestId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.messageText = messageText;
        this.sentAt = sentAt;
    }

    public int getMessageId() {
        return messageId;
    }

    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getMessageText() {
        return messageText;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public long getSentAt() {
        return sentAt;
    }

    public void setSentAt(long sentAt) {
        this.sentAt = sentAt;
    }
}
