package com.bharath.DJRoom;

import com.bharath.DJRoom.DTO.QueueEntryResponse;
import com.bharath.DJRoom.DTO.VoteResponse;
import com.bharath.DJRoom.Entities.DJLounge;
import com.bharath.DJRoom.Entities.QueueEntry;
import com.bharath.DJRoom.Entities.Tracks;
import com.bharath.DJRoom.Entities.Users;

import com.bharath.DJRoom.RepositoryPackage.DJLoungeRepository;
import com.bharath.DJRoom.RepositoryPackage.QueueEntryRepository;
import com.bharath.DJRoom.RepositoryPackage.TracksRepository;
import com.bharath.DJRoom.RepositoryPackage.UserRepository;

import com.bharath.DJRoom.ServicePackage.QueueService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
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
class QueueServiceTest {

    @Mock
    private QueueEntryRepository queueRepository;

    @Mock
    private DJLoungeRepository loungeRepository;

    @Mock
    private TracksRepository tracksRepository;

    @Mock
    private UserRepository usersRepository;

    @InjectMocks
    private QueueService queueService;


    @BeforeEach
    void setUp() {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "bharath",
                        "password123"
                )
        );
    }


    @Test
    void shouldAddTrackToQueueSuccessfully() {

        Users user = new Users();
        user.setUsername("bharath");

        DJLounge lounge = new DJLounge();
        lounge.setLoungeId(1);
        lounge.setStatus("ACTIVE");

        Tracks track = new Tracks();
        track.setTrackId(10);
        track.setTitle("Believer");
        track.setArtist("Imagine Dragons");
        track.setDuration("3:24");

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(1))
                .thenReturn(Optional.of(lounge));

        when(tracksRepository.findById(10))
                .thenReturn(Optional.of(track));

        when(queueRepository.findByLoungeOrderByPositionAsc(lounge))
                .thenReturn(Collections.emptyList());

        when(queueRepository.save(any(QueueEntry.class)))
                .thenAnswer(invocation -> {

                    QueueEntry entry = invocation.getArgument(0);
                    entry.setQueueEntryId(100);
                    return entry;
                });

        QueueEntryResponse response =
                queueService.addTrackToQueue(1, 10);

        assertNotNull(response);
        assertEquals(100, response.getQueueEntryId());
        assertEquals(10, response.getTrackId());
        assertEquals("Believer", response.getTitle());
        assertEquals("Imagine Dragons", response.getArtist());
        assertEquals("3:24", response.getDuration());
        assertEquals("bharath", response.getAddedBy());
        assertEquals(0, response.getVotes());
        assertEquals(1, response.getPosition());
        assertEquals("QUEUED", response.getStatus());

        verify(queueRepository).save(any(QueueEntry.class));
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> queueService.addTrackToQueue(1, 10));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("User not found", exception.getReason());

        verify(loungeRepository, never()).findById(anyInt());
        verify(queueRepository, never()).save(any(QueueEntry.class));
    }


    @Test
    void shouldThrowExceptionWhenLoungeDoesNotExist() {

        Users user = new Users();
        user.setUsername("bharath");

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(1))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> queueService.addTrackToQueue(1, 10));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Lounge not found", exception.getReason());

        verify(queueRepository, never()).save(any(QueueEntry.class));
    }

    @Test
    void shouldThrowExceptionWhenTrackDoesNotExist() {

        Users user = new Users();
        user.setUsername("bharath");

        DJLounge lounge = new DJLounge();
        lounge.setLoungeId(1);
        lounge.setStatus("ACTIVE");

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(1))
                .thenReturn(Optional.of(lounge));

        when(tracksRepository.findById(10))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> queueService.addTrackToQueue(1, 10));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Track not found", exception.getReason());

        verify(queueRepository, never()).save(any(QueueEntry.class));
    }




    @Test
    void shouldThrowExceptionWhenAddingTrackToClosedLounge() {

        Users user = new Users();
        user.setUsername("bharath");

        DJLounge lounge = new DJLounge();
        lounge.setLoungeId(1);
        lounge.setStatus("CLOSED");

        Tracks track = new Tracks();
        track.setTrackId(10);

        when(usersRepository.findByusername("bharath"))
                .thenReturn(Optional.of(user));

        when(loungeRepository.findById(1))
                .thenReturn(Optional.of(lounge));

        when(tracksRepository.findById(10))
                .thenReturn(Optional.of(track));

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> queueService.addTrackToQueue(1, 10));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        assertEquals("Cannot add tracks to a closed lounge",
                exception.getReason());

        verify(queueRepository, never()).save(any(QueueEntry.class));
    }




    @Test
    void shouldReturnLoungeQueueSuccessfully() {

        DJLounge lounge = new DJLounge();
        lounge.setLoungeId(1);
        lounge.setStatus("ACTIVE");

        Tracks track1 = new Tracks();
        track1.setTrackId(10);
        track1.setTitle("Believer");
        track1.setArtist("Imagine Dragons");
        track1.setDuration("3:24");

        Tracks track2 = new Tracks();
        track2.setTrackId(20);
        track2.setTitle("Perfect");
        track2.setArtist("Ed Sheeran");
        track2.setDuration("4:23");

        Users user = new Users();
        user.setUsername("bharath");

        QueueEntry entry1 = new QueueEntry();
        entry1.setQueueEntryId(100);
        entry1.setTrack(track1);
        entry1.setAddedBy(user);
        entry1.setVotes(5);
        entry1.setPosition(1);
        entry1.setStatus("QUEUED");

        QueueEntry entry2 = new QueueEntry();
        entry2.setQueueEntryId(101);
        entry2.setTrack(track2);
        entry2.setAddedBy(user);
        entry2.setVotes(3);
        entry2.setPosition(2);
        entry2.setStatus("QUEUED");

        when(loungeRepository.findById(1))
                .thenReturn(Optional.of(lounge));

        when(queueRepository.findByLoungeOrderByPositionAsc(lounge))
                .thenReturn(Arrays.asList(entry1, entry2));

        List<QueueEntryResponse> responses =
                queueService.getLoungeQueue(1);

        assertEquals(2, responses.size());

        assertEquals("Believer", responses.get(0).getTitle());
        assertEquals(5, responses.get(0).getVotes());

        assertEquals("Perfect", responses.get(1).getTitle());
        assertEquals(3, responses.get(1).getVotes());

        verify(queueRepository).findByLoungeOrderByPositionAsc(lounge);
    }

    @Test
    void shouldThrowExceptionWhenLoungeNotFoundWhileGettingQueue() {

        when(loungeRepository.findById(1))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> queueService.getLoungeQueue(1));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Lounge not found", exception.getReason());

        verify(queueRepository, never())
                .findByLoungeOrderByPositionAsc(any(DJLounge.class));
    }

    @Test
    void shouldVoteForTrackSuccessfully() {

        DJLounge lounge = new DJLounge();
        lounge.setLoungeId(1);
        lounge.setStatus("ACTIVE");

        QueueEntry entry = new QueueEntry();
        entry.setQueueEntryId(100);
        entry.setLounge(lounge);
        entry.setVotes(5);

        when(queueRepository.findById(100))
                .thenReturn(Optional.of(entry));

        when(queueRepository.save(any(QueueEntry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VoteResponse response = queueService.voteForTrack(100);

        assertNotNull(response);
        assertEquals("Vote added successfully", response.getMessage());
        assertEquals(100, response.getQueueEntryId());
        assertEquals(6, response.getTotalVotes());

        verify(queueRepository).save(entry);
    }


    @Test
    void shouldSetVoteCountToOneWhenInitiallyNull() {

        DJLounge lounge = new DJLounge();
        lounge.setLoungeId(1);
        lounge.setStatus("ACTIVE");

        QueueEntry entry = new QueueEntry();
        entry.setQueueEntryId(100);
        entry.setLounge(lounge);
        entry.setVotes(null);

        when(queueRepository.findById(100))
                .thenReturn(Optional.of(entry));

        when(queueRepository.save(any(QueueEntry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VoteResponse response = queueService.voteForTrack(100);

        assertEquals(1, response.getTotalVotes());

        verify(queueRepository).save(entry);
    }


    @Test
    void shouldThrowExceptionWhenQueueEntryDoesNotExist() {

        when(queueRepository.findById(100))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> queueService.voteForTrack(100));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Queue entry not found", exception.getReason());

        verify(queueRepository, never()).save(any(QueueEntry.class));
    }

    @Test
    void shouldThrowExceptionWhenVotingInClosedLounge() {

        DJLounge lounge = new DJLounge();
        lounge.setLoungeId(1);
        lounge.setStatus("CLOSED");

        QueueEntry entry = new QueueEntry();
        entry.setQueueEntryId(100);
        entry.setLounge(lounge);
        entry.setVotes(5);

        when(queueRepository.findById(100))
                .thenReturn(Optional.of(entry));

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> queueService.voteForTrack(100));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        assertEquals("Cannot vote in a closed lounge",
                exception.getReason());

        verify(queueRepository, never()).save(any(QueueEntry.class));
    }


    @Test
    void shouldReturnEmptyListWhenQueueIsEmpty() {

        DJLounge lounge = new DJLounge();
        lounge.setLoungeId(1);

        when(loungeRepository.findById(1))
                .thenReturn(Optional.of(lounge));

        when(queueRepository.findByLoungeOrderByPositionAsc(lounge))
                .thenReturn(Collections.emptyList());

        List<QueueEntryResponse> responses =
                queueService.getLoungeQueue(1);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @org.junit.jupiter.api.AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }
}
