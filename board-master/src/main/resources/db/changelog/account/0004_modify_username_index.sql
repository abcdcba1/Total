--liquibase formatted sql

--changeset jo:account_0004
DROP INDEX IF EXISTS public.accounts_username_pattern_idx;
CREATE INDEX accounts_username_pattern_idx ON public.accounts (username varchar_pattern_ops) INCLUDE (id);
--rollback DROP INDEX IF EXISTS accounts_username_pattern_idx;
--rollback CREATE INDEX accounts_username_pattern_idx ON public.accounts (username varchar_pattern_ops);