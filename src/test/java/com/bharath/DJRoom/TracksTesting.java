package com.bharath.DJRoom;

import com.bharath.DJRoom.DTO.TrackRequest;
import com.bharath.DJRoom.DTO.TrackResponse;
import com.bharath.DJRoom.Entities.Tracks;
import com.bharath.DJRoom.RepositoryPackage.TracksRepository;
import com.bharath.DJRoom.ServicePackage.TracksService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TracksServiceTest {

    @Mock
    private TracksRepository tracksRepository;

    @InjectMocks
    private TracksService tracksService;

    @Test
    void shouldAddTrackSuccessfully() {

        TrackRequest request = new TrackRequest();
        request.setTitle("Believer");
        request.setArtist("Imagine Dragons");
        request.setDuration("3:24");

        Tracks savedTrack = new Tracks();
        savedTrack.setTrackId(1);
        savedTrack.setTitle("Believer");
        savedTrack.setArtist("Imagine Dragons");
        savedTrack.setDuration("3:24");

        when(tracksRepository.save(any(Tracks.class)))
                .thenReturn(savedTrack);

        TrackResponse response = tracksService.addTrack(request);

        assertNotNull(response);
        assertEquals(1, response.getTrackId());
        assertEquals("Believer", response.getTitle());
        assertEquals("Imagine Dragons", response.getArtist());
        assertEquals("3:24", response.getDuration());

        verify(tracksRepository, times(1))
                .save(any(Tracks.class));
    }

    @Test
    void shouldThrowExceptionWhenTitleIsNull() {

        TrackRequest request = new TrackRequest();
        request.setTitle(null);
        request.setArtist("Imagine Dragons");
        request.setDuration("3:24");

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> tracksService.addTrack(request));

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Track title is required",
                exception.getReason());

        verify(tracksRepository, never()).save(any(Tracks.class));
    }

    @Test
    void shouldThrowExceptionWhenTitleIsBlank() {

        TrackRequest request = new TrackRequest();
        request.setTitle(" ");
        request.setArtist("Imagine Dragons");
        request.setDuration("3:24");

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> tracksService.addTrack(request));

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Track title is required",
                exception.getReason());

        verify(tracksRepository, never()).save(any(Tracks.class));
    }




    @Test
    void shouldThrowExceptionWhenArtistIsNull() {

        TrackRequest request = new TrackRequest();
        request.setTitle("Believer");
        request.setArtist(null);
        request.setDuration("3:24");

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> tracksService.addTrack(request));

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Artist name is required",
                exception.getReason());

        verify(tracksRepository, never()).save(any(Tracks.class));
    }
    @Test
    void shouldThrowExceptionWhenArtistIsBlank() {

        TrackRequest request = new TrackRequest();
        request.setTitle("Believer");
        request.setArtist(" ");
        request.setDuration("3:24");

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> tracksService.addTrack(request));

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Artist name is required",
                exception.getReason());

        verify(tracksRepository, never()).save(any(Tracks.class));
    }
    @Test
    void shouldThrowExceptionWhenDurationIsNull() {

        TrackRequest request = new TrackRequest();
        request.setTitle("Believer");
        request.setArtist("Imagine Dragons");
        request.setDuration(null);

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> tracksService.addTrack(request));

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Track duration is required",
                exception.getReason());

        verify(tracksRepository, never()).save(any(Tracks.class));
    }




    @Test
    void shouldThrowExceptionWhenDurationIsBlank() {

        TrackRequest request = new TrackRequest();
        request.setTitle("Believer");
        request.setArtist("Imagine Dragons");
        request.setDuration(" ");

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> tracksService.addTrack(request));

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals("Track duration is required",
                exception.getReason());

        verify(tracksRepository, never()).save(any(Tracks.class));
    }
    @Test
    void shouldReturnAllTracks() {

        Tracks track1 = new Tracks();
        track1.setTrackId(1);
        track1.setTitle("Believer");
        track1.setArtist("Imagine Dragons");
        track1.setDuration("3:24");

        Tracks track2 = new Tracks();
        track2.setTrackId(2);
        track2.setTitle("Perfect");
        track2.setArtist("Ed Sheeran");
        track2.setDuration("4:23");

        when(tracksRepository.findAll())
                .thenReturn(Arrays.asList(track1, track2));

        List<TrackResponse> responses =
                tracksService.getAllTracks();

        assertEquals(2, responses.size());

        assertEquals("Believer", responses.get(0).getTitle());
        assertEquals("Imagine Dragons", responses.get(0).getArtist());

        assertEquals("Perfect", responses.get(1).getTitle());
        assertEquals("Ed Sheeran", responses.get(1).getArtist());

        verify(tracksRepository, times(1)).findAll();
    }


    @Test
    void shouldReturnEmptyListWhenNoTracksExist() {

        when(tracksRepository.findAll())
                .thenReturn(Collections.emptyList());

        List<TrackResponse> responses =
                tracksService.getAllTracks();

        assertNotNull(responses);
        assertTrue(responses.isEmpty());

        verify(tracksRepository, times(1)).findAll();
    }
}

