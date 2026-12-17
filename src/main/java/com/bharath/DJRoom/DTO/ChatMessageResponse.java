package com.bharath.DJRoom.DTO;
import java.time.LocalDateTime;

public class ChatMessageResponse {

    private Integer messageId;
    private String sender;
    private String message;
    private LocalDateTime createdAt;

    public ChatMessageResponse(Integer messageId,
                               String sender,
                               String message,
                               LocalDateTime createdAt) {

        this.messageId = messageId;
        this.sender = sender;
        this.message = message;
        this.createdAt = createdAt;
    }

    public Integer getMessageId() {
        return messageId;
    }

    public String getSender() {
        return sender;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

