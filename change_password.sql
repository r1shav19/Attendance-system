-- SQL Script to Change Teacher Credentials
-- Run these queries in DB Browser for SQLite Execute SQL tab

-- 1. View current teacher credentials
SELECT id, username, role, full_name, email FROM users WHERE role = 'TEACHER';

-- 2. Change admin username (replace 'new_admin' with desired username)
UPDATE users SET username = 'new_admin' WHERE id = 1;

-- 3. Change teacher1 username (replace 'new_teacher' with desired username)
UPDATE users SET username = 'new_teacher' WHERE id = 5;

-- 4. Change admin password (current hash is for 'password')
-- For a new password, you need to hash it first
-- Current hash '1216985755' represents 'password'
UPDATE users SET password = '1216985755' WHERE id = 1;

-- 5. Change teacher1 password
UPDATE users SET password = '1216985755' WHERE id = 5;

-- 6. Verify changes
SELECT id, username, role, full_name FROM users WHERE role = 'TEACHER';

-- 7. Test login with new credentials
-- Use the new username with password 'password'
