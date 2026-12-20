
-- Case-insensitive uniqueness (handles User@Example.com vs user@example.com)
CREATE UNIQUE INDEX uq_users_email_lower ON users (LOWER(email));
