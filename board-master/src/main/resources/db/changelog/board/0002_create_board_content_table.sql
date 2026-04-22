--liquibase formatted sql

--changeset jo:board_0002
CREATE TABLE public.boards_content (
	id bigint NOT NULL,
	html text NOT NULL,
    content text NOT NULL,
	FOREIGN KEY (id) REFERENCES boards(id) ON DELETE CASCADE,
	CONSTRAINT boards_content_id_pk PRIMARY KEY (id)
);
--rollback drop table boards_content;