--liquibase formatted sql
--changeset lukesukhanov:2026_11_01_21_58

CREATE TABLE topic (
    id uuid PRIMARY KEY,
    created_date timestamptz NOT NULL,
    modified_date timestamptz NOT NULL,
    version bigint NOT NULL,
    owner_id uuid NOT NULL REFERENCES "user",
    parent_id uuid REFERENCES topic,
    title text NOT NULL,
    content text NOT NULL,

    UNIQUE NULLS NOT DISTINCT (owner_id, parent_id, title)
);

CREATE INDEX ON topic (parent_id)
    WHERE parent_id IS NOT NULL;

COMMENT ON TABLE topic
    IS 'Топик';

COMMENT ON COLUMN topic.id
    IS 'ID записи';

COMMENT ON COLUMN topic.created_date
    IS 'Дата создания записи';

COMMENT ON COLUMN topic.modified_date
    IS 'Дата последнего изменения записи';

COMMENT ON COLUMN topic.version
    IS 'Версия данных';

COMMENT ON COLUMN topic.owner_id
    IS 'ID владельца';

COMMENT ON COLUMN topic.parent_id
    IS 'ID родительского топика';

COMMENT ON COLUMN topic.title
    IS 'Название топика';

COMMENT ON COLUMN topic.content
    IS 'Содержимое топика';

CREATE TRIGGER topic_initialize_new_row_trigger
BEFORE INSERT
ON topic
FOR EACH ROW
EXECUTE FUNCTION initialize_new_row();

CREATE TRIGGER topic_refresh_updated_row_trigger
BEFORE UPDATE
ON topic
FOR EACH ROW
EXECUTE FUNCTION refresh_updated_row();
