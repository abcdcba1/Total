--liquibase formatted sql

--changeset jo:chat_0001
CREATE TABLE chat_rooms (
    id SERIAL PRIMARY KEY,
    room_name VARCHAR(100) NOT NULL UNIQUE,
    creator VARCHAR(50) NOT NULL,
    allowed_guest VARCHAR(50) NOT NULL
);
--rollback drop table chat_rooms;