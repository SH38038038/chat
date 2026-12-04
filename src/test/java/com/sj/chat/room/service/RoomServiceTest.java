package com.sj.chat.room.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.sj.chat.room.ChatRoom;
import com.sj.chat.room.RoomType;
import com.sj.chat.room.dto.RoomCreateRequest;
import com.sj.chat.room.repository.RoomMemberRepository;
import com.sj.chat.room.repository.RoomRepository;
import com.sj.chat.user.User;
import com.sj.chat.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock
    RoomRepository roomRepository;
    @Mock
    RoomMemberRepository roomMemberRepository;
    @Mock
    UserRepository userRepository;
    @InjectMocks
    RoomService roomService;

    User owner = user(1L, "owner");
    User friend = user(2L, "friend");

    // 테스트용 사용자 생성
    private static User user(Long id, String handle) {
        User user = User.signup(handle + "@test.com", null, "hash", handle, handle);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    @Test
    void 존재하지_않는_handle이_있으면_방을_만들지_않는다() {
        // given
        given(userRepository.findById(1L)).willReturn(Optional.of(owner));
        given(userRepository.findByHandleIn(anyList())).willReturn(List.of(friend));

        // when
        RoomCreateRequest request = new RoomCreateRequest(RoomType.GROUP, "방", List.of("friend", "ghost"));

        // then
        assertThatThrownBy(() -> roomService.createChatRoom(1L, request))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("ghost");
        verify(roomRepository, never()).save(any());
    }

    @Test
    void 본인과_중복_handle은_빼고_방장을_포함해_인원을_센다() {
        // given
        given(userRepository.findById(1L)).willReturn(Optional.of(owner));
        given(userRepository.findByHandleIn(List.of("friend"))).willReturn(List.of(friend));
        given(roomRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

        // when
        RoomCreateRequest request = new RoomCreateRequest(RoomType.GROUP, "방",
            List.of("owner", "friend", "friend"));
        roomService.createChatRoom(1L, request);

        // then
        ArgumentCaptor<ChatRoom> saved = ArgumentCaptor.forClass(ChatRoom.class);
        verify(roomRepository).save(saved.capture());
        assertThat(saved.getValue().getMemberCount()).isEqualTo(2);
    }

    @Test
    void 이미_있는_1대1_방이면_새로_만들지_않고_기존_방을_돌려준다() {
        // given
        ChatRoom existing = ChatRoom.createChatRoom(RoomType.DIRECT, "", "1:2", 2);
        ReflectionTestUtils.setField(existing, "id", 10L);
        given(userRepository.findById(1L)).willReturn(Optional.of(owner));
        given(userRepository.findByHandleIn(List.of("friend"))).willReturn(List.of(friend));
        given(roomRepository.findByDirectKey("1:2")).willReturn(Optional.of(existing));

        // when
        RoomCreateRequest request = new RoomCreateRequest(RoomType.DIRECT, null, List.of("friend"));

        // then
        assertThat(roomService.createChatRoom(1L, request).roomId()).isEqualTo(10L);
        verify(roomRepository, never()).save(any());
    }

    @Test
    void 타입별_멤버_수가_맞지_않으면_거절한다() {
        // given
        given(userRepository.findById(1L)).willReturn(Optional.of(owner));
        given(userRepository.findByHandleIn(anyList())).willReturn(List.of());

        // when
        RoomCreateRequest direct = new RoomCreateRequest(RoomType.DIRECT, null, List.of());

        // then
        assertThatThrownBy(() -> roomService.createChatRoom(1L, direct)).isInstanceOf(RuntimeException.class);
        verify(roomRepository, never()).save(any());
    }
}
