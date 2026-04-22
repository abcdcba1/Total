--liquibase formatted sql

--changeset jo:session_0002
CREATE INDEX sessions_updated_at_idx ON public.sessions (updated_at);
CREATE INDEX sessions_account_id_idx ON public.sessions (account_id);
--rollback drop index sessions_updated_at_idx;
--rollback drop index sessions_account_id_idx;