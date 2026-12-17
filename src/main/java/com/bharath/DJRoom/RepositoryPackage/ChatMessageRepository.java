package com.bharath.DJRoom.RepositoryPackage;

import com.bharath.DJRoom.Entities.ChatMessage;
import com.bharath.DJRoom.Entities.DJLounge;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository
        extends JpaRepository<ChatMessage, Integer> {

    List<ChatMessage> findByLoungeOrderByCreatedAtAsc(DJLounge lounge);

}

