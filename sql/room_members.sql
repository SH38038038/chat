DROP TABLE IF EXISTS room_members;


create table room_members
(
    room_id              bigint      not null,
    user_id              bigint      not null,
    role                 VARCHAR(10) not null,
    joined_message_id    bigint      not null,
    last_read_message_id bigint      not null,
    pinned               boolean     not null,
    mute                 boolean     not null,
    joined_at            datetime    not null,
    left_at              datetime,

    constraint pk_room_members primary key (room_id, user_id)

)