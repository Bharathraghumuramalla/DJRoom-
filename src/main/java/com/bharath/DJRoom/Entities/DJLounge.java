package com.bharath.DJRoom.Entities;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class DJLounge
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer loungeId;
    String loungeName;
    String inviteCode;

    @ManyToOne
    @JoinColumn(name = "CreatedBy")
    Users Users;

    String status;

    @OneToMany(mappedBy = "lounge")
    List<QueueEntry> queueEntries;

    @OneToMany(mappedBy = "lounge")
    List<ChatMessage> chatMessages;

    public DJLounge() {
    }

    public Integer getLoungeId() {
        return loungeId;
    }

    public void setLoungeId(Integer loungeId) {
        this.loungeId = loungeId;
    }

    public String getLoungeName() {
        return loungeName;
    }

    public void setLoungeName(String loungeName) {
        this.loungeName = loungeName;
    }

    public Users getUsers() {
        return Users;
    }

    public void setUsers(Users users) {
        Users = users;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<QueueEntry> getQueueEntries() {
        return queueEntries;
    }

    public void setQueueEntries(List<QueueEntry> queueEntries) {
        this.queueEntries = queueEntries;
    }

    public List<ChatMessage> getChatMessages() {
        return chatMessages;
    }

    public void setChatMessages(List<ChatMessage> chatMessages) {
        this.chatMessages = chatMessages;
    }

    public DJLounge(Integer loungeId, String loungeName, String inviteCode, Users users, String status, List<QueueEntry> queueEntries, List<ChatMessage> chatMessages) {
        this.loungeId = loungeId;
        this.loungeName = loungeName;
        this.inviteCode = inviteCode;
        Users = users;
        this.status = status;
        this.queueEntries = queueEntries;
        this.chatMessages = chatMessages;
    }
}
