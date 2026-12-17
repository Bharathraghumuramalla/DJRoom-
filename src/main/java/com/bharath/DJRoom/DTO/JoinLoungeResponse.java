package com.bharath.DJRoom.DTO;


public class JoinLoungeResponse {

    private String message;
    private Integer loungeId;
    private String loungeName;

    public JoinLoungeResponse(String message,
                              Integer loungeId,
                              String loungeName) {

        this.message = message;
        this.loungeId = loungeId;
        this.loungeName = loungeName;
    }

    public String getMessage() {
        return message;
    }

    public Integer getLoungeId() {
        return loungeId;
    }

    public String getLoungeName() {
        return loungeName;
    }
}
