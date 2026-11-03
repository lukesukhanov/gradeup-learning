--liquibase formatted sql
--changeset lukesukhanov:2026_11_01_21_46

CREATE TABLE "user" (
    id uuid PRIMARY KEY,
    created_date timestamptz NOT NULL,
    modified_date timestamptz NOT NULL,
    version bigint NOT NULL,
    oauth_user_id text NOT NULL UNIQUE
);

COMMENT ON TABLE "user"
    IS 'Пользователь';

COMMENT ON COLUMN "user".id
    IS 'ID записи';

COMMENT ON COLUMN "user".created_date
    IS 'Дата создания записи';

COMMENT ON COLUMN "user".modified_date
    IS 'Дата последнего изменения записи';

COMMENT ON COLUMN "user".version
    IS 'Версия данных';

COMMENT ON COLUMN "user".oauth_user_id
    IS 'ID пользователя на стороне OAuth провайдера';

CREATE TRIGGER user_initialize_new_row_trigger
BEFORE INSERT
ON "user"
FOR EACH ROW
EXECUTE FUNCTION initialize_new_row();

CREATE TRIGGER user_refresh_updated_row_trigger
BEFORE UPDATE
ON "user"
FOR EACH ROW
EXECUTE FUNCTION refresh_updated_row();
