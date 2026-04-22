--liquibase formatted sql

--changeset jo:board_0001
CREATE SEQUENCE seq_boards AS bigint START 1;
CREATE TABLE public.boards (
	id bigint DEFAULT nextval('seq_boards') NOT NULL,
	user_id integer REFERENCES users(id) ON DELETE SET NULL,
	title varchar(300) DEFAULT '' NOT NULL,
	like_count integer DEFAULT 0 NOT NULL,
    view_count integer DEFAULT 0 NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
	updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT false NOT NULL,
    parent_id bigint DEFAULT NULL,
	CONSTRAINT boards_id_pk PRIMARY KEY (id),
	CONSTRAINT boards_parent_id_fk FOREIGN KEY (parent_id) REFERENCES boards(id)
);
CREATE INDEX boards_parent_id_id_idx
ON public.boards (parent_id DESC, id ASC) 
WHERE parent_id IS NOT NULL;
CREATE INDEX boards_user_id_id_idx
ON public.boards (user_id ASC, id DESC);
--rollback drop index IF EXISTS boards_parent_id_id_idx;
--rollback drop index IF EXISTS boards_user_id_id_idx;
--rollback drop table boards;
--rollback drop sequence seq_boards;