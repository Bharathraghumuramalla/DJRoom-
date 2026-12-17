package com.bharath.DJRoom.RepositoryPackage;

import com.bharath.DJRoom.Entities.QueueEntry;
import com.bharath.DJRoom.Entities.DJLounge;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QueueEntryRepository
        extends JpaRepository<QueueEntry, Integer> {

    List<QueueEntry> findByLoungeOrderByPositionAsc(DJLounge lounge);

}

