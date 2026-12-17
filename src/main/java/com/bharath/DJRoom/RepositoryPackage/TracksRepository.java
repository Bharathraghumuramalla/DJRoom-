package com.bharath.DJRoom.RepositoryPackage;

import com.bharath.DJRoom.Entities.Tracks;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TracksRepository
        extends JpaRepository<Tracks, Integer> {

}
