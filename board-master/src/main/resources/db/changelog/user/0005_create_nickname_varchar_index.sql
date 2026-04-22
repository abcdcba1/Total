--liquibase formatted sql

--changeset jo:user_0005
CREATE INDEX users_nickname_pattern_idx ON public.users (nickname varchar_pattern_ops);
--rollback DROP INDEX IF EXISTS users_nickname_pattern_idx;