--liquibase formatted sql

--changeset jo:user_0003
ALTER TABLE users DROP CONSTRAINT IF EXISTS users_id_fkey;
ALTER TABLE users ADD CONSTRAINT users_id_fkey FOREIGN KEY (id) REFERENCES accounts(id) ON DELETE CASCADE;

--rollback ALTER TABLE users DROP CONSTRAINT IF EXISTS users_id_fkey;
--rollback ALTER TABLE users ADD CONSTRAINT users_id_fkey FOREIGN KEY (id) REFERENCES accounts(id);