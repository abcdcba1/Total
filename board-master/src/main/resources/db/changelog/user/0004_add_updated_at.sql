--liquibase formatted sql

--changeset jo:user_0004
ALTER TABLE users ADD column updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;

--rollback ALTER TABLE users DROP column IF EXISTS updated_at;