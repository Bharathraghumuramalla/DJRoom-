package com.bharath.DJRoom.Entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class ChatMessage
{
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    Integer messageId;

    @ManyToOne
    @JoinColumn(name = "LoungeId")
     DJLounge lounge;

    @ManyToOne
    @JoinColumn(name = "userId")
    Users sender;

    String message;
    LocalDateTime createdAt;

    public ChatMessage() {
    }

    public ChatMessage(Integer messageId, DJLounge lounge, Users sender, String message, LocalDateTime createdAt) {
        this.messageId = messageId;
        this.lounge = lounge;
        this.sender = sender;
        this.message = message;
        this.createdAt = createdAt;
    }

    public Integer getMessageId() {
        return messageId;
    }

    public void setMessageId(Integer messageId) {
        this.messageId = messageId;
    }

    public DJLounge getLounge() {
        return lounge;
    }

    public void setLounge(DJLounge lounge) {
        this.lounge = lounge;
    }

    public Users getSender() {
        return sender;
    }

    public void setSender(Users sender) {
        this.sender = sender;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
