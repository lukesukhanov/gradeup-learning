--liquibase formatted sql
--changeset lukesukhanov:2026_11_24_17_22

CREATE TABLE topic_card (
    id uuid PRIMARY KEY,
    created_date timestamptz NOT NULL,
    modified_date timestamptz NOT NULL,
    version bigint NOT NULL,
    topic_id uuid NOT NULL REFERENCES topic ON DELETE CASCADE,
    block_id char(8) NOT NULL CHECK (block_id ~ '^[0-9a-z]{8}$'),
    type topic_card_type NOT NULL,
    question text NOT NULL,
    answer text NOT NULL,

    UNIQUE (topic_id, block_id)
);

COMMENT ON TABLE topic_card
    IS 'Карточка топика';

COMMENT ON COLUMN topic_card.id
    IS 'ID записи';

COMMENT ON COLUMN topic_card.created_date
    IS 'Дата создания записи';

COMMENT ON COLUMN topic_card.modified_date
    IS 'Дата последнего изменения записи';

COMMENT ON COLUMN topic_card.version
    IS 'Версия данных';

COMMENT ON COLUMN topic_card.topic_id
    IS 'ID топика';

COMMENT ON COLUMN topic_card.block_id
    IS 'ID блока в тексте топика';

COMMENT ON COLUMN topic_card.type
    IS 'Тип карточки';

COMMENT ON COLUMN topic_card.question
    IS 'Вопрос карточки';

COMMENT ON COLUMN topic_card.answer
    IS 'Ответ карточки';

CREATE TRIGGER topic_card_initialize_new_row_trigger
BEFORE INSERT
ON topic_card
FOR EACH ROW
EXECUTE FUNCTION initialize_new_row();

CREATE TRIGGER topic_card_refresh_updated_row_trigger
BEFORE UPDATE
ON topic_card
FOR EACH ROW
EXECUTE FUNCTION refresh_updated_row();
