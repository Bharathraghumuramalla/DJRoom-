package com.bharath.DJRoom.Entities;

import jakarta.persistence.*;
import jakarta.persistence.metamodel.ListAttribute;

import java.util.List;

@Entity
public class Tracks
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer trackId;
    String title;
    String artist;
    String duration;

    @OneToMany(mappedBy = "track")
    List<QueueEntry> queueEntries;

    public Tracks() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getTrackId() {
        return trackId;
    }

    public void setTrackId(Integer trackId) {
        this.trackId = trackId;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public List<QueueEntry> getQueueEntries() {
        return queueEntries;
    }

    public void setQueueEntries(List<QueueEntry> queueEntries) {
        this.queueEntries = queueEntries;
    }

    public Tracks(Integer trackId, String title, String artist, String duration, List<QueueEntry> queueEntries) {
        this.trackId = trackId;
        this.title = title;
        this.artist = artist;
        this.duration = duration;
        this.queueEntries = queueEntries;
    }
}
