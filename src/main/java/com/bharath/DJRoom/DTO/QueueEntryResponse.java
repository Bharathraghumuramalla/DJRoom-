package com.bharath.DJRoom.DTO;



public class QueueEntryResponse {

    private Integer queueEntryId;
    private Integer trackId;
    private String title;
    private String artist;
    private String duration;
    private String addedBy;
    private Integer votes;
    private Integer position;
    private String status;

    public QueueEntryResponse() {
    }

    public QueueEntryResponse(Integer queueEntryId,
                              Integer trackId,
                              String title,
                              String artist,
                              String duration,
                              String addedBy,
                              Integer votes,
                              Integer position,
                              String status) {

        this.queueEntryId = queueEntryId;
        this.trackId = trackId;
        this.title = title;
        this.artist = artist;
        this.duration = duration;
        this.addedBy = addedBy;
        this.votes = votes;
        this.position = position;
        this.status = status;
    }

    public Integer getQueueEntryId() {
        return queueEntryId;
    }

    public Integer getTrackId() {
        return trackId;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public String getDuration() {
        return duration;
    }

    public String getAddedBy() {
        return addedBy;
    }

    public Integer getVotes() {
        return votes;
    }

    public Integer getPosition() {
        return position;
    }

    public String getStatus() {
        return status;
    }
}

