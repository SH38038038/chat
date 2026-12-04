package com.sj.chat.room.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.sj.chat.room.ChatRoom;

@Repository
public interface RoomRepository extends CrudRepository<ChatRoom, Long> {
    Optional<ChatRoom> findByDirectKey(String directKey);
}
