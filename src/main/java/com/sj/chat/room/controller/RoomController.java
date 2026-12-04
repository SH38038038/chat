package com.sj.chat.room.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sj.chat.room.dto.RoomCreateRequest;
import com.sj.chat.room.dto.RoomCreateResponse;
import com.sj.chat.room.service.RoomService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
@RequestMapping("/api/chatRooms")
public class RoomController {

    private final RoomService roomService;

    // TODO: 스프링 시큐리티 추가 후 ownerId는 요청 파라미터가 아니라 인증 정보(principal)로 변경 예정
    @PostMapping
    public RoomCreateResponse createRoom(@RequestParam("ownerId") Long ownerId,
        @Valid @RequestBody RoomCreateRequest request) {
        return roomService.createChatRoom(ownerId, request);
    }

}
