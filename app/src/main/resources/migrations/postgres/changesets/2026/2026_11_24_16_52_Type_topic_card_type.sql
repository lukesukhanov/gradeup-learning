--liquibase formatted sql
--changeset lukesukhanov:2026_11_24_16_52

CREATE TYPE topic_card_type AS ENUM ('BASIC', 'MULTILINE');

COMMENT ON TYPE topic_card_type
    IS 'Тип карточки топика';
