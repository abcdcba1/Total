--liquibase formatted sql

--changeset jo:user_0006
DROP INDEX IF EXISTS public.users_nickname_pattern_idx;
CREATE INDEX users_nickname_pattern_idx ON public.users (nickname varchar_pattern_ops) INCLUDE (id);
--rollback DROP INDEX IF EXISTS users_nickname_pattern_idx;
--rollback CREATE INDEX users_nickname_pattern_idx ON public.users (nickname varchar_pattern_ops);