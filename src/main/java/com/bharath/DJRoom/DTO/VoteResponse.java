package com.bharath.DJRoom.DTO;


public class VoteResponse {

    private String message;
    private Integer queueEntryId;
    private Integer totalVotes;

    public VoteResponse(String message,
                        Integer queueEntryId,
                        Integer totalVotes) {

        this.message = message;
        this.queueEntryId = queueEntryId;
        this.totalVotes = totalVotes;
    }

    public String getMessage() {
        return message;
    }

    public Integer getQueueEntryId() {
        return queueEntryId;
    }

    public VoteResponse() {
    }

    public Integer getTotalVotes() {
        return totalVotes;
    }
}
