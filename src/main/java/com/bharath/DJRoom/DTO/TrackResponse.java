package com.bharath.DJRoom.DTO;

public class TrackResponse {

    private Integer trackId;
    private String title;
    private String artist;
    private String duration;

    public TrackResponse(Integer trackId, String title,
                         String artist, String duration) {

        this.trackId = trackId;
        this.title = title;
        this.artist = artist;
        this.duration = duration;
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
}
