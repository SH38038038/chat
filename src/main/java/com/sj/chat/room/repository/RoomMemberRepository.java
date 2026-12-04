package com.sj.chat.room.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.sj.chat.room.RoomMember;
import com.sj.chat.room.RoomMemberId;

@Repository
public interface RoomMemberRepository extends CrudRepository<RoomMember, RoomMemberId> {
}
