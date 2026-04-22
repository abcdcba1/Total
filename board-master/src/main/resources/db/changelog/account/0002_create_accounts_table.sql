--liquibase formatted sql

--changeset jo:account_0002
CREATE SEQUENCE seq_accounts START 1;
CREATE TABLE public.accounts (
	id integer DEFAULT nextval('seq_accounts') NOT NULL,
	username varchar(20) NOT NULL,
	"password" varchar(256) NOT NULL,
	email varchar(80) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
	updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
	CONSTRAINT account_username_uk UNIQUE (username),
	CONSTRAINT account_id_pk PRIMARY KEY (id)
);
--rollback drop table accounts;
--rollback drop sequence seq_accounts;