package com.bharath.DJRoom.ServicePackage;

import com.bharath.DJRoom.RepositoryPackage.DJLoungeRepository;
import com.bharath.DJRoom.RepositoryPackage.UserRepository;
import org.springframework.stereotype.Service;
import com.bharath.DJRoom.DTO.*;
import com.bharath.DJRoom.Entities.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;
import java.util.Locale;

@Service
public class DJLoungeService {

    private final DJLoungeRepository loungeRepository;
    private final UserRepository usersRepository;

    public DJLoungeService(DJLoungeRepository loungeRepository,
                           UserRepository usersRepository, UserRepository usersRepository1) {

        this.loungeRepository = loungeRepository;
        this.usersRepository = usersRepository1;
    }


    private Users getLoggedInUser() {

        String username =
                org.springframework.security.core.context
                        .SecurityContextHolder.getContext()
                        .getAuthentication().getName();

        return usersRepository.findByusername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }



    public LoungeResponse createLounge(CreateLoungeRequest request) {

        if (request.getLoungeName() == null ||
                request.getLoungeName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Lounge name is required");
        }

        Users user = getLoggedInUser();

        DJLounge lounge = new DJLounge();

        lounge.setLoungeName(request.getLoungeName());
        lounge.setUsers(user);
        lounge.setStatus("ACTIVE");

        String inviteCode;

        do {
            inviteCode = UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase(Locale.ROOT);

        } while (loungeRepository.existsByInviteCode(inviteCode));

        lounge.setInviteCode(inviteCode);

        DJLounge savedLounge = loungeRepository.save(lounge);

        return convertToResponse(savedLounge);
    }



    public JoinLoungeResponse joinLounge(String inviteCode) {

        DJLounge lounge = loungeRepository
                .findByInviteCode(inviteCode.toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invalid invite code"));

        if (!"ACTIVE".equals(lounge.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Lounge is closed");
        }

        return new JoinLoungeResponse(
                "Invite code validated. Lounge found.",
                lounge.getLoungeId(),
                lounge.getLoungeName()
        );
    }



    public List<LoungeResponse> getMyLounges() {

        Users user = getLoggedInUser();

        List<DJLounge> lounges =
                loungeRepository.findByUsers(user);

        return lounges.stream()
                .map(this::convertToResponse)
                .toList();
    }



    public LoungeResponse getLoungeDetails(Integer loungeId) {

        Users user = getLoggedInUser();

        DJLounge lounge = loungeRepository.findById(loungeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lounge not found"));

        if (!lounge.getUsers().getUserId().equals(user.getUserId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not the creator of this lounge");
        }

        return convertToResponse(lounge);
    }



    @Transactional
    public LoungeResponse closeLounge(Integer loungeId) {

        Users user = getLoggedInUser();

        DJLounge lounge = loungeRepository.findById(loungeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lounge not found"));

        if (!lounge.getUsers().getUserId().equals(user.getUserId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only creator can close the lounge");
        }

        if ("CLOSED".equals(lounge.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Lounge already closed");
        }

        lounge.setStatus("CLOSED");

        DJLounge savedLounge = loungeRepository.save(lounge);

        return convertToResponse(savedLounge);
    }


    private LoungeResponse convertToResponse(DJLounge lounge) {

        return new LoungeResponse(
                lounge.getLoungeId(),
                lounge.getLoungeName(),
                lounge.getInviteCode(),
                lounge.getUsers().getUsername(),
                lounge.getStatus()
        );
    }
}

