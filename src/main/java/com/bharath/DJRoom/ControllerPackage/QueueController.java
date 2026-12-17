package com.bharath.DJRoom.ControllerPackage;

import com.bharath.DJRoom.DTO.QueueEntryResponse;
import com.bharath.DJRoom.DTO.VoteResponse;
import com.bharath.DJRoom.ServicePackage.QueueService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
public class QueueController {

    private final QueueService queueService;

    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }

    @PostMapping("/host/lounges/{loungeId}/queue/{trackId}")
    public ResponseEntity<QueueEntryResponse> addTrackToQueue(
            @PathVariable Integer loungeId,
            @PathVariable Integer trackId) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(queueService.addTrackToQueue(loungeId, trackId));
    }


    @GetMapping("/host/lounges/{loungeId}/queue")
    public ResponseEntity<List<QueueEntryResponse>> getLoungeQueue(
            @PathVariable Integer loungeId) {

        return ResponseEntity.ok(
                queueService.getLoungeQueue(loungeId));
    }
    @PutMapping("/listener/queue/{queueEntryId}/vote")
    public ResponseEntity<VoteResponse> voteForTrack(
            @PathVariable Integer queueEntryId) {

        return ResponseEntity.ok(
                queueService.voteForTrack(queueEntryId));
    }
}

