--liquibase formatted sql

--changeset jo:evaluations_0002
CREATE EXTENSION IF NOT EXISTS btree_gist;
CREATE SEQUENCE seq_eval START 1;
CREATE TABLE IF NOT EXISTS evaluations (
    id integer DEFAULT nextval('seq_eval') NOT NULL,
    user_id integer REFERENCES users(id) ON DELETE CASCADE,
    rating integer,
    description TEXT,
    img_path VARCHAR(100),
    location GEOMETRY(Point, 4326),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT seq_id_pk PRIMARY KEY (id)
);
CREATE INDEX idx_evaluations_location_id ON evaluations USING GIST (location, id);
--rollback drop index idx_evaluations_location_id;
--rollback drop table evaluations;
--rollback drop sequence seq_eval;