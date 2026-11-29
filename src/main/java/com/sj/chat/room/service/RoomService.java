package com.sj.chat.room.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sj.chat.room.ChatRoom;
import com.sj.chat.room.RoomMember;
import com.sj.chat.room.RoomMemberRole;
import com.sj.chat.room.RoomType;
import com.sj.chat.room.dto.RoomCreateRequest;
import com.sj.chat.room.dto.RoomCreateResponse;
import com.sj.chat.room.repository.RoomMemberRepository;
import com.sj.chat.room.repository.RoomRepository;
import com.sj.chat.user.User;
import com.sj.chat.user.repository.UserRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class RoomService {
    private static final int MAX_GROUP_MEMBERS = 100; // 방장 제외

    private final RoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;
    private final UserRepository userRepository;

    @Transactional
    public RoomCreateResponse createChatRoom(Long ownerId, RoomCreateRequest request) {

        User owner = userRepository.findById(ownerId)
            .orElseThrow(() -> new RuntimeException("존재하지 않는 사용자입니다."));
        List<User> members = findMembers(owner, request.members());
        validMemberCount(request.type(), members.size());
        validRoomName(request.type(), request.roomName());

        // 1:1, 나와의 채팅은 같은 조합의 방이 이미 있으면 그 방을 돌려줌
        String directKey = directKey(request.type(), owner, members);
        Optional<ChatRoom> existing = Optional.ofNullable(directKey).flatMap(roomRepository::findByDirectKey);
        if (existing.isPresent()) {
            return new RoomCreateResponse(existing.get().getId());
        }

        String roomName = request.roomName() != null ? request.roomName() : "";
        ChatRoom room = roomRepository.save(
            ChatRoom.createChatRoom(request.type(), roomName, directKey, members.size() + 1));

        List<RoomMember> roomMembers = new ArrayList<>();
        roomMembers.add(RoomMember.createRoomMember(room, owner, RoomMemberRole.OWNER));
        members.forEach(user -> roomMembers.add(RoomMember.createRoomMember(room, user, RoomMemberRole.MEMBER)));
        roomMemberRepository.saveAll(roomMembers);

        return new RoomCreateResponse(room.getId());
    }

    /** 본인을 뻬고 중복을 제거한 handle로 조회하고, 없는 handle이 있으면 예외 */
    private List<User> findMembers(User owner, List<String> handles) {
        Set<String> requested = new HashSet<>(handles);
        requested.remove(owner.getHandle());

        List<User> users = userRepository.findByHandleIn(List.copyOf(requested));
        if (users.size() != requested.size()) {
            users.forEach(user -> requested.remove(user.getHandle()));
            throw new RuntimeException("존재하지 않는 사용자입니다: " + requested);
        }
        return users;
    }

    private void validMemberCount(RoomType type, int count) {
        boolean valid = switch (type) {
            case SELF -> count == 0;
            case DIRECT -> count == 1;
            case GROUP -> count >= 1 && count <= MAX_GROUP_MEMBERS;
        };
        if (!valid) {
            throw new RuntimeException(type + " 채팅방의 멤버 수가 올바르지 않습니다: " + count);
        }
    }

    private void validRoomName(RoomType type, String roomName) {
        if (type == RoomType.GROUP && roomName == null) {
            throw new RuntimeException("그룹 채팅방 이름은 필수입니다.");
        }
    }

    private String directKey(RoomType type, User owner, List<User> members) {
        return switch (type) {
            case SELF -> "self:" + owner.getId();
            case DIRECT -> {
                long a = owner.getId();
                long b = members.getFirst().getId();
                yield Math.min(a, b) + ":" + Math.max(a, b);
            }
            case GROUP -> null;
        };
    }
}
