package com.bharath.DJRoom;



import com.bharath.DJRoom.DTO.ChatMessageRequest;
import com.bharath.DJRoom.DTO.ChatMessageResponse;
import com.bharath.DJRoom.Entities.ChatMessage;
import com.bharath.DJRoom.Entities.DJLounge;
import com.bharath.DJRoom.Entities.Users;
import com.bharath.DJRoom.RepositoryPackage.ChatMessageRepository;
import com.bharath.DJRoom.RepositoryPackage.DJLoungeRepository;
import com.bharath.DJRoom.RepositoryPackage.UserRepository;
import com.bharath.DJRoom.ServicePackage.ChatMessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatMessageServiceTest {

    @Mock
    private ChatMessageRepository messageRepository;

    @Mock
    private DJLoungeRepository loungeRepository;

    @Mock
    private UserRepository usersRepository;

    @InjectMocks
    private ChatMessageService chatMessageService;

    private Users user;

    @BeforeEach
    void setUp() {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "bharath",
                        "password123"
                )
        );

        user = new Users();
        user.setUserId(1);
        user.setUsername("bharath");
        user.setEmail("bharath@gmail.com");
        user.setRole("HOST");
    }

    @Test
    void shouldSendMessageSuccessfully() {

        ChatMessageRequest request = new ChatMessageRequest();
        request.setMessage("Hello everyone!");

        DJLounge lounge = new DJLounge();
        lounge.setLoungeId(101);
        lounge.setLoungeName("Weekend DJ");
        lounge.setStatus("ACTIVE");

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(101))
                .thenReturn(Optional.of(lounge));

        when(messageRepository.save(any(ChatMessage.class)))
                .thenAnswer(invocation -> {
                    ChatMessage message = invocation.getArgument(0);
                    message.setMessageId(1);
                    return message;
                });

        ChatMessageResponse response =
                chatMessageService.sendMessage(101, request);

        assertNotNull(response);
        assertEquals(1, response.getMessageId());
        assertEquals("bharath", response.getSender());
        assertEquals("Hello everyone!", response.getMessage());
        assertNotNull(response.getCreatedAt());

        verify(messageRepository).save(any(ChatMessage.class));
    }

    @Test
    void shouldSaveMessageWithCorrectDetails() {

        ChatMessageRequest request = new ChatMessageRequest();
        request.setMessage("Welcome to the lounge!");

        DJLounge lounge = new DJLounge();
        lounge.setLoungeId(101);
        lounge.setStatus("ACTIVE");

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(101))
                .thenReturn(Optional.of(lounge));

        when(messageRepository.save(any(ChatMessage.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        chatMessageService.sendMessage(101, request);

        ArgumentCaptor<ChatMessage> captor =
                ArgumentCaptor.forClass(ChatMessage.class);

        verify(messageRepository).save(captor.capture());

        ChatMessage savedMessage = captor.getValue();

        assertEquals(lounge, savedMessage.getLounge());
        assertEquals(user, savedMessage.getSender());
        assertEquals("Welcome to the lounge!", savedMessage.getMessage());
        assertNotNull(savedMessage.getCreatedAt());
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {

        ChatMessageRequest request = new ChatMessageRequest();
        request.setMessage("Hello!");

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> chatMessageService.sendMessage(101, request)
                );

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        assertEquals("User not found",
                exception.getReason());

        verify(loungeRepository, never()).findById(anyInt());
        verify(messageRepository, never()).save(any(ChatMessage.class));
    }

    @Test
    void shouldThrowExceptionWhenLoungeDoesNotExist() {

        ChatMessageRequest request = new ChatMessageRequest();
        request.setMessage("Hello!");

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(101))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> chatMessageService.sendMessage(101, request)
                );

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        assertEquals("Lounge not found",
                exception.getReason());

        verify(messageRepository, never()).save(any(ChatMessage.class));
    }

    @Test
    void shouldThrowExceptionWhenMessageIsNull() {

        ChatMessageRequest request = new ChatMessageRequest();
        request.setMessage(null);

        DJLounge lounge = new DJLounge();
        lounge.setLoungeId(101);
        lounge.setStatus("ACTIVE");

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(101))
                .thenReturn(Optional.of(lounge));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> chatMessageService.sendMessage(101, request)
                );

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Message cannot be empty",
                exception.getReason());

        verify(messageRepository, never()).save(any(ChatMessage.class));
    }

    @Test
    void shouldThrowExceptionWhenMessageIsBlank() {

        ChatMessageRequest request = new ChatMessageRequest();
        request.setMessage(" ");

        DJLounge lounge = new DJLounge();
        lounge.setLoungeId(101);
        lounge.setStatus("ACTIVE");

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(101))
                .thenReturn(Optional.of(lounge));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> chatMessageService.sendMessage(101, request)
                );

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Message cannot be empty",
                exception.getReason());

        verify(messageRepository, never()).save(any(ChatMessage.class));
    }

    @Test
    void shouldThrowExceptionWhenSendingMessageToClosedLounge() {

        ChatMessageRequest request = new ChatMessageRequest();
        request.setMessage("Hello!");

        DJLounge lounge = new DJLounge();
        lounge.setLoungeId(101);
        lounge.setStatus("CLOSED");

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(101))
                .thenReturn(Optional.of(lounge));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> chatMessageService.sendMessage(101, request)
                );

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals(
                "Cannot send messages to a closed lounge",
                exception.getReason()
        );

        verify(messageRepository, never()).save(any(ChatMessage.class));
    }

    @Test
    void shouldGetMessagesSuccessfully() {

        DJLounge lounge = new DJLounge();
        lounge.setLoungeId(101);
        lounge.setLoungeName("Weekend DJ");

        ChatMessage message1 = new ChatMessage();
        message1.setMessageId(1);
        message1.setSender(user);
        message1.setMessage("Hello everyone!");
        message1.setCreatedAt(LocalDateTime.of(2026, 12, 16, 10, 0));

        ChatMessage message2 = new ChatMessage();
        message2.setMessageId(2);
        message2.setSender(user);
        message2.setMessage("Welcome!");
        message2.setCreatedAt(LocalDateTime.of(2026, 12, 16, 10, 5));

        when(loungeRepository.findById(101))
                .thenReturn(Optional.of(lounge));

        when(messageRepository.findByLoungeOrderByCreatedAtAsc(lounge))
                .thenReturn(Arrays.asList(message1, message2));

        List<ChatMessageResponse> responses =
                chatMessageService.getMessages(101);

        assertNotNull(responses);
        assertEquals(2, responses.size());

        assertEquals("Hello everyone!",
                responses.get(0).getMessage());

        assertEquals("Welcome!",
                responses.get(1).getMessage());

        assertEquals("bharath",
                responses.get(0).getSender());

        verify(messageRepository)
                .findByLoungeOrderByCreatedAtAsc(lounge);
    }

    @Test
    void shouldReturnEmptyListWhenNoMessagesExist() {

        DJLounge lounge = new DJLounge();
        lounge.setLoungeId(101);

        when(loungeRepository.findById(101))
                .thenReturn(Optional.of(lounge));

        when(messageRepository.findByLoungeOrderByCreatedAtAsc(lounge))
                .thenReturn(Collections.emptyList());

        List<ChatMessageResponse> responses =
                chatMessageService.getMessages(101);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenLoungeNotFoundWhileGettingMessages() {

        when(loungeRepository.findById(101))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> chatMessageService.getMessages(101)
                );

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        assertEquals("Lounge not found",
                exception.getReason());

        verify(messageRepository, never())
                .findByLoungeOrderByCreatedAtAsc(any(DJLounge.class));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }
}

