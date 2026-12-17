package com.bharath.DJRoom;


import com.bharath.DJRoom.DTO.CreateLoungeRequest;
import com.bharath.DJRoom.DTO.JoinLoungeResponse;
import com.bharath.DJRoom.DTO.LoungeResponse;
import com.bharath.DJRoom.Entities.DJLounge;
import com.bharath.DJRoom.Entities.Users;
import com.bharath.DJRoom.RepositoryPackage.DJLoungeRepository;
import com.bharath.DJRoom.RepositoryPackage.UserRepository;
import com.bharath.DJRoom.ServicePackage.DJLoungeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DJLoungeServiceTest {

    @Mock
    private DJLoungeRepository loungeRepository;

    @Mock
    private UserRepository usersRepository;

    private DJLoungeService loungeService;

    private Users user;

    @BeforeEach
    void setUp() {

        loungeService = new DJLoungeService(
                loungeRepository,
                usersRepository,
                usersRepository
        );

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
    void shouldCreateLoungeSuccessfully() {

        CreateLoungeRequest request = new CreateLoungeRequest();
        request.setLoungeName("Weekend DJ");

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.existsByInviteCode(anyString()))
                .thenReturn(false);

        when(loungeRepository.save(any(DJLounge.class)))
                .thenAnswer(invocation -> {
                    DJLounge lounge = invocation.getArgument(0);
                    lounge.setLoungeId(101);
                    return lounge;
                });

        LoungeResponse response =
                loungeService.createLounge(request);

        assertNotNull(response);
        assertEquals(101, response.getLoungeId());
        assertEquals("Weekend DJ", response.getLoungeName());
        assertEquals("bharath", response.getCreatedBy());
        assertEquals("ACTIVE", response.getStatus());
        assertNotNull(response.getInviteCode());
        assertEquals(8, response.getInviteCode().length());

        verify(loungeRepository).save(any(DJLounge.class));
    }

    @Test
    void shouldThrowExceptionWhenLoungeNameIsNull() {

        CreateLoungeRequest request = new CreateLoungeRequest();
        request.setLoungeName(null);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loungeService.createLounge(request)
                );

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Lounge name is required",
                exception.getReason());

        verify(usersRepository, never()).findByusername(anyString());
        verify(loungeRepository, never()).save(any(DJLounge.class));
    }

    @Test
    void shouldThrowExceptionWhenLoungeNameIsBlank() {

        CreateLoungeRequest request = new CreateLoungeRequest();
        request.setLoungeName(" ");

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loungeService.createLounge(request)
                );

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Lounge name is required",
                exception.getReason());

        verify(loungeRepository, never()).save(any(DJLounge.class));
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {

        CreateLoungeRequest request = new CreateLoungeRequest();
        request.setLoungeName("Weekend DJ");

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loungeService.createLounge(request)
                );

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        assertEquals("User not found",
                exception.getReason());

        verify(loungeRepository, never()).save(any(DJLounge.class));
    }

    @Test
    void shouldSaveLoungeWithCorrectDetails() {

        CreateLoungeRequest request = new CreateLoungeRequest();
        request.setLoungeName("Music Night");

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.existsByInviteCode(anyString()))
                .thenReturn(false);

        when(loungeRepository.save(any(DJLounge.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        loungeService.createLounge(request);

        ArgumentCaptor<DJLounge> captor =
                ArgumentCaptor.forClass(DJLounge.class);

        verify(loungeRepository).save(captor.capture());

        DJLounge savedLounge = captor.getValue();

        assertEquals("Music Night", savedLounge.getLoungeName());
        assertEquals(user, savedLounge.getUsers());
        assertEquals("ACTIVE", savedLounge.getStatus());
        assertNotNull(savedLounge.getInviteCode());
    }

    @Test
    void shouldJoinActiveLoungeSuccessfully() {

        DJLounge lounge = new DJLounge();

        lounge.setLoungeId(101);
        lounge.setLoungeName("Weekend DJ");
        lounge.setInviteCode("ABCD1234");
        lounge.setStatus("ACTIVE");
        lounge.setUsers(user);

        when(loungeRepository.findByInviteCode("ABCD1234"))
                .thenReturn(Optional.of(lounge));

        JoinLoungeResponse response =
                loungeService.joinLounge("abcd1234");

        assertNotNull(response);
        assertEquals(101, response.getLoungeId());
        assertEquals("Weekend DJ", response.getLoungeName());

        assertEquals(
                "Invite code validated. Lounge found.",
                response.getMessage()
        );

        verify(loungeRepository).findByInviteCode("ABCD1234");
    }

    @Test
    void shouldThrowExceptionForInvalidInviteCode() {

        when(loungeRepository.findByInviteCode("INVALID1"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loungeService.joinLounge("INVALID1")
                );

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        assertEquals("Invalid invite code",
                exception.getReason());
    }

    @Test
    void shouldThrowExceptionWhenJoiningClosedLounge() {

        DJLounge lounge = new DJLounge();

        lounge.setLoungeId(101);
        lounge.setLoungeName("Weekend DJ");
        lounge.setInviteCode("ABCD1234");
        lounge.setStatus("CLOSED");

        when(loungeRepository.findByInviteCode("ABCD1234"))
                .thenReturn(Optional.of(lounge));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loungeService.joinLounge("ABCD1234")
                );

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Lounge is closed",
                exception.getReason());
    }

    @Test
    void shouldReturnMyLoungesSuccessfully() {

        DJLounge lounge1 = new DJLounge();

        lounge1.setLoungeId(101);
        lounge1.setLoungeName("Weekend DJ");
        lounge1.setInviteCode("ABCD1234");
        lounge1.setStatus("ACTIVE");
        lounge1.setUsers(user);

        DJLounge lounge2 = new DJLounge();

        lounge2.setLoungeId(102);
        lounge2.setLoungeName("Party Night");
        lounge2.setInviteCode("EFGH5678");
        lounge2.setStatus("CLOSED");
        lounge2.setUsers(user);

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findByUsers(user))
                .thenReturn(Arrays.asList(lounge1, lounge2));

        List<LoungeResponse> responses =
                loungeService.getMyLounges();

        assertNotNull(responses);
        assertEquals(2, responses.size());

        assertEquals("Weekend DJ",
                responses.get(0).getLoungeName());

        assertEquals("Party Night",
                responses.get(1).getLoungeName());

        verify(loungeRepository).findByUsers(user);
    }

    @Test
    void shouldReturnEmptyListWhenNoLoungesExist() {

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findByUsers(user))
                .thenReturn(Collections.emptyList());

        List<LoungeResponse> responses =
                loungeService.getMyLounges();

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void shouldGetLoungeDetailsSuccessfully() {

        DJLounge lounge = new DJLounge();

        lounge.setLoungeId(101);
        lounge.setLoungeName("Weekend DJ");
        lounge.setInviteCode("ABCD1234");
        lounge.setStatus("ACTIVE");
        lounge.setUsers(user);

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(101))
                .thenReturn(Optional.of(lounge));

        LoungeResponse response =
                loungeService.getLoungeDetails(101);

        assertNotNull(response);
        assertEquals(101, response.getLoungeId());
        assertEquals("Weekend DJ", response.getLoungeName());
        assertEquals("ABCD1234", response.getInviteCode());
        assertEquals("bharath", response.getCreatedBy());
        assertEquals("ACTIVE", response.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenLoungeNotFound() {

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(101))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loungeService.getLoungeDetails(101)
                );

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        assertEquals("Lounge not found",
                exception.getReason());
    }

    @Test
    void shouldThrowExceptionWhenNonCreatorViewsLounge() {

        Users anotherUser = new Users();
        anotherUser.setUserId(2);
        anotherUser.setUsername("anotherUser");

        DJLounge lounge = new DJLounge();

        lounge.setLoungeId(101);
        lounge.setLoungeName("Weekend DJ");
        lounge.setUsers(anotherUser);

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(101))
                .thenReturn(Optional.of(lounge));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loungeService.getLoungeDetails(101)
                );

        assertEquals(HttpStatus.FORBIDDEN,
                exception.getStatusCode());

        assertEquals("You are not the creator of this lounge",
                exception.getReason());
    }

    @Test
    void shouldCloseLoungeSuccessfully() {

        DJLounge lounge = new DJLounge();

        lounge.setLoungeId(101);
        lounge.setLoungeName("Weekend DJ");
        lounge.setInviteCode("ABCD1234");
        lounge.setStatus("ACTIVE");
        lounge.setUsers(user);

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(101))
                .thenReturn(Optional.of(lounge));

        when(loungeRepository.save(any(DJLounge.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LoungeResponse response =
                loungeService.closeLounge(101);

        assertNotNull(response);
        assertEquals(101, response.getLoungeId());
        assertEquals("CLOSED", response.getStatus());

        verify(loungeRepository).save(lounge);
    }

    @Test
    void shouldThrowExceptionWhenNonCreatorClosesLounge() {

        Users anotherUser = new Users();
        anotherUser.setUserId(2);
        anotherUser.setUsername("anotherUser");

        DJLounge lounge = new DJLounge();

        lounge.setLoungeId(101);
        lounge.setUsers(anotherUser);
        lounge.setStatus("ACTIVE");

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(101))
                .thenReturn(Optional.of(lounge));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loungeService.closeLounge(101)
                );

        assertEquals(HttpStatus.FORBIDDEN,
                exception.getStatusCode());

        assertEquals("Only creator can close the lounge",
                exception.getReason());

        verify(loungeRepository, never()).save(any(DJLounge.class));
    }

    @Test
    void shouldThrowExceptionWhenLoungeIsAlreadyClosed() {

        DJLounge lounge = new DJLounge();

        lounge.setLoungeId(101);
        lounge.setUsers(user);
        lounge.setStatus("CLOSED");

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(101))
                .thenReturn(Optional.of(lounge));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loungeService.closeLounge(101)
                );

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Lounge already closed",
                exception.getReason());

        verify(loungeRepository, never()).save(any(DJLounge.class));
    }

    @Test
    void shouldThrowExceptionWhenLoungeNotFoundWhileClosing() {

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(101))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loungeService.closeLounge(101)
                );

        assertEquals(HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        assertEquals("Lounge not found",
                exception.getReason());

        verify(loungeRepository, never()).save(any(DJLounge.class));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }
}

