--liquibase formatted sql

--changeset jo:user_0002
CREATE TABLE public.users (
	id integer NOT NULL,
	nickname varchar(20) NOT NULL,
	bio varchar(256) NOT NULL,
	url varchar(64) NOT NULL,
	created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
	access_date TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
	last_access_date TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
	FOREIGN KEY (id) REFERENCES accounts(id),
	CONSTRAINT users_id_pk PRIMARY KEY (id)
);
CREATE INDEX users_nickname_idx ON public.users (nickname);
--rollback drop index users_nickname_idx;
--rollback drop table public.users;