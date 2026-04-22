--liquibase formatted sql

--changeset jo:comment_0001
CREATE SEQUENCE seq_comments AS bigint START 1;
CREATE TABLE public.comments (
	id bigint DEFAULT nextval('seq_comments') NOT NULL,
	user_id integer REFERENCES users(id) ON DELETE SET NULL,
    post_id bigint REFERENCES boards(id) ON DELETE CASCADE,
	content varchar(512) DEFAULT '' NOT NULL,
	like_count integer DEFAULT 0 NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
	updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT false NOT NULL,
    parent_id bigint DEFAULT NULL,
	CONSTRAINT comments_id_pk PRIMARY KEY (id),
	CONSTRAINT comments_parent_id_fk FOREIGN KEY (parent_id) REFERENCES comments(id)
);
CREATE INDEX comments_post_id_parent_id_id_idx
ON public.comments (post_id DESC, parent_id DESC, id ASC)
WHERE parent_id IS NOT NULL and post_id IS NOT NULL; 

--rollback drop index IF EXISTS comments_post_id_parent_id_id_idx;
--rollback drop table comments;
--rollback drop sequence seq_comments;