package com.bharath.DJRoom.ControllerPackage;

import com.bharath.DJRoom.DTO.ChatMessageRequest;
import com.bharath.DJRoom.DTO.ChatMessageResponse;
import com.bharath.DJRoom.ServicePackage.ChatMessageService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
@RequestMapping("/listener/lounges/{loungeId}/messages")
public class ChatMessageController {

    private final ChatMessageService messageService;

    public ChatMessageController(ChatMessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    public ResponseEntity<ChatMessageResponse> sendMessage(
            @PathVariable Integer loungeId,
            @RequestBody ChatMessageRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(messageService.sendMessage(loungeId, request));
    }

    @GetMapping
    public ResponseEntity<List<ChatMessageResponse>> getMessages(
            @PathVariable Integer loungeId) {

        return ResponseEntity.ok(
                messageService.getMessages(loungeId));
    }
}

