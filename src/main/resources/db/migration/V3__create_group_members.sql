CREATE TABLE group_members (
    id        UUID        PRIMARY KEY,
    group_id  UUID        NOT NULL REFERENCES groups (id),
    user_id   UUID        NOT NULL REFERENCES users (id),
    joined_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_group_members_group_user UNIQUE (group_id, user_id)
);
-- The unique constraint already indexes (group_id, user_id) for "members of a group".
-- This one serves "groups of a user".
CREATE INDEX idx_group_members_user ON group_members (user_id);