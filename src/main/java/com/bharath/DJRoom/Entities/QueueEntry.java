package com.bharath.DJRoom.Entities;

import jakarta.persistence.*;

@Entity
public class QueueEntry
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer queueEntryId;

    @ManyToOne
    @JoinColumn(name = "loungeId")
    DJLounge lounge;

    @ManyToOne
    @JoinColumn(name = "trackId")
    Tracks track;

    @ManyToOne
    @JoinColumn(name = "AddedBy")
    Users addedBy;

    Integer votes;
    Integer position;
    String status;

    public QueueEntry() {
    }

    public Integer getQueueEntryId() {
        return queueEntryId;
    }

    public void setQueueEntryId(Integer queueEntryId) {
        this.queueEntryId = queueEntryId;
    }

    public DJLounge getLounge() {
        return lounge;
    }

    public void setLounge(DJLounge lounge) {
        this.lounge = lounge;
    }

    public Tracks getTrack() {
        return track;
    }

    public void setTrack(Tracks track) {
        this.track = track;
    }

    public Users getAddedBy() {
        return addedBy;
    }

    public void setAddedBy(Users addedBy) {
        this.addedBy = addedBy;
    }

    public Integer getVotes() {
        return votes;
    }

    public void setVotes(Integer votes) {
        this.votes = votes;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public QueueEntry(Integer queueEntryId, DJLounge lounge, Tracks track, Users addedBy, Integer votes, Integer position, String status) {
        this.queueEntryId = queueEntryId;
        this.lounge = lounge;
        this.track = track;
        this.addedBy = addedBy;
        this.votes = votes;
        this.position = position;
        this.status = status;
    }
}
