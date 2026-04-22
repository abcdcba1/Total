--liquibase formatted sql

--changeset jo:session_0001
CREATE TABLE public.sessions (
	id varchar(52) NOT NULL,
	access_token varchar(512) NOT NULL,
	refresh_token varchar(512) NOT NULL,
	account_id integer NOT NULL,
	created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
	updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
	FOREIGN KEY (account_id) REFERENCES accounts(id),
	CONSTRAINT sessions_pk PRIMARY KEY (id)
);
--rollback drop table sessions;