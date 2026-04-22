--liquibase formatted sql

--changeset jo:account_0003
CREATE INDEX accounts_username_pattern_idx ON public.accounts (username varchar_pattern_ops);
--rollback DROP INDEX IF EXISTS accounts_username_pattern_idx;