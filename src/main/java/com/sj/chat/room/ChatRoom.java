package com.sj.chat.room;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "chat_rooms")
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class ChatRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private RoomType type;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String imageKey;

    @Column(unique = true)
    private String directKey;

    @Column(nullable = false)
    private int memberCount;

    @Column(nullable = false)
    private Long lastMessageId;

    @Column(nullable = false)
    private String lastMessagePreview;

    @Column(nullable = false)
    private LocalDateTime lastMessageAt;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "chatRoom", cascade = CascadeType.ALL)
    private List<RoomMember> roomMembers = new ArrayList<>();

    public static ChatRoom createChatRoom(RoomType type, String roomName, String directKey, int memberCount) {
        return new ChatRoom(null, type, roomName, "/static/default-chatroom-image.png", directKey, memberCount, 0L, "",
            LocalDateTime.now(), null, null);
    }

}
