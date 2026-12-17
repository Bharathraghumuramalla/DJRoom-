package com.bharath.DJRoom.ServicePackage;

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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.ArrayList;

@Service
public class QueueService {

    private final QueueEntryRepository queueRepository;
    private final DJLoungeRepository loungeRepository;
    private final TracksRepository tracksRepository;
    private final UserRepository usersRepository;

    public QueueService(QueueEntryRepository queueRepository,
                        DJLoungeRepository loungeRepository,
                        TracksRepository tracksRepository,
                        UserRepository usersRepository) {

        this.queueRepository = queueRepository;
        this.loungeRepository = loungeRepository;
        this.tracksRepository = tracksRepository;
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
    public QueueEntryResponse addTrackToQueue(Integer loungeId,
                                              Integer trackId) {

        Users user = getLoggedInUser();

        DJLounge lounge = loungeRepository.findById(loungeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lounge not found"));

        Tracks track = tracksRepository.findById(trackId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Track not found"));

        if (!"ACTIVE".equals(lounge.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot add tracks to a closed lounge");
        }

        List<QueueEntry> existingEntries =
                queueRepository.findByLoungeOrderByPositionAsc(lounge);

        QueueEntry entry = new QueueEntry();

        entry.setLounge(lounge);
        entry.setTrack(track);
        entry.setAddedBy(user);

        entry.setVotes(0);

        entry.setPosition(existingEntries.size() + 1);

        entry.setStatus("QUEUED");

        QueueEntry savedEntry = queueRepository.save(entry);

        return convertToResponse(savedEntry);
    }

    public List<QueueEntryResponse> getLoungeQueue(Integer loungeId) {

        DJLounge lounge = loungeRepository.findById(loungeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lounge not found"));

        List<QueueEntry> entries =
                queueRepository.findByLoungeOrderByPositionAsc(lounge);

        List<QueueEntryResponse> responses = new ArrayList<>();

        for (QueueEntry entry : entries) {

            responses.add(convertToResponse(entry));
        }

        return responses;
    }

    @Transactional
    public VoteResponse voteForTrack(Integer queueEntryId) {

        QueueEntry entry = queueRepository.findById(queueEntryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Queue entry not found"));

        if (!"ACTIVE".equals(entry.getLounge().getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot vote in a closed lounge");
        }

        if (entry.getVotes() == null) {
            entry.setVotes(0);
        }

        entry.setVotes(entry.getVotes() + 1);

        queueRepository.save(entry);

        return new VoteResponse(
                "Vote added successfully",
                entry.getQueueEntryId(),
                entry.getVotes()
        );
    }

    private QueueEntryResponse convertToResponse(QueueEntry entry) {

        return new QueueEntryResponse(
                entry.getQueueEntryId(),
                entry.getTrack().getTrackId(),
                entry.getTrack().getTitle(),
                entry.getTrack().getArtist(),
                entry.getTrack().getDuration(),
                entry.getAddedBy().getUsername(),
                entry.getVotes(),
                entry.getPosition(),
                entry.getStatus()
        );
    }
}

