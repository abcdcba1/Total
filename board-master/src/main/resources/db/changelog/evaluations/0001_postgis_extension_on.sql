--liquibase formatted sql

--changeset jo:evaluations_0001
CREATE EXTENSION IF NOT EXISTS postgis;
--rollback ;