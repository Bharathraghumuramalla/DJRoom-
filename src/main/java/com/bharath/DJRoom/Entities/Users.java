package com.bharath.DJRoom.Entities;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class Users
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer userId;
    String username;
    String email;
    String password;
    String role ;

    @OneToMany(mappedBy = "Users")
    List<DJLounge> djLounges;

    @OneToMany(mappedBy = "sender")
    List<ChatMessage> chatMessages;

    public Users() {
    }

    public Integer getUserId() {
        return userId;
    }

    public Users(Integer userId, String username, String password, String email, String role, List<DJLounge> djLounges, List<ChatMessage> chatMessages) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
        this.djLounges = djLounges;
        this.chatMessages = chatMessages;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public List<DJLounge> getDjLounges() {
        return djLounges;
    }

    public void setDjLounges(List<DJLounge> djLounges) {
        this.djLounges = djLounges;
    }

    public List<ChatMessage> getChatMessages() {
        return chatMessages;
    }

    public void setChatMessages(List<ChatMessage> chatMessages) {
        this.chatMessages = chatMessages;
    }
}
