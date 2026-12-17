package com.bharath.DJRoom.DTO;


public class LoungeResponse {

    private Integer loungeId;
    private String loungeName;
    private String inviteCode;
    private String createdBy;
    private String status;

    public LoungeResponse(Integer loungeId, String loungeName,
                          String inviteCode, String createdBy,
                          String status) {

        this.loungeId = loungeId;
        this.loungeName = loungeName;
        this.inviteCode = inviteCode;
        this.createdBy = createdBy;
        this.status = status;
    }

    public Integer getLoungeId() {
        return loungeId;
    }

    public String getLoungeName() {
        return loungeName;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public String getStatus() {
        return status;
    }
}

