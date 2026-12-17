package com.bharath.DJRoom.ControllerPackage;


import com.bharath.DJRoom.DTO.TrackRequest;
import com.bharath.DJRoom.DTO.TrackResponse;
import com.bharath.DJRoom.ServicePackage.TracksService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
public class TracksController {

    private final TracksService tracksService;

    public TracksController(TracksService tracksService) {
        this.tracksService = tracksService;
    }

    @PostMapping("/host/tracks")
    public ResponseEntity<TrackResponse> addTrack(
            @RequestBody TrackRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tracksService.addTrack(request));
    }

    @GetMapping("/listener/tracks")
    public ResponseEntity<List<TrackResponse>> getAllTracks() {

        return ResponseEntity.ok(
                tracksService.getAllTracks());
    }
}
