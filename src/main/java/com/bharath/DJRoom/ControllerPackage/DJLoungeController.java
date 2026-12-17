package com.bharath.DJRoom.ControllerPackage;

import com.bharath.DJRoom.ServicePackage.DJLoungeService;
import org.springframework.web.bind.annotation.RestController;
import com.bharath.DJRoom.DTO.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
public class DJLoungeController {

    private final DJLoungeService loungeService;

    public DJLoungeController(DJLoungeService loungeService) {
        this.loungeService = loungeService;
    }



    @PostMapping("/host/create")
    public ResponseEntity<LoungeResponse> createLounge(
            @RequestBody CreateLoungeRequest request) {

        return ResponseEntity.ok(
                loungeService.createLounge(request));
    }


    @PostMapping("/listener/join/{inviteCode}")
    public ResponseEntity<JoinLoungeResponse> joinLounge(
            @PathVariable String inviteCode) {

        return ResponseEntity.ok(
                loungeService.joinLounge(inviteCode));
    }

    @GetMapping("/host/my")
    public ResponseEntity<List<LoungeResponse>> getMyLounges() {

        return ResponseEntity.ok(
                loungeService.getMyLounges());
    }

    @GetMapping("/host/{loungeId}")
    public ResponseEntity<LoungeResponse> getLoungeDetails(
            @PathVariable Integer loungeId) {

        return ResponseEntity.ok(
                loungeService.getLoungeDetails(loungeId));
    }
    @PutMapping("/host/{loungeId}/close")
    public ResponseEntity<LoungeResponse> closeLounge(
            @PathVariable Integer loungeId) {

        return ResponseEntity.ok(
                loungeService.closeLounge(loungeId));
    }
}

