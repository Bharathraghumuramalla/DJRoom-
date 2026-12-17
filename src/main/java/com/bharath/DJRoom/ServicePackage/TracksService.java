package com.bharath.DJRoom.ServicePackage;

import com.bharath.DJRoom.DTO.TrackRequest;
import com.bharath.DJRoom.DTO.TrackResponse;
import com.bharath.DJRoom.RepositoryPackage.TracksRepository;
import org.springframework.stereotype.Service;
import com.bharath.DJRoom.Entities.Tracks;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.util.List;

@Service
public class TracksService {

    private final TracksRepository tracksRepository;

    public TracksService(TracksRepository tracksRepository) {
        this.tracksRepository = tracksRepository;
    }


    public TrackResponse addTrack(TrackRequest request) {

        if (request.getTitle() == null ||
                request.getTitle().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Track title is required");
        }

        if (request.getArtist() == null ||
                request.getArtist().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Artist name is required");
        }

        if (request.getDuration() == null ||
                request.getDuration().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Track duration is required");
        }

        Tracks track = new Tracks();

        track.setTitle(request.getTitle());
        track.setArtist(request.getArtist());
        track.setDuration(request.getDuration());

        Tracks savedTrack = tracksRepository.save(track);

        return convertToResponse(savedTrack);
    }

    public List<TrackResponse> getAllTracks() {

        List<Tracks> tracks = tracksRepository.findAll();

        List<TrackResponse> responses = new ArrayList<>();

        for (Tracks track : tracks) {

            responses.add(convertToResponse(track));
        }

        return responses;
    }


    private TrackResponse convertToResponse(Tracks track) {

        return new TrackResponse(
                track.getTrackId(),
                track.getTitle(),
                track.getArtist(),
                track.getDuration()
        );
    }
}
