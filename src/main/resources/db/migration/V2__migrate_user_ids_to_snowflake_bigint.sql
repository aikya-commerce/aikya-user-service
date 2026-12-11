-- Convert user identifiers from UUID CHAR(36) to Snowflake BIGINT values.
-- Existing users are assigned temporary sequential BIGINT values during migration.
-- Their email, password hash, status, timestamps and role assignments are preserved.

ALTER TABLE users
    ADD COLUMN new_id BIGINT NOT NULL AUTO_INCREMENT,
    ADD UNIQUE KEY uk_users_new_id (new_id);

ALTER TABLE user_roles
    ADD COLUMN new_user_id BIGINT NULL;

UPDATE user_roles ur
JOIN users u ON u.id = ur.user_id
SET ur.new_user_id = u.new_id;

ALTER TABLE user_roles
    DROP FOREIGN KEY fk_user_roles_user,
    DROP PRIMARY KEY,
    DROP COLUMN user_id,
    CHANGE COLUMN new_user_id user_id BIGINT NOT NULL;

ALTER TABLE users
    DROP PRIMARY KEY,
    DROP COLUMN id,
    CHANGE COLUMN new_id id BIGINT NOT NULL,
    DROP INDEX uk_users_new_id,
    ADD PRIMARY KEY (id);

ALTER TABLE user_roles
    ADD PRIMARY KEY (user_id, role_id),
    ADD CONSTRAINT fk_user_roles_user
        FOREIGN KEY (user_id) REFERENCES users(id);
