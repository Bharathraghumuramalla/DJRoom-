package com.bharath.DJRoom.RepositoryPackage;

import com.bharath.DJRoom.Entities.DJLounge;
import com.bharath.DJRoom.Entities.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DJLoungeRepository
        extends JpaRepository<DJLounge, Integer> {

    List<DJLounge> findByUsers(Users user);

    Optional<DJLounge> findByInviteCode(String inviteCode);

    boolean existsByInviteCode(String inviteCode);
}
