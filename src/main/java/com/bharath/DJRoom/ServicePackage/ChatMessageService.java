package com.bharath.DJRoom.ServicePackage;

import com.bharath.DJRoom.DTO.ChatMessageRequest;
import com.bharath.DJRoom.DTO.ChatMessageResponse;
import com.bharath.DJRoom.Entities.ChatMessage;
import com.bharath.DJRoom.Entities.DJLounge;
import com.bharath.DJRoom.Entities.Users;
import com.bharath.DJRoom.RepositoryPackage.ChatMessageRepository;
import com.bharath.DJRoom.RepositoryPackage.DJLoungeRepository;
import com.bharath.DJRoom.RepositoryPackage.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChatMessageService {

    private final ChatMessageRepository messageRepository;
    private final DJLoungeRepository loungeRepository;
    private final UserRepository usersRepository;

    public ChatMessageService(ChatMessageRepository messageRepository,
                              DJLoungeRepository loungeRepository,
                              UserRepository usersRepository)
    {

        this.messageRepository = messageRepository;
        this.loungeRepository = loungeRepository;
        this.usersRepository = usersRepository;
    }

    private Users getLoggedInUser() {

        String username =
                org.springframework.security.core.context
                        .SecurityContextHolder.getContext()
                        .getAuthentication().getName();

        return usersRepository.findByusername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));
    }


    @Transactional
    public ChatMessageResponse sendMessage(
            Integer loungeId,
            ChatMessageRequest request) {

        Users user = getLoggedInUser();

        DJLounge lounge = loungeRepository.findById(loungeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lounge not found"));

        if (request.getMessage() == null ||
                request.getMessage().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Message cannot be empty");
        }

        if ("CLOSED".equals(lounge.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot send messages to a closed lounge");
        }

        ChatMessage chatMessage = new ChatMessage();

        chatMessage.setLounge(lounge);
        chatMessage.setSender(user);
        chatMessage.setMessage(request.getMessage());
        chatMessage.setCreatedAt(LocalDateTime.now());

        ChatMessage savedMessage =
                messageRepository.save(chatMessage);

        return convertToResponse(savedMessage);
    }

    public List<ChatMessageResponse> getMessages(Integer loungeId) {

        DJLounge lounge = loungeRepository.findById(loungeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lounge not found"));

        List<ChatMessage> messages =
                messageRepository
                        .findByLoungeOrderByCreatedAtAsc(lounge);

        List<ChatMessageResponse> responses = new ArrayList<>();

        for (ChatMessage message : messages) {

            responses.add(convertToResponse(message));
        }

        return responses;
    }

    private ChatMessageResponse convertToResponse(
            ChatMessage message) {

        return new ChatMessageResponse(
                message.getMessageId(),
                message.getSender().getUsername(),
                message.getMessage(),
                message.getCreatedAt()
        );
    }
}

